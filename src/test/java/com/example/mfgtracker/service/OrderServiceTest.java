package com.example.mfgtracker.service;

import com.example.mfgtracker.domain.*;
import com.example.mfgtracker.exception.BusinessRuleException;
import com.example.mfgtracker.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTest {
    @Autowired OrderService orderService;
    @Autowired ProcessStepRepository stepRepo;
    @Autowired ResourceRepository resourceRepo;
    @Autowired StepResourceRequirementRepository reqRepo;
    @Autowired ResourceConsumptionRepository consumptionRepo;

    ProcessStep stepA, stepB;
    Resource steel;

    @BeforeEach
    void setUp() {
        stepA = stepRepo.save(new ProcessStep("A", "Step A", 1, null));
        stepB = stepRepo.save(new ProcessStep("B", "Step B", 2, 1));
        steel = resourceRepo.save(new Resource("STEEL", "Steel", ResourceType.MATERIAL, "kg", new BigDecimal("100")));
        reqRepo.save(new StepResourceRequirement(stepA, steel, new BigDecimal("2")));
    }

    @Test
    void newOrderStartsPending() {
        var o = orderService.create("Chair", 5);
        assertThat(o.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(o.getCurrentStep()).isNull();
    }

    @Test
    void advanceMovesThroughStepsInOrderAndCompletes() {
        var o = orderService.create("Chair", 5);

        orderService.advance(o.getId());
        assertThat(o.getCurrentStep().getCode()).isEqualTo("A");

        orderService.advance(o.getId());
        assertThat(o.getCurrentStep().getCode()).isEqualTo("B");

        orderService.advance(o.getId());
        assertThat(o.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(o.getCurrentStep()).isNull();
    }

    @Test
    void enteringStepConsumesResourcesByQuantity() {
        var o = orderService.create("Chair", 5);
        orderService.advance(o.getId());

        assertThat(steel.getAvailableQuantity()).isEqualByComparingTo("90");
        assertThat(consumptionRepo.findByOrderOrderByIdAsc(o)).hasSize(1);
    }

    @Test
    void cannotAdvanceWhenResourcesAreInsufficient() {
        var o = orderService.create("Chair", 60);

        assertThatThrownBy(() -> orderService.advance(o.getId()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Insufficient");
        assertThat(steel.getAvailableQuantity()).isEqualByComparingTo("100");
    }

    @Test
    void cannotAdvanceIntoFullStep() {
        var o1 = orderService.create("Chair", 1);
        var o2 = orderService.create("Table", 1);
        orderService.advance(o1.getId()); orderService.advance(o1.getId());
        orderService.advance(o2.getId());

        assertThatThrownBy(() -> orderService.advance(o2.getId()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("full capacity");
    }

    @Test
    void cannotAdvanceCompletedOrder() {
        var o = orderService.create("Chair", 1);
        orderService.advance(o.getId()); orderService.advance(o.getId()); orderService.advance(o.getId());

        assertThatThrownBy(() -> orderService.advance(o.getId()))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void blockedReasonMatchesWhatAdvanceWouldDo() {
        var ok = orderService.create("Chair", 5);
        var tooBig = orderService.create("Table", 60);

        assertThat(orderService.blockedReason(ok)).isNull();
        assertThat(orderService.blockedReason(tooBig)).contains("Insufficient");

        assertThat(steel.getAvailableQuantity()).isEqualByComparingTo("100");
    }

    @Test
    void historyIsRecorded() {
        var o = orderService.create("Chair", 1);
        orderService.advance(o.getId());

        assertThat(orderService.history(o)).extracting(OrderEvent::getType)
                .containsExactly(OrderEvent.Type.CREATED, OrderEvent.Type.STEP_ENTERED);
    }
}
