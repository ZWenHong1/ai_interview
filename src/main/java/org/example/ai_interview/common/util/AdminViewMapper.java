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
import org.example.ai_interview.rbac.domain.MenuEntity;
import org.example.ai_interview.rbac.domain.PermissionEntity;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.interfaces.dto.MenuResponse;
import org.example.ai_interview.rbac.interfaces.dto.MenuRouteMetaResponse;
import org.example.ai_interview.rbac.interfaces.dto.MenuRouteResponse;
import org.example.ai_interview.rbac.interfaces.dto.PermissionResponse;
import org.example.ai_interview.rbac.interfaces.dto.RoleResponse;
import org.example.ai_interview.tenant.domain.TenantEntity;
import org.example.ai_interview.tenant.interfaces.dto.TenantResponse;
import org.example.ai_interview.user.interfaces.dto.UserAdminResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
        response.setTenantId(entity.getTenantId());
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
        response.setStrategyJson(entity.getStrategyJson());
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
        response.setBaseUrl(entity.getBaseUrl());
        response.setDefaultModel(entity.getDefaultModel());
        response.setEnabled(entity.getEnabled());
        response.setPriority(entity.getPriority());
        response.setConfigJson(entity.getConfigJson());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static MenuResponse toMenuResponse(MenuEntity entity) {
        MenuResponse response = new MenuResponse();
        response.setId(entity.getId());
        response.setParentId(entity.getParentId());
        response.setMenuCode(entity.getMenuCode());
        response.setMenuName(entity.getMenuName());
        response.setMenuType(entity.getMenuType());
        response.setRoutePath(entity.getRoutePath());
        response.setRouteName(entity.getRouteName());
        response.setComponentPath(entity.getComponentPath());
        response.setRedirectPath(entity.getRedirectPath());
        response.setIcon(entity.getIcon());
        response.setPermissionCode(entity.getPermissionCode());
        response.setSortOrder(entity.getSortOrder());
        response.setHidden(entity.getHidden());
        response.setKeepAlive(entity.getKeepAlive());
        response.setAlwaysShow(entity.getAlwaysShow());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public static List<MenuResponse> toMenuTreeResponse(List<MenuEntity> entities) {
        Map<Long, MenuResponse> treeMap = new LinkedHashMap<>();
        for (MenuEntity entity : entities) {
            treeMap.put(entity.getId(), toMenuResponse(entity));
        }
        List<MenuResponse> roots = new ArrayList<>();
        for (MenuEntity entity : entities) {
            MenuResponse current = treeMap.get(entity.getId());
            if (entity.getParentId() == null || entity.getParentId() == 0L || !treeMap.containsKey(entity.getParentId())) {
                roots.add(current);
                continue;
            }
            treeMap.get(entity.getParentId()).getChildren().add(current);
        }
        roots.sort(Comparator.comparing(MenuResponse::getSortOrder).thenComparing(MenuResponse::getId));
        return roots;
    }

    public static MenuRouteResponse toRouteResponse(MenuEntity entity) {
        MenuRouteMetaResponse meta = new MenuRouteMetaResponse();
        meta.setTitle(entity.getMenuName());
        meta.setIcon(entity.getIcon());
        meta.setHidden(entity.getHidden() != null && entity.getHidden() == 1);
        meta.setKeepAlive(entity.getKeepAlive() != null && entity.getKeepAlive() == 1);
        meta.setAlwaysShow(entity.getAlwaysShow() != null && entity.getAlwaysShow() == 1);
        meta.setPermissionCode(entity.getPermissionCode());

        MenuRouteResponse response = new MenuRouteResponse();
        response.setPath(entity.getRoutePath());
        response.setName(entity.getRouteName());
        response.setComponent(entity.getComponentPath());
        response.setRedirect(entity.getRedirectPath());
        response.setMeta(meta);
        return response;
    }

    public static TenantResponse toTenantResponse(TenantEntity entity) {
        TenantResponse response = new TenantResponse();
        response.setId(entity.getId());
        response.setTenantCode(entity.getTenantCode());
        response.setTenantName(entity.getTenantName());
        response.setPackageName(entity.getPackageName());
        response.setContactName(entity.getContactName());
        response.setContactPhone(entity.getContactPhone());
        response.setStatus(entity.getStatus());
        response.setExpiresAt(entity.getExpiresAt());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
