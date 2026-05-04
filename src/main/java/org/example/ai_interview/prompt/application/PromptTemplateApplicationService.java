package org.example.ai_interview.prompt.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.prompt.domain.PromptTemplateEntity;
import org.example.ai_interview.prompt.infrastructure.mapper.PromptTemplateMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * Prompt 模板应用服务。
 *
 * CTO 视角：
 * Prompt 模板支持从数据库动态加载，支持变量替换和版本管理。
 */
@Service
public class PromptTemplateApplicationService {

    private final PromptTemplateMapper promptTemplateMapper;

    public PromptTemplateApplicationService(PromptTemplateMapper promptTemplateMapper) {
        this.promptTemplateMapper = promptTemplateMapper;
    }

    /*
     * 分页查询 Prompt 模板。
     *
     * @param page 页码
     * @param pageSize 每页大小
     * @param category 分类筛选
     * @return 分页结果
     */
    public PageResponse<PromptTemplateEntity> listTemplates(int page, int pageSize, String category) {
        Page<PromptTemplateEntity> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<PromptTemplateEntity> wrapper = new LambdaQueryWrapper<PromptTemplateEntity>()
                .eq(PromptTemplateEntity::getStatus, "ACTIVE");

        if (StringUtils.hasText(category)) {
            wrapper.eq(PromptTemplateEntity::getCategory, category);
        }

        wrapper.orderByDesc(PromptTemplateEntity::getUpdatedAt);

        Page<PromptTemplateEntity> result = promptTemplateMapper.selectPage(pageParam, wrapper);

        PageResponse<PromptTemplateEntity> response = new PageResponse<>();
        response.setPage(result.getCurrent());
        response.setPageSize(result.getSize());
        response.setTotal(result.getTotal());
        response.setItems(result.getRecords());
        return response;
    }

    /*
     * 查询单个 Prompt 模板。
     *
     * @param id 模板 ID
     * @return 模板信息
     */
    public PromptTemplateEntity getTemplate(Long id) {
        PromptTemplateEntity template = promptTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException("PROMPT_TEMPLATE_NOT_FOUND", "Prompt 模板不存在", HttpStatus.NOT_FOUND);
        }
        return template;
    }

    /*
     * 通过模板编码查询 Prompt 模板。
     *
     * @param templateCode 模板编码
     * @return 模板信息
     */
    public PromptTemplateEntity getTemplateByCode(String templateCode) {
        LambdaQueryWrapper<PromptTemplateEntity> wrapper = new LambdaQueryWrapper<PromptTemplateEntity>()
                .eq(PromptTemplateEntity::getTemplateCode, templateCode)
                .eq(PromptTemplateEntity::getStatus, "ACTIVE");
        PromptTemplateEntity template = promptTemplateMapper.selectOne(wrapper);
        if (template == null) {
            throw new BusinessException("PROMPT_TEMPLATE_NOT_FOUND", "Prompt 模板不存在: " + templateCode, HttpStatus.NOT_FOUND);
        }
        return template;
    }

    /*
     * 创建 Prompt 模板。
     *
     * @param template 模板信息
     * @return 创建后的模板
     */
    public PromptTemplateEntity createTemplate(PromptTemplateEntity template) {
        LambdaQueryWrapper<PromptTemplateEntity> wrapper = new LambdaQueryWrapper<PromptTemplateEntity>()
                .eq(PromptTemplateEntity::getTemplateCode, template.getTemplateCode());
        if (promptTemplateMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("PROMPT_TEMPLATE_EXISTS", "Prompt 模板编码已存在", HttpStatus.CONFLICT);
        }

        template.setVersion(1);
        template.setStatus("ACTIVE");
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());

        promptTemplateMapper.insert(template);
        return template;
    }

    /*
     * 更新 Prompt 模板。
     *
     * @param id 模板 ID
     * @param template 更新信息
     * @return 更新后的模板
     */
    public PromptTemplateEntity updateTemplate(Long id, PromptTemplateEntity template) {
        PromptTemplateEntity existing = getTemplate(id);

        if (StringUtils.hasText(template.getTemplateName())) {
            existing.setTemplateName(template.getTemplateName());
        }
        if (template.getCategory() != null) {
            existing.setCategory(template.getCategory());
        }
        if (template.getSystemPrompt() != null) {
            existing.setSystemPrompt(template.getSystemPrompt());
        }
        if (template.getUserPromptTemplate() != null) {
            existing.setUserPromptTemplate(template.getUserPromptTemplate());
        }

        existing.setVersion(existing.getVersion() + 1);
        existing.setUpdatedAt(LocalDateTime.now());

        promptTemplateMapper.updateById(existing);
        return existing;
    }

    /*
     * 删除 Prompt 模板（软删除）。
     *
     * @param id 模板 ID
     */
    public void deleteTemplate(Long id) {
        PromptTemplateEntity template = getTemplate(id);
        template.setStatus("DELETED");
        template.setUpdatedAt(LocalDateTime.now());
        promptTemplateMapper.updateById(template);
    }

    /*
     * 渲染 Prompt 模板，替换变量。
     *
     * @param templateCode 模板编码
     * @param variables 变量映射
     * @return 渲染后的 Prompt
     */
    public Map<String, String> renderTemplate(String templateCode, Map<String, String> variables) {
        PromptTemplateEntity template = getTemplateByCode(templateCode);

        String systemPrompt = renderText(template.getSystemPrompt(), variables);
        String userPrompt = renderText(template.getUserPromptTemplate(), variables);

        return Map.of(
                "systemPrompt", systemPrompt,
                "userPrompt", userPrompt
        );
    }

    /*
     * 渲染文本，替换 ${variable} 占位符。
     *
     * @param text 模板文本
     * @param variables 变量映射
     * @return 渲染后的文本
     */
    private String renderText(String text, Map<String, String> variables) {
        if (text == null || variables == null) {
            return text;
        }

        Pattern pattern = Pattern.compile("\\$\\{([^}]+)}");
        Matcher matcher = pattern.matcher(text);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = variables.getOrDefault(varName, "");
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);

        return result.toString();
    }
}
