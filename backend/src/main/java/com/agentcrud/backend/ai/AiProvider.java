package com.agentcrud.backend.ai;

/**
 * AI 提供商枚举
 */
public enum AiProvider {
    OPENAI("openai", "https://api.openai.com"),
    CLAUDE("claude", "https://api.anthropic.com"),
    DEEPSEEK("deepseek", "https://api.deepseek.com"),
    ZHIPU("zhipu", "https://open.bigmodel.cn/api/paas/v4"),
    MOONSHOT("moonshot", "https://api.moonshot.cn/v1");

    private final String name;
    private final String defaultBaseUrl;

    AiProvider(String name, String defaultBaseUrl) {
        this.name = name;
        this.defaultBaseUrl = defaultBaseUrl;
    }

    public String getName() {
        return name;
    }

    public String getDefaultBaseUrl() {
        return defaultBaseUrl;
    }

    public static AiProvider fromName(String name) {
        for (AiProvider provider : values()) {
            if (provider.name.equalsIgnoreCase(name)) {
                return provider;
            }
        }
        throw new IllegalArgumentException("Unknown AI provider: " + name);
    }
}
