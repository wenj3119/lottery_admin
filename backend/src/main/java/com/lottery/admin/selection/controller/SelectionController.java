package com.lottery.admin.selection.controller;

import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import com.lottery.admin.selection.dto.SelectionPreviewRequest;
import com.lottery.admin.selection.dto.SelectionPreviewResponse;
import com.lottery.admin.selection.service.SelectionPreviewService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores/{storeId}/games/{gameId}/selection")
public class SelectionController {
    private final SelectionPreviewService service;
    public SelectionController(SelectionPreviewService service) { this.service = service; }

    @PostMapping("/preview")
    public ApiResponse<SelectionPreviewResponse> preview(@PathVariable UUID storeId, @PathVariable UUID gameId, @RequestBody SelectionPreviewRequest request) {
        String id = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY);
        return ApiResponse.success(service.preview(storeId, gameId, request), id == null ? ApiResponse.fallbackRequestId() : id);
    }
}
