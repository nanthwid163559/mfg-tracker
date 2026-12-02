package com.example.mfgtracker.web.api.dto;

import com.example.mfgtracker.domain.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() { }

    public record OrderDto(Long id, String orderNo, String productName, int quantity, String status,
                           Long currentStepId, String currentStep, Instant createdAt, Instant updatedAt,
                           Instant completedAt, String blockedReason) {
        public static OrderDto from(ProductionOrder o, String blockedReason) {
            ProcessStep s = o.getCurrentStep();
            return new OrderDto(o.getId(), o.getOrderNo(), o.getProductName(), o.getQuantity(),
                    o.getStatus().name(), s == null ? null : s.getId(), s == null ? null : s.getName(),
                    o.getCreatedAt(), o.getUpdatedAt(), o.getCompletedAt(), blockedReason);
        }
    }

    public record RequirementDto(String resourceCode, String resourceName, String unit, BigDecimal perUnit) {
        public static RequirementDto from(StepResourceRequirement r) {
            return new RequirementDto(r.getResource().getCode(), r.getResource().getName(),
                    r.getResource().getUnit(), r.getQuantityPerUnit());
        }
    }

    public record StepDto(Long id, String code, String name, int sequence, Integer capacity,
                          List<RequirementDto> requirements) { }

    public record BoardColumnDto(String key, String kind, String title, StepDto step, List<OrderDto> orders) { }

    public record ResourceDto(Long id, String code, String name, String type, String unit,
                              BigDecimal initial, BigDecimal used, BigDecimal available, int usedPercent) {
        public static ResourceDto from(Resource r) {
            return new ResourceDto(r.getId(), r.getCode(), r.getName(), r.getType().name(), r.getUnit(),
                    r.getInitialQuantity(), r.getUsedQuantity(), r.getAvailableQuantity(), r.getUsedPercent());
        }
    }

    public record ConsumptionDto(Long id, Long orderId, String orderNo, String step, String resource,
                                 String unit, BigDecimal quantity, Instant consumedAt) {
        public static ConsumptionDto from(ResourceConsumption c) {
            return new ConsumptionDto(c.getId(), c.getOrder().getId(), c.getOrder().getOrderNo(),
                    c.getStep().getName(), c.getResource().getName(), c.getResource().getUnit(),
                    c.getQuantity(), c.getConsumedAt());
        }
    }

    public record EventDto(Long id, String type, String fromStep, String toStep, String message, Instant occurredAt) {
        public static EventDto from(OrderEvent e) {
            return new EventDto(e.getId(), e.getType().name(), e.getFromStep(), e.getToStep(),
                    e.getMessage(), e.getOccurredAt());
        }
    }

    public record OrderDetailDto(OrderDto order, List<EventDto> events, List<ConsumptionDto> consumption) { }

    public record StatusSummaryDto(long pending, long inProgress, long completed, long total) { }

    public record CreateOrderRequest(
            @jakarta.validation.constraints.NotBlank
            @jakarta.validation.constraints.Size(max = 120) String productName,
            @jakarta.validation.constraints.Min(1)
            @jakarta.validation.constraints.Max(100_000) int quantity) { }
}
