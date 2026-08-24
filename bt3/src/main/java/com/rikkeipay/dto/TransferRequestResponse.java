package com.rikkeipay.dto;

import java.util.List;

/**
 * DTO Record đại diện cho dữ liệu JSON cấu trúc phản hồi từ LLM
 * cho tính năng chuyển tiền RikkeiPay
 */
public record TransferRequestResponse(
    String status,
    String recipientAccountOrName,
    String targetBank,
    Double amount,
    String currency,
    List<String> missingFields,
    String message
) {}
