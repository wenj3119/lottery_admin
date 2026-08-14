package com.lottery.admin.selection.service;

import com.lottery.admin.game.entity.SelectionGameEntity;
import com.lottery.admin.game.service.StoreGameService;
import com.lottery.admin.selection.dto.*;
import com.lottery.admin.selection.model.*;
import com.lottery.admin.selection.validator.SelectionValidator;
import com.lottery.admin.store.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class SelectionPreviewService {
    private final StoreGameService storeGameService;
    private final SelectionValidator validator;
    private final StoreRepository storeRepository;

    public SelectionPreviewService(StoreGameService storeGameService, SelectionValidator validator, StoreRepository storeRepository) {
        this.storeGameService = storeGameService;
        this.validator = validator;
        this.storeRepository = storeRepository;
    }

    @Transactional(readOnly = true)
    public SelectionPreviewResult previewResult(java.util.UUID storeId, java.util.UUID gameId, SelectionPreviewRequest request) {
        SelectionGameEntity game = storeGameService.requireAvailableGameForStore(storeId, gameId);
        List<SelectionSetRequest> normalized = validator.validate(game.getRuleConfig(), request == null ? null : request.sets(), request == null ? null : request.multiple());
        int multiple = request.multiple();
        BigDecimal unitPrice = game.getUnitPrice().setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(normalized.size())).multiply(BigDecimal.valueOf(multiple)).setScale(2, RoundingMode.UNNECESSARY);
        String storeName = storeRepository.findById(storeId).orElseThrow().getName();
        NormalizedSelection selection = new NormalizedSelection(normalized.stream().map(set -> new NormalizedSelectionSet(set.groups().stream().map(group -> new NormalizedSelectionGroup(group.code(), List.copyOf(group.numbers()))).toList())).toList());
        return new SelectionPreviewResult(storeId, storeName, gameId, game.getName(), game.getRuleConfig(), selection, normalized.size(), multiple, unitPrice, total);
    }

    @Transactional(readOnly = true)
    public SelectionPreviewResponse preview(java.util.UUID storeId, java.util.UUID gameId, SelectionPreviewRequest request) {
        return response(previewResult(storeId, gameId, request));
    }

    public SelectionPreviewResponse response(SelectionPreviewResult result) {
        SelectionDraftResponse selection = new SelectionDraftResponse(result.selection().sets().stream().map(set -> new SelectionSetResponse(set.groups().stream().map(group -> new SelectionGroupResponse(group.code(), group.numbers())).toList())).toList());
        return new SelectionPreviewResponse(true, selection, result.quantity(), result.multiple(), result.unitPrice(), result.totalAmount());
    }
}
