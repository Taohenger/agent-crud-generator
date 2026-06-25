/**
 * Agent-Native CRUD Generator
 * 
 * 项目级注释：AI驱动的全栈代码生成平台
 * 核心功能：自动化编译、错误处理和智能修复
 */

package com.agentcrud.backend.common;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 编译结果封装类
 * 
 * 类级注释：封装编译任务的执行结果，包含编译状态、错误信息、警告信息等
 * 用于前后端统一的编译结果传输格式
 * 
 * @author Agent Team
 * @version 1.0.0
 * @since 2026-06-25
 */
@Data
public class CompileResult {

    /**
     * 编译是否成功
     */
    private boolean success;

    /**
     * 编译任务ID
     */
    private String taskId;

    /**
     * 项目名称 (backend/frontend)
     */
    private String project;

    /**
     * 编译类型 (compile/test/build)
     */
    private String compileType;

    /**
     * 错误信息列表
     */
    private List<ErrorInfo> errors = new ArrayList<>();

    /**
     * 警告信息列表
     */
    private List<WarningInfo> warnings = new ArrayList<>();

    /**
     * 编译输出日志
     */
    private String output;

    /**
     * 编译耗时（毫秒）
     */
    private long duration;

    /**
     * 错误总数
     */
    private int errorCount;

    /**
     * 警告总数
     */
    private int warningCount;

    /**
     * AI修复建议
     */
    private String aiSuggestion;

    /**
     * 错误信息内部类
     */
    @Data
    public static class ErrorInfo {
        /**
         * 错误位置（文件路径:行号）
         */
        private String location;

        /**
         * 错误消息
         */
        private String message;

        /**
         * 错误类型 (SYNTAX/TYPE/MISSING/IMPORT/etc.)
         */
        private String type;

        /**
         * 错误代码片段
         */
        private String codeSnippet;

        /**
         * AI修复建议
         */
        private String suggestion;

        /**
         * 是否已修复
         */
        private boolean fixed;
    }

    /**
     * 警告信息内部类
     */
    @Data
    public static class WarningInfo {
        /**
         * 警告位置
         */
        private String location;

        /**
         * 警告消息
         */
        private String message;

        /**
         * 警告级别 (INFO/WARN/ERROR)
         */
        private String level;
    }
}
