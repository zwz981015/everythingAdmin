package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Menu;
import com.everything.system.entity.RoleMenu;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.RoleMenuMapper;
import com.everything.system.service.impl.MenuServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MenuService 菜单服务测试")
class MenuServiceTest {

    @Mock
    private MenuMapper menuMapper;

    @Mock
    private RoleMenuMapper roleMenuMapper;

    private MenuServiceImpl menuService;

    @BeforeEach
    void setUp() {
        menuService = new MenuServiceImpl(menuMapper, roleMenuMapper);
    }

    // ============ treeList ============

    @Nested
    @DisplayName("treeList - 获取菜单树")
    class TreeList {

        @Test
        @DisplayName("返回多层级菜单树结构")
        void treeList_returnsMultiLevelTree() {
            // Given
            Menu root = createMenu(1L, 0L, "系统管理", "C", 1);
            Menu child1 = createMenu(10L, 1L, "用户管理", "C", 1);
            Menu child2 = createMenu(11L, 1L, "角色管理", "C", 2);
            Menu grandchild = createMenu(100L, 10L, "用户新增", "F", 1);

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(root, child1, child2, grandchild));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            assertThat(tree).hasSize(1);
            Map<String, Object> rootNode = tree.get(0);
            assertThat(rootNode.get("name")).isEqualTo("系统管理");
            assertThat(rootNode.get("children")).isNotNull();

            List<Map<String, Object>> rootChildren = (List<Map<String, Object>>) rootNode.get("children");
            assertThat(rootChildren).hasSize(2);
            assertThat(rootChildren.get(0).get("name")).isEqualTo("用户管理");
            assertThat(rootChildren.get(1).get("name")).isEqualTo("角色管理");

            List<Map<String, Object>> userChildren = (List<Map<String, Object>>) rootChildren.get(0).get("children");
            assertThat(userChildren).hasSize(1);
            assertThat(userChildren.get(0).get("name")).isEqualTo("用户新增");
        }

        @Test
        @DisplayName("无菜单时返回空列表")
        void treeList_emptyMenus_returnsEmptyList() {
            // Given
            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            assertThat(tree).isEmpty();
        }

        @Test
        @DisplayName("按sort和id排序")
        void treeList_sortedBySortAndId() {
            // Given
            Menu menu1 = createMenu(1L, 0L, "B菜单", "C", 2);
            Menu menu2 = createMenu(2L, 0L, "A菜单", "C", 1);
            Menu menu3 = createMenu(3L, 0L, "C菜单", "C", 2);

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(menu1, menu2, menu3));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            assertThat(tree).hasSize(3);
            assertThat(tree.get(0).get("name")).isEqualTo("A菜单");
            assertThat(tree.get(1).get("name")).isEqualTo("B菜单");
            assertThat(tree.get(2).get("name")).isEqualTo("C菜单");
        }

        @Test
        @DisplayName("返回节点包含所有必要字段")
        void treeList_nodeContainsAllFields() {
            // Given
            Menu menu = createMenu(1L, 0L, "系统管理", "C", 1);
            menu.setPath("/system");
            menu.setIcon("setting");
            menu.setComponent("Layout");
            menu.setVisible(1);
            menu.setStatus(0);
            menu.setCode("system");

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(menu));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            Map<String, Object> node = tree.get(0);
            assertThat(node.get("id")).isEqualTo(1L);
            assertThat(node.get("parentId")).isEqualTo(0L);
            assertThat(node.get("name")).isEqualTo("系统管理");
            assertThat(node.get("code")).isEqualTo("system");
            assertThat(node.get("type")).isEqualTo("C");
            assertThat(node.get("path")).isEqualTo("/system");
            assertThat(node.get("icon")).isEqualTo("setting");
            assertThat(node.get("component")).isEqualTo("Layout");
            assertThat(node.get("sort")).isEqualTo(1);
            assertThat(node.get("visible")).isEqualTo(1);
            assertThat(node.get("status")).isEqualTo(0);
        }
    }

    // ============ getById ============

    @Nested
    @DisplayName("getById - 根据ID查询菜单")
    class GetById {

        @Test
        @DisplayName("菜单存在时返回菜单")
        void getById_menuExists_returnsMenu() {
            // Given
            Menu menu = createMenu(1L, 0L, "系统管理", "C", 1);
            when(menuMapper.selectById(1L)).thenReturn(menu);

            // When
            Menu result = menuService.getById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("系统管理");
        }

        @Test
        @DisplayName("菜单不存在时抛出ServiceException")
        void getById_menuNotExists_throwsServiceException() {
            // Given
            when(menuMapper.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> menuService.getById(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("菜单不存在");
        }
    }

    // ============ create ============

    @Nested
    @DisplayName("create - 创建菜单")
    class Create {

        @Test
        @DisplayName("正常创建菜单")
        void create_success() {
            // Given
            Menu menu = createMenu(null, 0L, "新菜单", "C", 1);
            menu.setCode("new:menu");
            when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(menuMapper.insert(menu)).thenReturn(1);

            // When
            menuService.create(menu);

            // Then
            verify(menuMapper).insert(menu);
        }

        @Test
        @DisplayName("权限标识已存在时抛出ServiceException")
        void create_duplicateCode_throwsServiceException() {
            // Given
            Menu menu = createMenu(null, 0L, "新菜单", "C", 1);
            menu.setCode("system:user");
            Menu existing = createMenu(1L, 0L, "已有菜单", "C", 1);
            existing.setCode("system:user");
            when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

            // When & Then
            assertThatThrownBy(() -> menuService.create(menu))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("权限标识已存在");
            verify(menuMapper, never()).insert(any());
        }

        @Test
        @DisplayName("权限标识为空时不检查唯一性，直接创建")
        void create_nullCode_skipsUniquenessCheck() {
            // Given
            Menu menu = createMenu(null, 0L, "新菜单", "C", 1);
            menu.setCode(null);
            when(menuMapper.insert(menu)).thenReturn(1);

            // When
            menuService.create(menu);

            // Then
            verify(menuMapper, never()).selectOne(any(LambdaQueryWrapper.class));
            verify(menuMapper).insert(menu);
        }

        @Test
        @DisplayName("权限标识为空字符串时不检查唯一性")
        void create_blankCode_skipsUniquenessCheck() {
            // Given
            Menu menu = createMenu(null, 0L, "新菜单", "C", 1);
            menu.setCode("   ");
            when(menuMapper.insert(menu)).thenReturn(1);

            // When
            menuService.create(menu);

            // Then
            verify(menuMapper, never()).selectOne(any(LambdaQueryWrapper.class));
            verify(menuMapper).insert(menu);
        }
    }

    // ============ update ============

    @Nested
    @DisplayName("update - 更新菜单")
    class Update {

        @Test
        @DisplayName("正常更新菜单")
        void update_success() {
            // Given
            Menu menu = createMenu(1L, 0L, "更新后", "C", 1);
            menu.setCode("updated");
            Menu existing = createMenu(1L, 0L, "原始", "C", 1);
            when(menuMapper.selectById(1L)).thenReturn(existing);
            when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(menuMapper.updateById(menu)).thenReturn(1);

            // When
            menuService.update(menu);

            // Then
            verify(menuMapper).updateById(menu);
        }

        @Test
        @DisplayName("菜单不存在时抛出ServiceException")
        void update_menuNotExists_throwsServiceException() {
            // Given
            Menu menu = createMenu(999L, 0L, "不存在", "C", 1);
            when(menuMapper.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> menuService.update(menu))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("菜单不存在");
            verify(menuMapper, never()).updateById(any());
        }

        @Test
        @DisplayName("权限标识与其他菜单冲突时抛出ServiceException")
        void update_duplicateCode_throwsServiceException() {
            // Given
            Menu menu = createMenu(1L, 0L, "菜单A", "C", 1);
            menu.setCode("duplicate");
            Menu existing = createMenu(1L, 0L, "菜单A原始", "C", 1);
            Menu duplicate = createMenu(2L, 0L, "菜单B", "C", 1);
            duplicate.setCode("duplicate");

            when(menuMapper.selectById(1L)).thenReturn(existing);
            when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(duplicate);

            // When & Then
            assertThatThrownBy(() -> menuService.update(menu))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("权限标识已存在");
            verify(menuMapper, never()).updateById(any());
        }

        @Test
        @DisplayName("更新自身时权限标识不冲突")
        void update_sameCodeNoConflict_success() {
            // Given
            Menu menu = createMenu(1L, 0L, "菜单", "C", 1);
            menu.setCode("unchanged");
            Menu existing = createMenu(1L, 0L, "菜单原始", "C", 1);
            when(menuMapper.selectById(1L)).thenReturn(existing);
            when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(menuMapper.updateById(menu)).thenReturn(1);

            // When
            menuService.update(menu);

            // Then
            verify(menuMapper).updateById(menu);
        }
    }

    // ============ delete ============

    @Nested
    @DisplayName("delete - 删除菜单")
    class Delete {

        @Test
        @DisplayName("无子菜单时正常删除")
        void delete_noChildren_success() {
            // Given
            Menu menu = createMenu(1L, 0L, "待删除", "C", 1);
            when(menuMapper.selectById(1L)).thenReturn(menu);
            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);
            when(menuMapper.deleteById(1L)).thenReturn(1);

            // When
            menuService.delete(1L);

            // Then
            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
            verify(menuMapper).deleteById(1L);
        }

        @Test
        @DisplayName("菜单不存在时抛出ServiceException")
        void delete_menuNotExists_throwsServiceException() {
            // Given
            when(menuMapper.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> menuService.delete(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("菜单不存在");
        }

        @Test
        @DisplayName("有子菜单时抛出ServiceException")
        void delete_hasChildren_throwsServiceException() {
            // Given
            Menu menu = createMenu(1L, 0L, "父菜单", "C", 1);
            Menu child = createMenu(10L, 1L, "子菜单", "C", 1);
            when(menuMapper.selectById(1L)).thenReturn(menu);
            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(child));

            // When & Then
            assertThatThrownBy(() -> menuService.delete(1L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("请先删除子菜单");
            verify(menuMapper, never()).deleteById(any());
        }

        @Test
        @DisplayName("删除前先清除角色菜单关联")
        void delete_removesRoleMenuAssociations() {
            // Given
            Menu menu = createMenu(1L, 0L, "待删除", "C", 1);
            when(menuMapper.selectById(1L)).thenReturn(menu);
            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());
            when(roleMenuMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(3);
            when(menuMapper.deleteById(1L)).thenReturn(1);

            // When
            menuService.delete(1L);

            // Then
            verify(roleMenuMapper).delete(any(LambdaQueryWrapper.class));
            verify(menuMapper).deleteById(1L);
        }
    }

    // ============ getMenuIdsByRoleId ============

    @Nested
    @DisplayName("getMenuIdsByRoleId - 根据角色ID获取菜单ID列表")
    class GetMenuIdsByRoleId {

        @Test
        @DisplayName("返回角色关联的菜单ID列表")
        void getMenuIdsByRoleId_returnsMenuIds() {
            // Given
            when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(
                            createRoleMenu(1L, 10L),
                            createRoleMenu(1L, 11L),
                            createRoleMenu(1L, 12L)
                    ));

            // When
            List<Long> menuIds = menuService.getMenuIdsByRoleId(1L);

            // Then
            assertThat(menuIds).containsExactly(10L, 11L, 12L);
        }

        @Test
        @DisplayName("无关联时返回空列表")
        void getMenuIdsByRoleId_noAssociations_returnsEmptyList() {
            // Given
            when(roleMenuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());

            // When
            List<Long> menuIds = menuService.getMenuIdsByRoleId(1L);

            // Then
            assertThat(menuIds).isEmpty();
        }
    }

    // ============ getUserMenus ============

    @Nested
    @DisplayName("getUserMenus - 获取用户菜单树")
    class GetUserMenus {

        @Test
        @DisplayName("roleIds为null时返回空列表")
        void getUserMenus_nullRoleIds_returnsEmptyList() {
            // When
            List<Map<String, Object>> result = menuService.getUserMenus(null);

            // Then
            assertThat(result).isEmpty();
            verify(menuMapper, never()).selectMenusByRoleIds(any());
        }

        @Test
        @DisplayName("roleIds为空集合时返回空列表")
        void getUserMenus_emptyRoleIds_returnsEmptyList() {
            // When
            List<Map<String, Object>> result = menuService.getUserMenus(Collections.emptySet());

            // Then
            assertThat(result).isEmpty();
            verify(menuMapper, never()).selectMenusByRoleIds(any());
        }

        @Test
        @DisplayName("无菜单时返回空列表")
        void getUserMenus_noMenus_returnsEmptyList() {
            // Given
            Set<Long> roleIds = Set.of(1L);
            when(menuMapper.selectMenusByRoleIds(roleIds)).thenReturn(Collections.emptyList());

            // When
            List<Map<String, Object>> result = menuService.getUserMenus(roleIds);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("只返回有component的页面菜单及其祖先目录")
        void getUserMenus_filtersPagesAndIncludesAncestors() {
            // Given
            Set<Long> roleIds = Set.of(1L);
            Menu directory = createMenu(1L, 0L, "系统管理", "M", 1);
            directory.setComponent(null);
            Menu page = createMenu(10L, 1L, "用户管理", "C", 1);
            page.setComponent("system/user/index");
            Menu button = createMenu(100L, 10L, "用户新增", "F", 1);
            button.setComponent(null);

            when(menuMapper.selectMenusByRoleIds(roleIds))
                    .thenReturn(List.of(directory, page, button));
            when(menuMapper.selectById(1L)).thenReturn(directory);
            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(directory));

            // When
            List<Map<String, Object>> result = menuService.getUserMenus(roleIds);

            // Then
            assertThat(result).isNotEmpty();
            verify(menuMapper).selectMenusByRoleIds(roleIds);
        }

        @Test
        @DisplayName("所有菜单都没有component时返回空列表")
        void getUserMenus_noPageMenus_returnsEmptyList() {
            // Given
            Set<Long> roleIds = Set.of(1L);
            Menu dir1 = createMenu(1L, 0L, "目录", "M", 1);
            dir1.setComponent(null);
            Menu dir2 = createMenu(2L, 1L, "子目录", "M", 1);
            dir2.setComponent(null);

            when(menuMapper.selectMenusByRoleIds(roleIds))
                    .thenReturn(List.of(dir1, dir2));

            // When
            List<Map<String, Object>> result = menuService.getUserMenus(roleIds);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("收集祖先目录ID递归向上查找")
        void getUserMenus_collectsAllAncestors() {
            // Given
            Set<Long> roleIds = Set.of(1L);
            Menu root = createMenu(1L, 0L, "根目录", "M", 1);
            root.setComponent(null);
            Menu mid = createMenu(2L, 1L, "中目录", "M", 1);
            mid.setComponent(null);
            Menu leaf = createMenu(3L, 2L, "页面", "C", 1);
            leaf.setComponent("page/index");

            when(menuMapper.selectMenusByRoleIds(roleIds))
                    .thenReturn(List.of(root, mid, leaf));
            when(menuMapper.selectById(2L)).thenReturn(mid);
            when(menuMapper.selectById(1L)).thenReturn(root);
            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(root, mid));

            // When
            List<Map<String, Object>> result = menuService.getUserMenus(roleIds);

            // Then
            assertThat(result).isNotEmpty();
            verify(menuMapper).selectById(2L);
            verify(menuMapper).selectById(1L);
        }
    }

    // ============ publishFormAsMenu ============

    @Nested
    @DisplayName("publishFormAsMenu - 发布表单为菜单")
    class PublishFormAsMenu {

        @Test
        @DisplayName("正常发布表单为菜单（默认render模式）")
        void publishFormAsMenu_success() {
            // Given
            when(menuMapper.selectByCodeIgnoreDeleted("form:test_form")).thenReturn(null);
            when(menuMapper.insert(any(Menu.class))).thenReturn(1);
            when(roleMenuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(roleMenuMapper.insert(any(RoleMenu.class))).thenReturn(1);

            // When
            menuService.publishFormAsMenu(1L, "test_form", "测试表单", "form", 1, "render");

            // Then
            ArgumentCaptor<Menu> menuCaptor = ArgumentCaptor.forClass(Menu.class);
            verify(menuMapper).insert(menuCaptor.capture());
            Menu captured = menuCaptor.getValue();
            assertThat(captured.getPath()).isEqualTo("system/form/render/test_form");
            assertThat(captured.getComponent()).isEqualTo("system/form/render");
            assertThat(captured.getFormKey()).isEqualTo("test_form");
            assertThat(captured.getMenuMode()).isEqualTo("render");
            verify(roleMenuMapper).insert(any(RoleMenu.class));
        }

        @Test
        @DisplayName("mode=data时path为system/form-data/{formKey}")
        void publishFormAsMenu_modeData_pathCorrect() {
            // Given
            when(menuMapper.selectByCodeIgnoreDeleted("form:test_form")).thenReturn(null);
            when(menuMapper.insert(any(Menu.class))).thenReturn(1);
            when(roleMenuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(roleMenuMapper.insert(any(RoleMenu.class))).thenReturn(1);

            // When
            menuService.publishFormAsMenu(1L, "test_form", "测试表单", "form", 1, "data");

            // Then
            ArgumentCaptor<Menu> menuCaptor = ArgumentCaptor.forClass(Menu.class);
            verify(menuMapper).insert(menuCaptor.capture());
            Menu captured = menuCaptor.getValue();
            assertThat(captured.getPath()).isEqualTo("system/form-data/test_form");
            assertThat(captured.getComponent()).isEqualTo("system/form/FormDataByFormKey");
            assertThat(captured.getMenuMode()).isEqualTo("data");
        }

        @Test
        @DisplayName("mode=render时path为system/form/render/{formKey}")
        void publishFormAsMenu_modeRender_pathCorrect() {
            // Given
            when(menuMapper.selectByCodeIgnoreDeleted("form:test_form")).thenReturn(null);
            when(menuMapper.insert(any(Menu.class))).thenReturn(1);
            when(roleMenuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
            when(roleMenuMapper.insert(any(RoleMenu.class))).thenReturn(1);

            // When
            menuService.publishFormAsMenu(1L, "test_form", "测试表单", "form", 1, "render");

            // Then
            ArgumentCaptor<Menu> menuCaptor = ArgumentCaptor.forClass(Menu.class);
            verify(menuMapper).insert(menuCaptor.capture());
            Menu captured = menuCaptor.getValue();
            assertThat(captured.getPath()).isEqualTo("system/form/render/test_form");
            assertThat(captured.getComponent()).isEqualTo("system/form/render");
            assertThat(captured.getMenuMode()).isEqualTo("render");
        }

        @Test
        @DisplayName("重复发布同一formKey时抛出ServiceException")
        void publishFormAsMenu_duplicateFormKey_throwsServiceException() {
            // Given
            Menu existing = createMenu(100L, 1L, "已有表单菜单", "C", 1);
            existing.setFormKey("test_form");
            existing.setDeleted(0);
            when(menuMapper.selectByCodeIgnoreDeleted("form:test_form")).thenReturn(existing);

            // When & Then
            assertThatThrownBy(() -> menuService.publishFormAsMenu(1L, "test_form", "测试表单", "form", 1, "render"))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("该表单已发布为菜单");
            verify(menuMapper, never()).insert(any());
        }
    }

    // ============ buildTree 包含 formKey ============

    @Nested
    @DisplayName("buildTree - 菜单树包含formKey")
    class BuildTreeFormKey {

        @Test
        @DisplayName("菜单树节点包含formKey字段")
        void treeList_nodeContainsFormKey() {
            // Given
            Menu menu = createMenu(1L, 0L, "表单菜单", "C", 1);
            menu.setFormKey("test_form");
            menu.setComponent("system/form/render");

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(menu));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            Map<String, Object> node = tree.get(0);
            assertThat(node.get("formKey")).isEqualTo("test_form");
        }

        @Test
        @DisplayName("formKey为null时节点中formKey也为null")
        void treeList_nullFormKey_nodeContainsNull() {
            // Given
            Menu menu = createMenu(1L, 0L, "普通菜单", "C", 1);
            menu.setFormKey(null);

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(menu));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            Map<String, Object> node = tree.get(0);
            assertThat(node.get("formKey")).isNull();
        }
    }

    // ============ buildTree 包含 menuMode ============

    @Nested
    @DisplayName("buildTree - 菜单树包含menuMode")
    class BuildTreeMenuMode {

        @Test
        @DisplayName("菜单树节点包含menuMode字段")
        void treeList_nodeContainsMenuMode() {
            // Given
            Menu menu = createMenu(1L, 0L, "表单数据菜单", "C", 1);
            menu.setFormKey("test_form");
            menu.setMenuMode("data");
            menu.setComponent("system/form/FormDataByFormKey");

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(menu));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            Map<String, Object> node = tree.get(0);
            assertThat(node.get("menuMode")).isEqualTo("data");
        }

        @Test
        @DisplayName("menuMode为null时节点中menuMode也为null")
        void treeList_nullMenuMode_nodeContainsNull() {
            // Given
            Menu menu = createMenu(1L, 0L, "普通菜单", "C", 1);
            menu.setMenuMode(null);

            when(menuMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(List.of(menu));

            // When
            List<Map<String, Object>> tree = menuService.treeList();

            // Then
            Map<String, Object> node = tree.get(0);
            assertThat(node.get("menuMode")).isNull();
        }
    }

    // ============ Helper Methods ============

    private Menu createMenu(Long id, Long parentId, String name, String type, Integer sort) {
        Menu menu = new Menu();
        menu.setId(id);
        menu.setParentId(parentId);
        menu.setName(name);
        menu.setType(type);
        menu.setSort(sort);
        menu.setDeleted(0);
        return menu;
    }

    private RoleMenu createRoleMenu(Long roleId, Long menuId) {
        RoleMenu roleMenu = new RoleMenu();
        roleMenu.setRoleId(roleId);
        roleMenu.setMenuId(menuId);
        return roleMenu;
    }
}
