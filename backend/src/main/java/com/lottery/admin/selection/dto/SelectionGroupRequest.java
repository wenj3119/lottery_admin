package com.lottery.admin.selection.dto;

import java.util.List;

public record SelectionGroupRequest(String code, List<Integer> numbers) { }
