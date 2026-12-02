package com.example.mfgtracker.service;

import com.example.mfgtracker.domain.*;
import com.example.mfgtracker.exception.BusinessRuleException;
import com.example.mfgtracker.exception.NotFoundException;
import com.example.mfgtracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final ProductionOrderRepository orderRepo;
    private final ProcessStepRepository stepRepo;
    private final StepResourceRequirementRepository requirementRepo;
    private final ResourceConsumptionRepository consumptionRepo;
    private final OrderEventRepository eventRepo;

    public OrderService(ProductionOrderRepository orderRepo,
                        ProcessStepRepository stepRepo,
                        StepResourceRequirementRepository requirementRepo,
                        ResourceConsumptionRepository consumptionRepo,
                        OrderEventRepository eventRepo) {
        this.orderRepo = orderRepo;
        this.stepRepo = stepRepo;
        this.requirementRepo = requirementRepo;
        this.consumptionRepo = consumptionRepo;
        this.eventRepo = eventRepo;
    }

    @Transactional
    public ProductionOrder create(String productName, int quantity) {
        if (quantity <= 0) {
            throw new BusinessRuleException("Quantity must be greater than 0");
        }

        String orderNo = String.format("ORD-%04d", orderRepo.count() + 1);
        ProductionOrder order = orderRepo.save(new ProductionOrder(orderNo, productName.trim(), quantity));
        eventRepo.save(new OrderEvent(order, OrderEvent.Type.CREATED, null, null,
                "Order created: " + quantity + " × " + order.getProductName()));
        return order;
    }

    private record Plan(ProcessStep next, List<StepResourceRequirement> requirements, String blockedReason) {
        static Plan blocked(String reason) { return new Plan(null, List.of(), reason); }
    }

    private Plan plan(ProductionOrder order) {
        if (order.isClosed()) {
            return Plan.blocked("Order " + order.getOrderNo() + " is already " + order.getStatus());
        }

        ProcessStep current = order.getCurrentStep();

        var next = (current == null)
                ? stepRepo.findFirstByOrderBySequenceAsc()
                : stepRepo.findFirstBySequenceGreaterThanOrderBySequenceAsc(current.getSequence());

        if (next.isEmpty()) {
            return current == null ? Plan.blocked("No process steps are defined") : new Plan(null, List.of(), null);
        }
        ProcessStep nextStep = next.get();

        if (nextStep.getCapacity() != null
                && orderRepo.countByCurrentStep(nextStep) >= nextStep.getCapacity()) {
            return Plan.blocked("Step '" + nextStep.getName() + "' is at full capacity ("
                    + nextStep.getCapacity() + " orders)");
        }

        List<StepResourceRequirement> reqs = requirementRepo.findByStep(nextStep);
        List<String> shortages = new ArrayList<>();
        for (StepResourceRequirement r : reqs) {
            BigDecimal need = requiredAmount(r, order);
            if (!r.getResource().hasEnough(need)) {
                shortages.add(r.getResource().getName() + " (need " + need.stripTrailingZeros().toPlainString()
                        + " " + r.getResource().getUnit() + ", have "
                        + r.getResource().getAvailableQuantity().stripTrailingZeros().toPlainString() + ")");
            }
        }
        if (!shortages.isEmpty()) {
            return Plan.blocked("Insufficient resources for '" + nextStep.getName() + "': "
                    + String.join(", ", shortages));
        }
        return new Plan(nextStep, reqs, null);
    }

    @Transactional(readOnly = true)
    public String blockedReason(ProductionOrder order) {
        return order.isClosed() ? null : plan(order).blockedReason();
    }

    @Transactional
    public ProductionOrder advance(Long orderId) {
        ProductionOrder order = getOrder(orderId);
        Plan plan = plan(order);

        if (plan.blockedReason() != null) {
            throw new BusinessRuleException(plan.blockedReason());
        }

        ProcessStep current = order.getCurrentStep();
        String fromName = current == null ? null : current.getName();

        if (plan.next() == null) {
            order.complete();
            eventRepo.save(new OrderEvent(order, OrderEvent.Type.COMPLETED, fromName, null, "Order completed"));
            return order;
        }

        for (StepResourceRequirement r : plan.requirements()) {
            BigDecimal need = requiredAmount(r, order);
            r.getResource().consume(need);
            consumptionRepo.save(new ResourceConsumption(order, plan.next(), r.getResource(), need));
        }

        order.moveTo(plan.next());
        eventRepo.save(new OrderEvent(order, OrderEvent.Type.STEP_ENTERED, fromName, plan.next().getName(),
                fromName == null ? "Started at " + plan.next().getName()
                                 : "Moved " + fromName + " → " + plan.next().getName()));
        return order;
    }

    private BigDecimal requiredAmount(StepResourceRequirement r, ProductionOrder order) {
        return r.getQuantityPerUnit().multiply(BigDecimal.valueOf(order.getQuantity()));
    }

    @Transactional(readOnly = true)
    public ProductionOrder getOrder(Long id) {
        return orderRepo.findById(id).orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<ProductionOrder> findAll() {
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<OrderEvent> history(ProductionOrder order) {
        return eventRepo.findByOrderOrderByIdAsc(order);
    }

    @Transactional(readOnly = true)
    public List<ResourceConsumption> consumption(ProductionOrder order) {
        return consumptionRepo.findByOrderOrderByIdAsc(order);
    }
}
