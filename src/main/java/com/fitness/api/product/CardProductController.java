package com.fitness.api.product;

import com.fitness.api.common.ApiResponse;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class CardProductController {

    private final CardProductService cardProductService;

    public CardProductController(CardProductService cardProductService) {
        this.cardProductService = cardProductService;
    }

    @GetMapping
    public ApiResponse<List<CardProductResponse>> list(@RequestParam(required = false) String name,
                                                       @RequestParam(required = false) String type,
                                                       @RequestParam(required = false) String status) {
        return ApiResponse.ok(cardProductService.list(name, type, status));
    }

    @PostMapping
    public ApiResponse<CardProductResponse> create(@Valid @RequestBody CardProductCreateRequest request) {
        return ApiResponse.ok(cardProductService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<CardProductResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody CardProductUpdateRequest request) {
        return ApiResponse.ok(cardProductService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<CardProductResponse> updateStatus(@PathVariable Long id,
                                                         @Valid @RequestBody CardProductStatusUpdateRequest request) {
        return ApiResponse.ok(cardProductService.updateStatus(id, request));
    }
}
