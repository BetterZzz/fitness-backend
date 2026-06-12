package com.fitness.api.store;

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
@RequestMapping("/api/stores")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping
    public ApiResponse<StoreResponse> create(@Valid @RequestBody StoreCreateRequest request) {
        return ApiResponse.ok(storeService.create(request));
    }

    @GetMapping
    public ApiResponse<List<StoreResponse>> list(@RequestParam(required = false) String name,
                                                 @RequestParam(required = false) String status) {
        return ApiResponse.ok(storeService.list(name, status));
    }

    @PutMapping("/{id}")
    public ApiResponse<StoreResponse> update(@PathVariable Long id,
                                             @Valid @RequestBody StoreUpdateRequest request) {
        return ApiResponse.ok(storeService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<StoreResponse> updateStatus(@PathVariable Long id,
                                                   @Valid @RequestBody StoreStatusUpdateRequest request) {
        return ApiResponse.ok(storeService.updateStatus(id, request));
    }
}
