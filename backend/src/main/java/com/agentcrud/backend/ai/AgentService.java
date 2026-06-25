package com.agentcrud.backend.ai;

import com.agentcrud.backend.entity.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Agent 核心服务 - AI 驱动的代码生成引擎
 *
 * 这是项目的核心：Agent 读取 Task，调用 Skill，通过 AI 生成代码
 */
@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    @Autowired
    private AiService aiService;

    /**
     * 执行完整的工作流
     *
     * @param taskName 模块名称（如 "Customer"）
     * @param fields   字段定义（如 {"id":"Long", "name":"String"}）
     * @return 生成结果
     */
    public AgentResult executeWorkflow(String taskName, Map<String, String> fields) {
        log.info("=== Agent Workflow Started ===");
        log.info("Task: {}, Fields: {}", taskName, fields);

        AgentResult result = new AgentResult(taskName);

        try {
            // Step 1: 调用 generate-entity Skill
            log.info("Step 1: Calling generate-entity Skill...");
            String entityCode = generateEntity(taskName, fields);
            result.setEntityCode(entityCode);
            log.info("Entity generated: {} lines", entityCode.split("\n").length);

            // Step 2: 调用 generate-backend Skill
            log.info("Step 2: Calling generate-backend Skill...");
            String mapperCode = generateMapper(taskName);
            String serviceCode = generateService(taskName);
            String serviceImplCode = generateServiceImpl(taskName);
            String controllerCode = generateController(taskName, fields);
            result.setMapperCode(mapperCode);
            result.setServiceCode(serviceCode);
            result.setServiceImplCode(serviceImplCode);
            result.setControllerCode(controllerCode);
            log.info("Backend code generated");

            // Step 3: 调用 generate-frontend Skill
            log.info("Step 3: Calling generate-frontend Skill...");
            String listPageCode = generateFrontendList(taskName, fields);
            String apiCode = generateFrontendApi(taskName, fields);
            result.setFrontendListCode(listPageCode);
            result.setFrontendApiCode(apiCode);
            log.info("Frontend code generated");

            result.setSuccess(true);
            log.info("=== Agent Workflow Completed Successfully ===");

        } catch (Exception e) {
            log.error("Agent workflow failed: {}", e.getMessage());
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());

            // Step 4: 如果失败，调用 auto-fix Skill
            if (result.isAutoFixEnabled()) {
                log.info("Step 4: Calling auto-fix Skill...");
                String fixResult = autoFix(result.getErrorMessage(), "");
                result.setFixResult(fixResult);
            }
        }

        return result;
    }

    /**
     * generate-entity Skill: 通过 AI 生成 Entity 类
     */
    private String generateEntity(String entityName, Map<String, String> fields) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("生成 Java Entity 类:\n\n");
        prompt.append("实体名: ").append(entityName).append("\n");
        prompt.append("字段:\n");
        fields.forEach((name, type) ->
            prompt.append("  - ").append(name).append(": ").append(type).append("\n"));
        prompt.append("\n要求:\n");
        prompt.append("1. 使用 Lombok @Data\n");
        prompt.append("2. 使用 MyBatis Plus @TableName 和 @TableId(type=IdType.AUTO)\n");
        prompt.append("3. 包名: com.agentcrud.backend.entity\n");
        prompt.append("4. 只输出完整代码");

        return aiService.chat(prompt.toString());
    }

    /**
     * generate-backend Skill: 生成 Mapper
     */
    private String generateMapper(String entityName) {
        String prompt = String.format(
            "生成 MyBatis Plus Mapper 接口:\n" +
            "实体: %s\n" +
            "包名: com.agentcrud.backend.mapper\n" +
            "继承 BaseMapper<%s>\n" +
            "使用 @Mapper 注解\n" +
            "只输出完整代码", entityName, entityName);
        return aiService.chat(prompt);
    }

    /**
     * generate-backend Skill: 生成 Service 接口
     */
    private String generateService(String entityName) {
        String prompt = String.format(
            "生成 MyBatis Plus Service 接口:\n" +
            "实体: %s\n" +
            "包名: com.agentcrud.backend.service\n" +
            "继承 IService<%s>\n" +
            "只输出完整代码", entityName, entityName);
        return aiService.chat(prompt);
    }

    /**
     * generate-backend Skill: 生成 ServiceImpl
     */
    private String generateServiceImpl(String entityName) {
        String prompt = String.format(
            "生成 MyBatis Plus ServiceImpl 实现类:\n" +
            "实体: %s\n" +
            "包名: com.agentcrud.backend.service.impl\n" +
            "继承 ServiceImpl<%sMapper, %s>\n" +
            "实现 %sService 接口\n" +
            "使用 @Service 注解\n" +
            "只输出完整代码", entityName, entityName, entityName, entityName);
        return aiService.chat(prompt);
    }

    /**
     * generate-backend Skill: 生成 Controller
     */
    private String generateController(String entityName, Map<String, String> fields) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(String.format("生成 Spring Boot REST Controller:\n\n实体: %s\n", entityName));
        prompt.append("字段: ");
        fields.forEach((name, type) -> prompt.append(name).append("(").append(type).append(") "));
        prompt.append("\n\n要求:\n");
        prompt.append("1. 包名: com.agentcrud.backend.controller\n");
        prompt.append("2. @RequestMapping(\"/api/").append(entityName.toLowerCase()).append("\")\n");
        prompt.append("3. 提供 GET(列表), GET/page(分页), GET/{id}, POST, PUT, DELETE/{id}\n");
        prompt.append("4. 注入 Service\n");
        prompt.append("5. 只输出完整代码");
        return aiService.chat(prompt.toString());
    }

    /**
     * generate-frontend Skill: 生成 Vue 列表页
     */
    private String generateFrontendList(String moduleName, Map<String, String> fields) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(String.format("生成 Vue 3 CRUD 列表页:\n\n模块: %s\n", moduleName));
        prompt.append("字段: ");
        fields.forEach((name, type) -> prompt.append(name).append(", "));
        prompt.append("\n\n要求:\n");
        prompt.append("1. Vue 3 + TypeScript + Element Plus\n");
        prompt.append("2. 包含 el-table（列对应字段）\n");
        prompt.append("3. 包含分页 el-pagination\n");
        prompt.append("4. 包含新增/编辑弹窗 el-dialog + el-form\n");
        prompt.append("5. 包含删除确认\n");
        prompt.append("6. 使用 <script setup lang=\"ts\">\n");
        prompt.append("7. 只输出完整代码");
        return aiService.chat(prompt.toString());
    }

    /**
     * generate-frontend Skill: 生成 API 接口文件
     */
    private String generateFrontendApi(String moduleName, Map<String, String> fields) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(String.format("生成 TypeScript API 接口文件:\n\n模块: %s\n", moduleName));
        prompt.append("字段: ");
        fields.forEach((name, type) -> prompt.append(name).append(", "));
        prompt.append("\n\n要求:\n");
        prompt.append("1. 使用 axios\n");
        prompt.append("2. 定义 interface\n");
        prompt.append("3. 提供 list/page/getById/create/update/delete 方法\n");
        prompt.append("4. baseURL: '/api'\n");
        prompt.append("5. 只输出完整代码");
        return aiService.chat(prompt.toString());
    }

    /**
     * auto-fix Skill: 通过 AI 修复错误
     */
    private String autoFix(String errorMessage, String sourceCode) {
        String prompt = String.format(
            "修复以下代码错误:\n\n错误信息:\n%s\n\n源代码:\n%s\n\n请给出修复后的完整代码。",
            errorMessage, sourceCode);
        return aiService.chat(prompt);
    }
}
