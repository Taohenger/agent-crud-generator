package com.agentcrud.backend.ai;

/**
 * AI 连接测试结果
 */
public class ConnectionTestResult {

    private boolean success;
    private String provider;
    private String model;
    private int httpCode;
    private String message;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getHttpCode() { return httpCode; }
    public void setHttpCode(int httpCode) { this.httpCode = httpCode; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
