package com.lottery.admin.voucher.image;
public record ProcessedImage(byte[] bytes, String contentType, int width, int height, String sha256) { }
