package com.lottery.admin.selection.dto;

import java.math.BigDecimal;
import java.util.List;

public record SelectionPreviewResponse(boolean valid, SelectionDraftResponse selection,
                                       int quantity, int multiple, BigDecimal unitPrice,
                                       BigDecimal totalAmount) { }
