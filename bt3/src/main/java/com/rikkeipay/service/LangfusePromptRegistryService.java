package com.rikkeipay.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Service quản lý và kết nối tới Langfuse Prompt Registry.
 * Hỗ trợ lấy prompt mẫu theo name/label và thực hiện binding tham số động.
 */
@Service
public class LangfusePromptRegistryService {

    private static final Logger log = LoggerFactory.getLogger(LangfusePromptRegistryService.class);

    /**
     * Lấy prompt từ Langfuse Prompt Registry và compile các tham số động
     *
     * @param promptName   Tên prompt mẫu trên registry (VD: "rikkeipay-transfer-prompt")
     * @param label        Nhãn phiên bản (VD: "production", "latest")
     * @param variables    Map chứa các tham số động (sender_name, current_balance, user_input)
     * @return Chuỗi Prompt đã được bọc đầy đủ giá trị tham số động
     */
    public String getCompiledPrompt(String promptName, String label, Map<String, Object> variables) {
        log.info("Lấy Prompt từ Langfuse Registry [Name: {}, Label: {}]", promptName, label);
        
        // Giả lập/Fetch prompt template từ Langfuse Prompt Registry API
        String rawTemplate = fetchPromptFromRegistry(promptName, label);

        // Đổ dữ liệu động vào Mustache Template {{variable}}
        String compiledPrompt = rawTemplate;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            compiledPrompt = compiledPrompt.replace(placeholder, value);
        }

        return compiledPrompt;
    }

    private String fetchPromptFromRegistry(String promptName, String label) {
        // Trong môi trường thực tế: 
        // return langfuseClient.getPrompt(promptName, label).getCompiledPrompt();
        
        // Đọc prompt template từ classpath resources (Prompt Registry fallback)
        try (InputStream is = new ClassPathResource("prompts/rikkeipay-transfer-prompt.txt").getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Không thể tải prompt template từ Registry fallback: {}", e.getMessage());
            throw new RuntimeException("Lỗi tải Langfuse Prompt Registry", e);
        }
    }
}
