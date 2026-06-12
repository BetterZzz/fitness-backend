package com.fitness.api.order;

import com.fitness.api.common.ApiResponse;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ApiResponse<List<OrderResponse>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Long storeId,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(required = false) String paymentStatus) {
        return ApiResponse.ok(orderService.list(keyword, storeId, status, paymentStatus));
    }

    @PostMapping
    public ApiResponse<OrderResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return ApiResponse.ok(orderService.create(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getDetail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getDetail(id));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<OrderResponse> updateStatus(@PathVariable Long id,
                                                   @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ApiResponse.ok(orderService.updateStatus(id, request));
    }
}
