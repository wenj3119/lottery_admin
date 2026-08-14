package com.lottery.admin.order.dto;

import java.util.List;

public record OrderDetailTimelineResponse(List<OrderTimelineItemResponse> items) { }
