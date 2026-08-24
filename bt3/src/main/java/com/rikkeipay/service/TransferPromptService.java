package com.rikkeipay.service;

import com.rikkeipay.dto.TransferRequestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Service thực thi trích xuất intent chuyển tiền RikkeiPay
 * bằng cách truy xuất Prompt Registry, binding tham số động và gọi LLM ChatClient.
 */
@Service
public class TransferPromptService {

    private static final Logger log = LoggerFactory.getLogger(TransferPromptService.class);

    private final LangfusePromptRegistryService promptRegistryService;
    private final ChatClient chatClient;

    public TransferPromptService(LangfusePromptRegistryService promptRegistryService,
                                 ChatClient.Builder chatClientBuilder) {
        this.promptRegistryService = promptRegistryService;
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Trích xuất yêu cầu chuyển tiền từ câu lệnh người dùng
     *
     * @param senderName     Tên người gửi (chủ tài khoản)
     * @param currentBalance Số dư khả dụng hiện tại (VND)
     * @param userInput      Câu lệnh nhập từ giao diện chat
     * @return DTO TransferRequestResponse chứa thông tin trích xuất JSON cấu trúc
     */
    public TransferRequestResponse processTransferIntent(String senderName, double currentBalance, String userInput) {
        log.info("Xử lý intent chuyển tiền cho User: [{}], Số dư: [{} VND], Input: [{}]",
                senderName, currentBalance, userInput);

        // 1. Tạo Map chứa các tham số động
        Map<String, Object> promptVariables = Map.of(
            "sender_name", senderName,
            "current_balance", String.format("%.0f", currentBalance),
            "user_input", userInput
        );

        // 2. Truy xuất Prompt từ Langfuse Prompt Registry với label 'production' và binding biến động
        String compiledPrompt = promptRegistryService.getCompiledPrompt(
            "rikkeipay-transfer-prompt",
            "production",
            promptVariables
        );

        log.debug("Prompt đã được binding hoàn chỉnh:\n{}", compiledPrompt);

        // 3. Gọi LLM qua Spring AI ChatClient và nhận Structured JSON Output
        try {
            TransferRequestResponse response = chatClient.prompt()
                .user(compiledPrompt)
                .call()
                .entity(TransferRequestResponse.class);

            log.info("Kết quả trích xuất intent thành công: Status=[{}], Amount=[{}], Bank=[{}]",
                    response.status(), response.amount(), response.targetBank());

            return response;

        } catch (Exception e) {
            log.error("Lỗi khi xử lý trích xuất intent qua ChatClient: {}", e.getMessage(), e);
            throw new RuntimeException("Lỗi hệ thống phân tích lệnh chuyển tiền", e);
        }
    }
}
