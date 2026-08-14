package com.lottery.admin.voucher.dto;
import java.time.Instant;
import java.util.UUID;
public record VoucherResponse(UUID id, UUID orderId, String fileName, String contentType, long fileSize, int imageWidth, int imageHeight, Instant uploadedAt, String description, String contentUrl) { }
