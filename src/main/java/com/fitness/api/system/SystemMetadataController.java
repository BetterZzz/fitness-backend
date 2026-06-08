package com.fitness.api.system;

import com.fitness.api.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemMetadataController {

    private final SystemMetadataService systemMetadataService;

    public SystemMetadataController(SystemMetadataService systemMetadataService) {
        this.systemMetadataService = systemMetadataService;
    }

    @GetMapping("/metadata")
    public ApiResponse<SystemMetadata> metadata() {
        return ApiResponse.ok(systemMetadataService.getMetadata());
    }
}
