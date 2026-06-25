package com.agentcrud.backend.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * AI 服务 - 负责与大语言模型通信
 *
 * 支持 OpenAI / Claude / DeepSeek / 智谱 / Moonshot 等提供商
 * 通过 ai-config.yml 或环境变量配置连接信息
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    @Value("${ai.provider:openai}")
    private String provider;

    @Value("${ai.model:gpt-4o}")
    private String model;

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.base-url:https://api.openai.com}")
    private String baseUrl;

    @Value("${ai.temperature:0.2}")
    private double temperature;

    @Value("${ai.max-tokens:4096}")
    private int maxTokens;

    @Value("${ai.timeout:60000}")
    private int timeout;

    /**
     * 测试连接 - 用一条简单消息验证 API 是否可用
     *
     * @param testProvider 提供商
     * @param testModel    模型
     * @param testApiKey   API Key
     * @param testBaseUrl  Base URL
     * @return 连接测试结果
     */
    public ConnectionTestResult testConnection(String testProvider, String testModel,
                                                String testApiKey, String testBaseUrl) {
        log.info("Testing AI connection - Provider: {}, Model: {}", testProvider, testModel);

        ConnectionTestResult result = new ConnectionTestResult();
        result.setProvider(testProvider);
        result.setModel(testModel);

        try {
            String endpoint;
            switch (testProvider.toLowerCase()) {
                case "claude":
                    endpoint = testBaseUrl + "/v1/messages";
                    break;
                case "zhipu":
                    endpoint = testBaseUrl + "/chat/completions";
                    break;
                default:
                    endpoint = testBaseUrl + "/v1/chat/completions";
                    break;
            }

            String body = String.format(
                "{\"model\":\"%s\",\"messages\":[{\"role\":\"user\",\"content\":\"Hi, reply with OK\"}],\"max_tokens\":10}",
                testModel
            );

            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + testApiKey);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            result.setHttpCode(code);

            if (code == 200) {
                result.setSuccess(true);
                result.setMessage("连接成功");
            } else {
                result.setSuccess(false);
                StringBuilder errBody = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        errBody.append(line);
                    }
                } catch (Exception ignored) {}
                result.setMessage("HTTP " + code + ": " + truncate(errBody.toString(), 200));
            }

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage(e.getMessage());
        }

        return result;
    }

    /**
     * 发送提示到 AI 模型，获取生成的代码
     *
     * @param prompt 提示词
     * @return AI 生成的响应内容
     */
    public String chat(String prompt) {
        log.info("AI Request - Provider: {}, Model: {}", provider, model);
        log.debug("AI Prompt: {}", prompt.substring(0, Math.min(200, prompt.length())));

        try {
            String requestBody = buildRequestBody(prompt);
            String response = sendHttpRequest(requestBody);
            String content = parseResponse(response);

            log.info("AI Response received, length: {}", content.length());
            return content;

        } catch (Exception e) {
            log.error("AI request failed: {}", e.getMessage());
            throw new RuntimeException("AI 服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建请求体（OpenAI 兼容格式）
     * Claude / DeepSeek / 智谱 / Moonshot 均兼容此格式
     */
    private String buildRequestBody(String prompt) {
        return String.format(
            "{\"model\":\"%s\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}],\"temperature\":%.1f,\"max_tokens\":%d}",
            model,
            escapeJson(prompt),
            temperature,
            maxTokens
        );
    }

    /**
     * 发送 HTTP 请求到 AI API
     */
    private String sendHttpRequest(String requestBody) throws Exception {
        String endpoint = resolveEndpoint();

        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setConnectTimeout(timeout);
        conn.setReadTimeout(timeout);
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("AI API returned HTTP " + responseCode);
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        return response.toString();
    }

    /**
     * 解析 AI 响应，提取生成内容
     */
    private String parseResponse(String jsonResponse) {
        // 简单解析 OpenAI 兼容格式的响应
        int contentStart = jsonResponse.indexOf("\"content\"");
        if (contentStart == -1) {
            throw new RuntimeException("无法解析 AI 响应: 未找到 content 字段");
        }

        int colonIndex = jsonResponse.indexOf(":", contentStart);
        int quoteStart = jsonResponse.indexOf("\"", colonIndex + 1);
        int quoteEnd = jsonResponse.indexOf("\"", quoteStart + 1);

        if (quoteStart == -1 || quoteEnd == -1) {
            throw new RuntimeException("无法解析 AI 响应: content 格式错误");
        }

        return unescapeJson(jsonResponse.substring(quoteStart + 1, quoteEnd));
    }

    /**
     * 根据提供商解析 API 端点
     */
    private String resolveEndpoint() {
        switch (provider.toLowerCase()) {
            case "openai":
            case "deepseek":
            case "moonshot":
                return baseUrl + "/v1/chat/completions";
            case "claude":
                return baseUrl + "/v1/messages";
            case "zhipu":
                return baseUrl + "/chat/completions";
            default:
                return baseUrl + "/v1/chat/completions";
        }
    }

    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "")
                  .replace("\t", "\\t");
    }

    private String unescapeJson(String text) {
        return text.replace("\\n", "\n")
                  .replace("\\\"", "\"")
                  .replace("\\t", "\t")
                  .replace("\\\\", "\\");
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }
}
