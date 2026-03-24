package com.example.docmerge.controller;

import com.example.docmerge.common.ApiResponse;
import com.example.docmerge.model.vo.SystemHealthVO;
import com.example.docmerge.service.SystemHealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class SystemController {
    private final SystemHealthService systemHealthService;

    public SystemController(SystemHealthService systemHealthService) {
        this.systemHealthService = systemHealthService;
    }

    @GetMapping("/health")
    public ApiResponse<SystemHealthVO> health() {
        return ApiResponse.ok(systemHealthService.check());
    }
}
