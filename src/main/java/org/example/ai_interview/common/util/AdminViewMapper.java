package org.example.ai_interview.common.util;

import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.example.ai_interview.ai.domain.PromptConfigEntity;
import org.example.ai_interview.ai.interfaces.dto.LlmProviderConfigResponse;
import org.example.ai_interview.ai.interfaces.dto.PromptConfigResponse;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.enterprise.domain.OrganizationEntity;
import org.example.ai_interview.enterprise.interfaces.dto.OrganizationResponse;
import org.example.ai_interview.question.domain.InterviewTemplateEntity;
import org.example.ai_interview.question.domain.QuestionBankEntity;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplateResponse;
import org.example.ai_interview.question.interfaces.dto.QuestionBankResponse;
import org.example.ai_interview.rbac.domain.PermissionEntity;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.interfaces.dto.PermissionResponse;
import org.example.ai_interview.rbac.interfaces.dto.RoleResponse;
import org.example.ai_interview.user.interfaces.dto.UserAdminResponse;

/*
 * 后台视图对象转换器。
 *
 * CTO 视角：
 * Controller 不应该直接暴露 Entity，Response DTO 是对外契约，Entity 是内部持久化对象。
 */
public final class AdminViewMapper {

    private AdminViewMapper() {
    }

    public static UserAdminResponse toUserResponse(UserEntity entity) {
        UserAdminResponse response = new UserAdminResponse();
        response.setId(entity.getId());
        response.setExternalId(entity.getExternalId());
        response.setUsername(entity.getUsername());
        response.setDisplayName(entity.getDisplayName());
        response.setRole(entity.getRole());
        response.setStatus(entity.getStatus());
        response.setOrganizationId(entity.getOrganizationId());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static RoleResponse toRoleResponse(RoleEntity entity) {
        RoleResponse response = new RoleResponse();
        response.setId(entity.getId());
        response.setRoleCode(entity.getRoleCode());
        response.setRoleName(entity.getRoleName());
        response.setDescriptionText(entity.getDescriptionText());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static PermissionResponse toPermissionResponse(PermissionEntity entity) {
        PermissionResponse response = new PermissionResponse();
        response.setId(entity.getId());
        response.setPermissionCode(entity.getPermissionCode());
        response.setPermissionName(entity.getPermissionName());
        response.setModuleCode(entity.getModuleCode());
        response.setDescriptionText(entity.getDescriptionText());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static OrganizationResponse toOrganizationResponse(OrganizationEntity entity) {
        OrganizationResponse response = new OrganizationResponse();
        response.setId(entity.getId());
        response.setOrgCode(entity.getOrgCode());
        response.setOrgName(entity.getOrgName());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static QuestionBankResponse toQuestionResponse(QuestionBankEntity entity) {
        QuestionBankResponse response = new QuestionBankResponse();
        response.setId(entity.getId());
        response.setQuestionCode(entity.getQuestionCode());
        response.setJobRole(entity.getJobRole());
        response.setDifficulty(entity.getDifficulty());
        response.setQuestionType(entity.getQuestionType());
        response.setContent(entity.getContent());
        response.setReferenceAnswer(entity.getReferenceAnswer());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static InterviewTemplateResponse toTemplateResponse(InterviewTemplateEntity entity) {
        InterviewTemplateResponse response = new InterviewTemplateResponse();
        response.setId(entity.getId());
        response.setTemplateCode(entity.getTemplateCode());
        response.setTemplateName(entity.getTemplateName());
        response.setJobRole(entity.getJobRole());
        response.setSeniorityLevel(entity.getSeniorityLevel());
        response.setPromptProfile(entity.getPromptProfile());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static PromptConfigResponse toPromptResponse(PromptConfigEntity entity) {
        PromptConfigResponse response = new PromptConfigResponse();
        response.setId(entity.getId());
        response.setPromptCode(entity.getPromptCode());
        response.setPromptName(entity.getPromptName());
        response.setPromptType(entity.getPromptType());
        response.setContent(entity.getContent());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static LlmProviderConfigResponse toProviderResponse(LlmProviderConfigEntity entity) {
        LlmProviderConfigResponse response = new LlmProviderConfigResponse();
        response.setId(entity.getId());
        response.setProviderCode(entity.getProviderCode());
        response.setProviderName(entity.getProviderName());
        response.setDefaultModel(entity.getDefaultModel());
        response.setEnabled(entity.getEnabled());
        response.setPriority(entity.getPriority());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
