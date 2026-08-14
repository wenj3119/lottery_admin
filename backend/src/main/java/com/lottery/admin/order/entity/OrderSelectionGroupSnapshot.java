package com.lottery.admin.order.entity;

import java.util.List;

public record OrderSelectionGroupSnapshot(String code, List<Integer> numbers) { }
