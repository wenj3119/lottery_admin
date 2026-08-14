package com.lottery.admin.selection.dto;

import java.util.List;

public record SelectionPreviewRequest(List<SelectionSetRequest> sets, Integer multiple) { }
