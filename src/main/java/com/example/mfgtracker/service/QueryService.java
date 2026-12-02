package com.example.mfgtracker.service;

import com.example.mfgtracker.domain.*;
import com.example.mfgtracker.exception.NotFoundException;
import com.example.mfgtracker.repository.*;
import com.example.mfgtracker.web.api.dto.ApiDtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class QueryService {
    private final ProductionOrderRepository orderRepo;
    private final ProcessStepRepository stepRepo;
    private final StepResourceRequirementRepository reqRepo;
    private final ResourceRepository resourceRepo;
    private final ResourceConsumptionRepository consumptionRepo;
    private final OrderEventRepository eventRepo;
    private final OrderService orderService;

    public QueryService(ProductionOrderRepository orderRepo, ProcessStepRepository stepRepo,
                        StepResourceRequirementRepository reqRepo, ResourceRepository resourceRepo,
                        ResourceConsumptionRepository consumptionRepo, OrderEventRepository eventRepo,
                        OrderService orderService) {
        this.orderService = orderService;
        this.orderRepo = orderRepo;
        this.stepRepo = stepRepo;
        this.reqRepo = reqRepo;
        this.resourceRepo = resourceRepo;
        this.consumptionRepo = consumptionRepo;
        this.eventRepo = eventRepo;
    }

    public List<OrderDto> orders() {
        return orderRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    public OrderDto order(Long id) {
        return toDto(findOrder(id));
    }

    public OrderDetailDto orderDetail(Long id) {
        ProductionOrder o = findOrder(id);
        return new OrderDetailDto(toDto(o),
                eventRepo.findByOrderOrderByIdAsc(o).stream().map(EventDto::from).toList(),
                consumptionRepo.findByOrderOrderByIdAsc(o).stream().map(ConsumptionDto::from).toList());
    }

    public List<StepDto> steps() {
        Map<Long, List<RequirementDto>> reqByStep = reqRepo.findAll().stream()
                .collect(Collectors.groupingBy(r -> r.getStep().getId(),
                        Collectors.mapping(RequirementDto::from, Collectors.toList())));
        return stepRepo.findAllByOrderBySequenceAsc().stream()
                .map(s -> new StepDto(s.getId(), s.getCode(), s.getName(), s.getSequence(), s.getCapacity(),
                        reqByStep.getOrDefault(s.getId(), List.of())))
                .toList();
    }

    public List<BoardColumnDto> board() {
        List<ProductionOrder> all = orderRepo.findAllByOrderByCreatedAtDesc();
        List<BoardColumnDto> cols = new ArrayList<>();

        cols.add(new BoardColumnDto("pending", "PENDING", "Pending", null,
                filter(all, o -> o.getStatus() == OrderStatus.PENDING)));

        for (StepDto s : steps()) {
            cols.add(new BoardColumnDto("step-" + s.id(), "STEP", s.name(), s,
                    filter(all, o -> o.getCurrentStep() != null && o.getCurrentStep().getId().equals(s.id()))));
        }

        cols.add(new BoardColumnDto("completed", "COMPLETED", "Completed", null,
                filter(all, o -> o.getStatus() == OrderStatus.COMPLETED)));
        return cols;
    }

    public StatusSummaryDto summary() {
        return new StatusSummaryDto(
                orderRepo.countByStatus(OrderStatus.PENDING),
                orderRepo.countByStatus(OrderStatus.IN_PROGRESS),
                orderRepo.countByStatus(OrderStatus.COMPLETED),
                orderRepo.count());
    }

    public List<ResourceDto> resources() {
        return resourceRepo.findAllByOrderByTypeAscCodeAsc().stream().map(ResourceDto::from).toList();
    }

    public List<ConsumptionDto> recentConsumption() {
        return consumptionRepo.findTop20ByOrderByConsumedAtDesc().stream().map(ConsumptionDto::from).toList();
    }

    private ProductionOrder findOrder(Long id) {
        return orderRepo.findById(id).orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }

    private OrderDto toDto(ProductionOrder o) {
        return OrderDto.from(o, orderService.blockedReason(o));
    }

    private List<OrderDto> filter(List<ProductionOrder> all, java.util.function.Predicate<ProductionOrder> p) {
        return all.stream().filter(p).map(this::toDto).toList();
    }
}
