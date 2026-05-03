package org.example.ai_interview.rbac.application;

import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.rbac.domain.MenuEntity;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.domain.RoleMenuRelEntity;
import org.example.ai_interview.rbac.domain.UserRoleRelEntity;
import org.example.ai_interview.rbac.infrastructure.mapper.MenuMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMenuRelMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.UserRoleRelMapper;
import org.example.ai_interview.rbac.interfaces.dto.MenuRouteResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * 菜单应用服务测试。
 *
 * CTO 视角：
 * 企业后台的“数据库驱动菜单 + 动态路由”是否成立，核心取决于这里的树构造和角色过滤逻辑。
 */
class MenuApplicationServiceTest {

    /*
     * 当前用户路由查询应该按角色绑定菜单并组装树结构。
     */
    @Test
    void currentRoutes_shouldBuildRouteTreeByRoleMenus() {
        /* 准备菜单相关依赖桩。 */
        MenuMapper menuMapper = mock(MenuMapper.class);
        RoleMenuRelMapper roleMenuRelMapper = mock(RoleMenuRelMapper.class);
        RoleMapper roleMapper = mock(RoleMapper.class);
        UserRoleRelMapper userRoleRelMapper = mock(UserRoleRelMapper.class);
        UserMapper userMapper = mock(UserMapper.class);

        /* 构造当前登录用户。 */
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("admin");
        when(userMapper.selectOne(any())).thenReturn(user);

        /* 构造用户角色。 */
        UserRoleRelEntity userRoleRel = new UserRoleRelEntity();
        userRoleRel.setRoleId(10L);
        when(userRoleRelMapper.selectList(any())).thenReturn(List.of(userRoleRel));

        /* 构造角色菜单绑定。 */
        RoleMenuRelEntity roleMenuRel1 = new RoleMenuRelEntity();
        roleMenuRel1.setMenuId(100L);
        RoleMenuRelEntity roleMenuRel2 = new RoleMenuRelEntity();
        roleMenuRel2.setMenuId(101L);
        when(roleMenuRelMapper.selectList(any())).thenReturn(List.of(roleMenuRel1, roleMenuRel2));

        /* 构造菜单目录和叶子菜单。 */
        MenuEntity parentMenu = new MenuEntity();
        parentMenu.setId(100L);
        parentMenu.setParentId(0L);
        parentMenu.setMenuCode("dashboard-root");
        parentMenu.setMenuName("工作台");
        parentMenu.setMenuType("CATALOG");
        parentMenu.setRoutePath("/dashboard");
        parentMenu.setRouteName("DashboardRoot");
        parentMenu.setComponentPath("Layout");
        parentMenu.setSortOrder(1);
        parentMenu.setHidden(0);
        parentMenu.setKeepAlive(1);
        parentMenu.setAlwaysShow(1);
        parentMenu.setStatus("ACTIVE");

        MenuEntity childMenu = new MenuEntity();
        childMenu.setId(101L);
        childMenu.setParentId(100L);
        childMenu.setMenuCode("dashboard-home");
        childMenu.setMenuName("首页");
        childMenu.setMenuType("MENU");
        childMenu.setRoutePath("home");
        childMenu.setRouteName("DashboardHome");
        childMenu.setComponentPath("views/dashboard/index");
        childMenu.setSortOrder(1);
        childMenu.setHidden(0);
        childMenu.setKeepAlive(1);
        childMenu.setAlwaysShow(0);
        childMenu.setStatus("ACTIVE");

        when(menuMapper.selectList(any())).thenReturn(List.of(parentMenu, childMenu));

        /* 构造应用服务。 */
        MenuApplicationService service = new MenuApplicationService(
                menuMapper,
                roleMenuRelMapper,
                roleMapper,
                userRoleRelMapper,
                userMapper
        );

        /* 查询当前用户动态路由。 */
        List<MenuRouteResponse> routes = service.currentRoutes("admin");

        /* 断言树结构正确。 */
        assertEquals(1, routes.size());
        assertEquals("/dashboard", routes.get(0).getPath());
        assertEquals(1, routes.get(0).getChildren().size());
        assertEquals("home", routes.get(0).getChildren().get(0).getPath());
    }

    /*
     * 角色菜单绑定时如果菜单编码不存在，应该抛出明确业务错误。
     */
    @Test
    void assignMenus_shouldRejectUnknownMenuCode() {
        /* 准备菜单相关依赖桩。 */
        MenuMapper menuMapper = mock(MenuMapper.class);
        RoleMenuRelMapper roleMenuRelMapper = mock(RoleMenuRelMapper.class);
        RoleMapper roleMapper = mock(RoleMapper.class);
        UserRoleRelMapper userRoleRelMapper = mock(UserRoleRelMapper.class);
        UserMapper userMapper = mock(UserMapper.class);

        /* 角色存在，但菜单不存在。 */
        RoleEntity role = new RoleEntity();
        role.setId(1L);
        role.setRoleCode("ADMIN");
        when(roleMapper.selectById(1L)).thenReturn(role);
        when(menuMapper.selectOne(any())).thenReturn(null);

        /* 构造应用服务。 */
        MenuApplicationService service = new MenuApplicationService(
                menuMapper,
                roleMenuRelMapper,
                roleMapper,
                userRoleRelMapper,
                userMapper
        );

        /* 断言抛出业务异常。 */
        BusinessException exception = assertThrows(BusinessException.class, () -> service.assignMenus(1L, List.of("not-found-menu")));
        assertEquals("MENU_NOT_FOUND", exception.getCode());
    }
}
