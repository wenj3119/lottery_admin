package com.lottery.admin.selection.service;

import com.lottery.admin.game.entity.GameStatus;
import com.lottery.admin.game.entity.SelectionGameEntity;
import com.lottery.admin.game.dto.GameRuleConfig;
import com.lottery.admin.game.dto.NumberGroupRule;
import com.lottery.admin.game.service.StoreGameService;
import com.lottery.admin.selection.dto.*;
import com.lottery.admin.selection.validator.SelectionValidator;
import com.lottery.admin.store.repository.StoreRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class SelectionPreviewServiceTest {
    @Test void calculatesBigDecimalPriceAndReturnsNormalizedSelection() {
        StoreGameService stores = Mockito.mock(StoreGameService.class); StoreRepository storeRepository = Mockito.mock(StoreRepository.class); SelectionGameEntity game = new SelectionGameEntity();
        game.setStatus(GameStatus.ENABLED); game.setUnitPrice(new BigDecimal("2.00")); game.setRuleConfig(new GameRuleConfig(List.of(new NumberGroupRule("A", "组", 1, 10, 2, false)), 5));
        UUID store = UUID.randomUUID(), id = UUID.randomUUID(); when(stores.requireAvailableGameForStore(store, id)).thenReturn(game); var storeEntity = new com.lottery.admin.store.entity.StoreEntity(); storeEntity.setName("Demo Store"); when(storeRepository.findById(store)).thenReturn(java.util.Optional.of(storeEntity));
        var service = new SelectionPreviewService(stores, new SelectionValidator(), storeRepository);
        var result = service.preview(store, id, new SelectionPreviewRequest(List.of(new SelectionSetRequest(List.of(new SelectionGroupRequest("A", List.of(2, 1)))), new SelectionSetRequest(List.of(new SelectionGroupRequest("A", List.of(4, 3))))), 5));
        assertThat(result.quantity()).isEqualTo(2); assertThat(result.totalAmount()).isEqualByComparingTo(new BigDecimal("20.00")); assertThat(result.selection().sets().getFirst().groups().getFirst().numbers()).containsExactly(1, 2);
    }
}
