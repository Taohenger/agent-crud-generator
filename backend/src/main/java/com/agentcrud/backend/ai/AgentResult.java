package com.agentcrud.backend.ai;

import java.util.Map;

/**
 * Agent 执行结果
 */
public class AgentResult {

    private String taskName;
    private boolean success;
    private String errorMessage;
    private boolean autoFixEnabled = true;
    private String fixResult;

    // 生成的代码
    private String entityCode;
    private String mapperCode;
    private String serviceCode;
    private String serviceImplCode;
    private String controllerCode;
    private String frontendListCode;
    private String frontendApiCode;

    public AgentResult(String taskName) {
        this.taskName = taskName;
    }

    // Getters and Setters
    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public boolean isAutoFixEnabled() { return autoFixEnabled; }
    public void setAutoFixEnabled(boolean autoFixEnabled) { this.autoFixEnabled = autoFixEnabled; }

    public String getFixResult() { return fixResult; }
    public void setFixResult(String fixResult) { this.fixResult = fixResult; }

    public String getEntityCode() { return entityCode; }
    public void setEntityCode(String entityCode) { this.entityCode = entityCode; }

    public String getMapperCode() { return mapperCode; }
    public void setMapperCode(String mapperCode) { this.mapperCode = mapperCode; }

    public String getServiceCode() { return serviceCode; }
    public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }

    public String getServiceImplCode() { return serviceImplCode; }
    public void setServiceImplCode(String serviceImplCode) { this.serviceImplCode = serviceImplCode; }

    public String getControllerCode() { return controllerCode; }
    public void setControllerCode(String controllerCode) { this.controllerCode = controllerCode; }

    public String getFrontendListCode() { return frontendListCode; }
    public void setFrontendListCode(String frontendListCode) { this.frontendListCode = frontendListCode; }

    public String getFrontendApiCode() { return frontendApiCode; }
    public void setFrontendApiCode(String frontendApiCode) { this.frontendApiCode = frontendApiCode; }
}
