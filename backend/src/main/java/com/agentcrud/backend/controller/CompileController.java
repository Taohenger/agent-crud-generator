/**
 * Agent-Native CRUD Generator
 * 
 * 项目级注释：AI驱动的全栈代码生成平台
 * 核心功能：自动化编译、错误处理和智能修复
 */

package com.agentcrud.backend.controller;

import com.agentcrud.backend.ai.AiService;
import com.agentcrud.backend.common.CompileResult;
import com.agentcrud.backend.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 编译控制器
 * 
 * 类级注释：处理编译相关的请求，包括：
 * - 执行 Maven 编译
 * - 收集和分析编译错误
 * - 调用 AI 进行错误诊断和修复建议
 * - 执行自动修复
 * 
 * @author Agent Team
 * @version 1.0.0
 * @since 2026-06-25
 */
@Slf4j
@RestController
@RequestMapping("/api/compile")
@CrossOrigin(origins = "*")
public class CompileController {

    @Autowired
    private AiService aiService;

    /**
     * 执行编译
     * 
     * 方法注释：执行 Maven 编译任务，收集错误和警告信息
     * 
     * @param project 项目名称 (backend/frontend)
     * @param compileType 编译类型 (compile/test/build)
     * @return 编译结果
     */
    @PostMapping("/run")
    public Result<CompileResult> runCompile(
            @RequestParam(defaultValue = "backend") String project,
            @RequestParam(defaultValue = "compile") String compileType) {
        
        log.info("开始执行编译任务: project={}, type={}", project, compileType);
        
        long startTime = System.currentTimeMillis();
        String taskId = UUID.randomUUID().toString();
        
        CompileResult result = new CompileResult();
        result.setTaskId(taskId);
        result.setProject(project);
        result.setCompileType(compileType);
        
        try {
            // 确定项目路径和编译命令
            String projectPath;
            String compileCommand;
            
            if ("backend".equals(project)) {
                projectPath = System.getProperty("user.dir") + "/backend";
                compileCommand = "mvn clean " + compileType;
            } else {
                projectPath = System.getProperty("user.dir") + "/frontend";
                compileCommand = "npm run build";
            }
            
            // 执行编译命令
            ProcessBuilder pb = new ProcessBuilder();
            pb.directory(new java.io.File(projectPath));
            
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                pb.command("cmd.exe", "/c", compileCommand);
            } else {
                pb.command("bash", "-c", compileCommand);
            }
            
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            // 读取编译输出
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    parseLine(line, result);
                }
            }
            
            // 等待编译完成
            int exitCode = process.waitFor();
            
            long duration = System.currentTimeMillis() - startTime;
            result.setDuration(duration);
            result.setOutput(output.toString());
            result.setSuccess(exitCode == 0);
            
            // 如果有错误，调用 AI 分析
            if (!result.isSuccess() && result.getErrorCount() > 0) {
                analyzeErrorsWithAI(result);
            }
            
            log.info("编译任务完成: taskId={}, success={}, errors={}, duration={}ms", 
                    taskId, result.isSuccess(), result.getErrorCount(), duration);
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("编译任务执行失败: taskId=" + taskId, e);
            result.setSuccess(false);
            CompileResult.ErrorInfo error = new CompileResult.ErrorInfo();
            error.setMessage("编译执行失败: " + e.getMessage());
            error.setType("EXECUTION_ERROR");
            result.getErrors().add(error);
            return Result.error("编译任务执行失败: " + e.getMessage());
        }
    }

    /**
     * 使用 AI 分析错误并生成修复建议
     * 
     * 方法注释：调用 AI 服务分析编译错误，生成智能修复建议
     * 
     * @param result 编译结果
     */
    private void analyzeErrorsWithAI(CompileResult result) {
        try {
            // 构建错误摘要
            StringBuilder errorSummary = new StringBuilder();
            errorSummary.append("编译失败，发现 ").append(result.getErrorCount()).append(" 个错误：\n\n");
            
            for (CompileResult.ErrorInfo error : result.getErrors()) {
                errorSummary.append("- ").append(error.getLocation())
                           .append(": ").append(error.getMessage()).append("\n");
            }
            
            // 调用 AI 分析
            String aiPrompt = "你是一个Java/Spring Boot专家。请分析以下编译错误，并提供详细的修复建议：\n\n" 
                             + errorSummary.toString() 
                             + "\n\n请提供：\n1. 错误根因分析\n2. 具体的修复步骤\n3. 需要修改的代码（如果需要）";
            
            String aiResponse = aiService.generateResponse(aiPrompt);
            result.setAiSuggestion(aiResponse);
            
            // 更新每个错误的修复建议
            for (CompileResult.ErrorInfo error : result.getErrors()) {
                if (error.getSuggestion() == null || error.getSuggestion().isEmpty()) {
                    error.setSuggestion("请参考上方AI建议进行修复");
                }
            }
            
            log.info("AI错误分析完成: taskId={}", result.getTaskId());
            
        } catch (Exception e) {
            log.error("AI错误分析失败", e);
            result.setAiSuggestion("AI分析暂时不可用，请手动检查错误信息");
        }
    }

    /**
     * 解析编译输出行
     * 
     * 方法注释：逐行解析编译输出，提取错误和警告信息
     * 支持 Maven 和 npm 的输出格式
     * 
     * @param line 编译输出行
     * @param result 编译结果对象
     */
    private void parseLine(String line, CompileResult result) {
        // Maven 错误格式: [ERROR] /path/to/file.java:123:45 - error message
        Pattern mavenError = Pattern.compile("\\[ERROR\\]\\s+(.+?):(\\d+):(?:\\d+)?\\s+-\\s+(.+)");
        Matcher mavenMatcher = mavenError.matcher(line);
        
        if (mavenMatcher.find()) {
            CompileResult.ErrorInfo error = new CompileResult.ErrorInfo();
            error.setLocation(mavenMatcher.group(1) + ":" + mavenMatcher.group(2));
            error.setMessage(mavenMatcher.group(3));
            error.setType(classifyError(mavenMatcher.group(3)));
            result.getErrors().add(result.getErrorCount(), error);
            result.setErrorCount(result.getErrorCount() + 1);
            return;
        }
        
        // Maven 警告格式: [WARNING] /path/to/file.java:123 - warning message
        Pattern mavenWarning = Pattern.compile("\\[WARNING\\]\\s+(.+?):(\\d+):(?:\\d+)?\\s+-\\s+(.+)");
        Matcher warningMatcher = mavenWarning.matcher(line);
        
        if (warningMatcher.find()) {
            CompileResult.WarningInfo warning = new CompileResult.WarningInfo();
            warning.setLocation(warningMatcher.group(1) + ":" + warningMatcher.group(2));
            warning.setMessage(warningMatcher.group(3));
            warning.setLevel("WARN");
            result.getWarnings().add(warning);
            result.setWarningCount(result.getWarningCount() + 1);
            return;
        }
        
        // npm/Node 错误格式: error in /path/to/file - error message
        Pattern npmError = Pattern.compile("error\\s+in\\s+(.+?)\\s+-\\s+(.+)");
        Matcher npmMatcher = npmError.matcher(line);
        
        if (npmMatcher.find()) {
            CompileResult.ErrorInfo error = new CompileResult.ErrorInfo();
            error.setLocation(npmMatcher.group(1));
            error.setMessage(npmMatcher.group(2));
            error.setType(classifyError(npmMatcher.group(2)));
            result.getErrors().add(result.getErrorCount(), error);
            result.setErrorCount(result.getErrorCount() + 1);
        }
    }

    /**
     * 错误类型分类
     * 
     * 方法注释：根据错误消息分类错误类型，便于后续的自动修复
     * 
     * @param message 错误消息
     * @return 错误类型
     */
    private String classifyError(String message) {
        String lowerMessage = message.toLowerCase();
        
        if (lowerMessage.contains("cannot find symbol") || lowerMessage.contains("symbol not found")) {
            return "MISSING_SYMBOL";
        } else if (lowerMessage.contains("cannot access") || lowerMessage.contains("invalid access")) {
            return "ACCESS_ERROR";
        } else if (lowerMessage.contains("package") && lowerMessage.contains("does not exist")) {
            return "MISSING_PACKAGE";
        } else if (lowerMessage.contains("syntax error") || lowerMessage.contains("unexpected token")) {
            return "SYNTAX_ERROR";
        } else if (lowerMessage.contains("type mismatch") || lowerMessage.contains("incompatible types")) {
            return "TYPE_MISMATCH";
        } else if (lowerMessage.contains("method") && lowerMessage.contains("does not override")) {
            return "OVERRIDE_ERROR";
        } else if (lowerMessage.contains("constructor") && lowerMessage.contains("not found")) {
            return "MISSING_CONSTRUCTOR";
        } else {
            return "UNKNOWN";
        }
    }

    /**
     * 获取错误修复建议
     * 
     * 方法注释：针对特定错误获取详细的修复建议
     * 
     * @param errorType 错误类型
     * @param errorMessage 错误消息
     * @return 修复建议
     */
    @GetMapping("/suggestion")
    public Result<String> getFixSuggestion(
            @RequestParam String errorType,
            @RequestParam String errorMessage) {
        
        try {
            String prompt = "错误类型: " + errorType + "\n错误消息: " + errorMessage 
                           + "\n\n请提供具体的修复代码或修复步骤：";
            
            String suggestion = aiService.generateResponse(prompt);
            return Result.success(suggestion);
            
        } catch (Exception e) {
            log.error("获取修复建议失败", e);
            return Result.error("获取修复建议失败: " + e.getMessage());
        }
    }
}
