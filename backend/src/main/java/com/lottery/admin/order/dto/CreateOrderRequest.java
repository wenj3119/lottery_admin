package com.lottery.admin.order.dto;

import com.lottery.admin.selection.dto.SelectionPreviewRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateOrderRequest(@NotNull UUID storeId, @NotNull UUID gameId, @NotNull @Valid SelectionPreviewRequest selection) { }
