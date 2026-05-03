package org.example.ai_interview.rbac.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.rbac.domain.MenuEntity;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.domain.RoleMenuRelEntity;
import org.example.ai_interview.rbac.domain.UserRoleRelEntity;
import org.example.ai_interview.rbac.infrastructure.mapper.MenuMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMenuRelMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.UserRoleRelMapper;
import org.example.ai_interview.rbac.interfaces.dto.MenuRouteMetaResponse;
import org.example.ai_interview.rbac.interfaces.dto.MenuRouteResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * 菜单应用服务。
 *
 * CTO 视角：
 * 菜单管理和动态路由组装属于平台层能力，必须与单纯的 permission CRUD 分离。
 */
@Service
public class MenuApplicationService {

    private final MenuMapper menuMapper;
    private final RoleMenuRelMapper roleMenuRelMapper;
    private final RoleMapper roleMapper;
    private final UserRoleRelMapper userRoleRelMapper;
    private final UserMapper userMapper;

    public MenuApplicationService(
            MenuMapper menuMapper,
            RoleMenuRelMapper roleMenuRelMapper,
            RoleMapper roleMapper,
            UserRoleRelMapper userRoleRelMapper,
            UserMapper userMapper
    ) {
        this.menuMapper = menuMapper;
        this.roleMenuRelMapper = roleMenuRelMapper;
        this.roleMapper = roleMapper;
        this.userRoleRelMapper = userRoleRelMapper;
        this.userMapper = userMapper;
    }

    public PageResponse<MenuEntity> listMenus(AdminPageQuery query) {
        LambdaQueryWrapper<MenuEntity> wrapper = new LambdaQueryWrapper<MenuEntity>()
                .orderByAsc(MenuEntity::getParentId)
                .orderByAsc(MenuEntity::getSortOrder)
                .orderByAsc(MenuEntity::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(MenuEntity::getMenuCode, query.getKeyword())
                    .or().like(MenuEntity::getMenuName, query.getKeyword())
                    .or().like(MenuEntity::getRoutePath, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(MenuEntity::getStatus, query.getStatus());
        }
        Page<MenuEntity> page = menuMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<MenuEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public List<MenuEntity> listMenuTree() {
        return menuMapper.selectList(new LambdaQueryWrapper<MenuEntity>()
                .eq(MenuEntity::getStatus, "ACTIVE")
                .orderByAsc(MenuEntity::getParentId)
                .orderByAsc(MenuEntity::getSortOrder)
                .orderByAsc(MenuEntity::getId));
    }

    public MenuEntity createMenu(org.example.ai_interview.rbac.interfaces.dto.MenuUpsertRequest request) {
        if (menuMapper.selectOne(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getMenuCode, request.getMenuCode())) != null) {
            throw new BusinessException("MENU_ALREADY_EXISTS", "菜单编码已存在", HttpStatus.CONFLICT);
        }
        validateParent(request.getParentId());
        MenuEntity entity = new MenuEntity();
        applyMenuRequest(entity, request);
        menuMapper.insert(entity);
        return entity;
    }

    public MenuEntity updateMenu(Long id, org.example.ai_interview.rbac.interfaces.dto.MenuUpsertRequest request) {
        MenuEntity entity = menuMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("MENU_NOT_FOUND", "菜单不存在", HttpStatus.NOT_FOUND);
        }
        validateParent(request.getParentId());
        applyMenuRequest(entity, request);
        menuMapper.updateById(entity);
        return entity;
    }

    public MenuEntity getMenu(Long id) {
        MenuEntity entity = menuMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("MENU_NOT_FOUND", "菜单不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updateMenuStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            MenuEntity entity = menuMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                menuMapper.updateById(entity);
            }
        }
    }

    public void deleteMenu(Long id) {
        MenuEntity entity = menuMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("MENU_NOT_FOUND", "菜单不存在", HttpStatus.NOT_FOUND);
        }
        protectBuiltinMenu(entity.getMenuCode());
        if (menuMapper.selectCount(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getParentId, id)) > 0) {
            throw new BusinessException("MENU_HAS_CHILDREN", "菜单下仍有子节点，不能删除", HttpStatus.CONFLICT);
        }
        roleMenuRelMapper.delete(new LambdaQueryWrapper<RoleMenuRelEntity>().eq(RoleMenuRelEntity::getMenuId, id));
        menuMapper.deleteById(id);
    }

    public void deleteMenus(List<Long> ids) {
        for (Long id : ids) {
            deleteMenu(id);
        }
    }

    public void assignMenus(Long roleId, List<String> menuCodes) {
        if (roleMapper.selectById(roleId) == null) {
            throw new BusinessException("ROLE_NOT_FOUND", "角色不存在", HttpStatus.NOT_FOUND);
        }
        roleMenuRelMapper.delete(new LambdaQueryWrapper<RoleMenuRelEntity>().eq(RoleMenuRelEntity::getRoleId, roleId));
        for (String menuCode : menuCodes) {
            MenuEntity menu = menuMapper.selectOne(new LambdaQueryWrapper<MenuEntity>().eq(MenuEntity::getMenuCode, menuCode));
            if (menu == null) {
                throw new BusinessException("MENU_NOT_FOUND", "菜单编码不存在: " + menuCode, HttpStatus.NOT_FOUND);
            }
            RoleMenuRelEntity rel = new RoleMenuRelEntity();
            rel.setRoleId(roleId);
            rel.setMenuId(menu.getId());
            roleMenuRelMapper.insert(rel);
        }
    }

    public List<MenuRouteResponse> currentRoutes(String username) {
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (user == null) {
            throw new BusinessException("USER_NOT_FOUND", "当前用户不存在", HttpStatus.NOT_FOUND);
        }
        List<UserRoleRelEntity> roleRels = userRoleRelMapper.selectList(new LambdaQueryWrapper<UserRoleRelEntity>().eq(UserRoleRelEntity::getUserId, user.getId()));
        Set<Long> roleIds = roleRels.stream().map(UserRoleRelEntity::getRoleId).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<RoleMenuRelEntity> roleMenuRels = roleMenuRelMapper.selectList(new LambdaQueryWrapper<RoleMenuRelEntity>().in(RoleMenuRelEntity::getRoleId, roleIds));
        Set<Long> menuIds = roleMenuRels.stream().map(RoleMenuRelEntity::getMenuId).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        if (menuIds.isEmpty()) {
            return List.of();
        }
        List<MenuEntity> menus = menuMapper.selectList(new LambdaQueryWrapper<MenuEntity>()
                .in(MenuEntity::getId, menuIds)
                .eq(MenuEntity::getStatus, "ACTIVE")
                .orderByAsc(MenuEntity::getParentId)
                .orderByAsc(MenuEntity::getSortOrder)
                .orderByAsc(MenuEntity::getId));
        return buildRouteTree(menus);
    }

    private void applyMenuRequest(MenuEntity entity, org.example.ai_interview.rbac.interfaces.dto.MenuUpsertRequest request) {
        entity.setParentId(request.getParentId());
        entity.setMenuCode(request.getMenuCode());
        entity.setMenuName(request.getMenuName());
        entity.setMenuType(request.getMenuType());
        entity.setRoutePath(request.getRoutePath());
        entity.setRouteName(request.getRouteName());
        entity.setComponentPath(request.getComponentPath());
        entity.setRedirectPath(request.getRedirectPath());
        entity.setIcon(request.getIcon());
        entity.setPermissionCode(request.getPermissionCode());
        entity.setSortOrder(request.getSortOrder());
        entity.setHidden(request.getHidden());
        entity.setKeepAlive(request.getKeepAlive());
        entity.setAlwaysShow(request.getAlwaysShow());
        entity.setStatus(request.getStatus());
    }

    private void validateParent(Long parentId) {
        if (parentId != null && parentId > 0 && menuMapper.selectById(parentId) == null) {
            throw new BusinessException("MENU_PARENT_NOT_FOUND", "父级菜单不存在", HttpStatus.BAD_REQUEST);
        }
    }

    private void protectBuiltinMenu(String menuCode) {
        if (menuCode != null && (menuCode.startsWith("root-") || menuCode.equals("menu-organization") || menuCode.equals("menu-tenant"))) {
            throw new BusinessException("MENU_PROTECTED", "内置平台菜单受保护，不能删除", HttpStatus.CONFLICT);
        }
    }

    private List<MenuRouteResponse> buildRouteTree(List<MenuEntity> menus) {
        Map<Long, MenuRouteResponse> routeMap = new LinkedHashMap<>();
        for (MenuEntity menu : menus) {
            routeMap.put(menu.getId(), toRoute(menu));
        }
        List<MenuRouteResponse> roots = new ArrayList<>();
        for (MenuEntity menu : menus) {
            MenuRouteResponse current = routeMap.get(menu.getId());
            if (menu.getParentId() == null || menu.getParentId() == 0L || !routeMap.containsKey(menu.getParentId())) {
                roots.add(current);
                continue;
            }
            routeMap.get(menu.getParentId()).getChildren().add(current);
        }
        roots.sort(Comparator.comparing(MenuRouteResponse::getPath));
        return roots;
    }

    private MenuRouteResponse toRoute(MenuEntity menu) {
        MenuRouteMetaResponse meta = new MenuRouteMetaResponse();
        meta.setTitle(menu.getMenuName());
        meta.setIcon(menu.getIcon());
        meta.setHidden(menu.getHidden() != null && menu.getHidden() == 1);
        meta.setKeepAlive(menu.getKeepAlive() != null && menu.getKeepAlive() == 1);
        meta.setAlwaysShow(menu.getAlwaysShow() != null && menu.getAlwaysShow() == 1);
        meta.setPermissionCode(menu.getPermissionCode());

        MenuRouteResponse response = new MenuRouteResponse();
        response.setPath(menu.getRoutePath());
        response.setName(menu.getRouteName());
        response.setComponent(menu.getComponentPath());
        response.setRedirect(menu.getRedirectPath());
        response.setMeta(meta);
        return response;
    }
}
