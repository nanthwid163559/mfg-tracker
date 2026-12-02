package com.example.mfgtracker.web.api;

import com.example.mfgtracker.service.OrderService;
import com.example.mfgtracker.service.QueryService;
import com.example.mfgtracker.web.api.dto.ApiDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderApiController {
    private final OrderService orderService;
    private final QueryService query;

    public OrderApiController(OrderService orderService, QueryService query) {
        this.orderService = orderService;
        this.query = query;
    }

    @GetMapping("/overview")
    public StatusSummaryDto overview() { return query.summary(); }

    @GetMapping("/board")
    public List<BoardColumnDto> board() { return query.board(); }

    @GetMapping("/steps")
    public List<StepDto> steps() { return query.steps(); }

    @GetMapping("/orders")
    public List<OrderDto> orders() { return query.orders(); }

    @GetMapping("/orders/{id}")
    public OrderDetailDto order(@PathVariable Long id) { return query.orderDetail(id); }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@Valid @RequestBody CreateOrderRequest req) {
        Long id = orderService.create(req.productName(), req.quantity()).getId();
        return query.order(id);
    }

    @PostMapping("/orders/{id}/advance")
    public OrderDto advance(@PathVariable Long id) {
        orderService.advance(id);
        return query.order(id);
    }

    @GetMapping("/resources")
    public List<ResourceDto> resources() { return query.resources(); }

    @GetMapping("/resources/consumption")
    public List<ConsumptionDto> recentConsumption() { return query.recentConsumption(); }
}
