package com.everything.system.config;

import com.everything.system.controller.DeptController;
import com.everything.system.controller.MenuController;
import com.everything.system.controller.RoleController;
import com.everything.system.controller.UserController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("控制器方法级权限注解测试")
class SecurityControllerAuthTest {

    private static void assertHasPreAuthorize(Method method, String expectedAuthority) {
        PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);
        assertNotNull(annotation,
                "%s.%s 缺少 @PreAuthorize 注解"
                        .formatted(method.getDeclaringClass().getSimpleName(), method.getName()));
        assertTrue(annotation.value().contains(expectedAuthority),
                "%s.%s @PreAuthorize 应包含 '%s'，实际: %s"
                        .formatted(method.getDeclaringClass().getSimpleName(),
                                method.getName(), expectedAuthority, annotation.value()));
    }

    private static Method findMethod(Class<?> clazz, String name) {
        return Arrays.stream(clazz.getDeclaredMethods())
                .filter(m -> m.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Method not found: " + clazz.getSimpleName() + "." + name));
    }

    @Nested
    @DisplayName("UserController 方法应包含 @PreAuthorize")
    class UserControllerAnnotations {

        private final Class<?> controller = UserController.class;

        @Test
        @DisplayName("PUT update 需要 system:user:edit")
        void update_requiresEdit() {
            assertHasPreAuthorize(findMethod(controller, "update"), "system:user:edit");
        }

        @Test
        @DisplayName("DELETE delete 需要 system:user:delete")
        void delete_requiresDelete() {
            assertHasPreAuthorize(findMethod(controller, "delete"), "system:user:delete");
        }

        @Test
        @DisplayName("POST create 需要 system:user:add")
        void create_requiresAdd() {
            assertHasPreAuthorize(findMethod(controller, "create"), "system:user:add");
        }

        @Test
        @DisplayName("GET page 需要 system:user:list")
        void page_requiresList() {
            assertHasPreAuthorize(findMethod(controller, "page"), "system:user:list");
        }
    }

    @Nested
    @DisplayName("RoleController 方法应包含 @PreAuthorize")
    class RoleControllerAnnotations {

        private final Class<?> controller = RoleController.class;

        @Test
        @DisplayName("POST create 需要 system:role:add")
        void create_requiresAdd() {
            assertHasPreAuthorize(findMethod(controller, "create"), "system:role:add");
        }

        @Test
        @DisplayName("PUT update 需要 system:role:edit")
        void update_requiresEdit() {
            assertHasPreAuthorize(findMethod(controller, "update"), "system:role:edit");
        }

        @Test
        @DisplayName("DELETE delete 需要 system:role:delete")
        void delete_requiresDelete() {
            assertHasPreAuthorize(findMethod(controller, "delete"), "system:role:delete");
        }
    }

    @Nested
    @DisplayName("MenuController 方法应包含 @PreAuthorize")
    class MenuControllerAnnotations {

        private final Class<?> controller = MenuController.class;

        @Test
        @DisplayName("POST create 需要 system:menu:add")
        void create_requiresAdd() {
            assertHasPreAuthorize(findMethod(controller, "create"), "system:menu:add");
        }

        @Test
        @DisplayName("PUT update 需要 system:menu:edit")
        void update_requiresEdit() {
            assertHasPreAuthorize(findMethod(controller, "update"), "system:menu:edit");
        }

        @Test
        @DisplayName("DELETE delete 需要 system:menu:delete")
        void delete_requiresDelete() {
            assertHasPreAuthorize(findMethod(controller, "delete"), "system:menu:delete");
        }
    }

    @Nested
    @DisplayName("DeptController 方法应包含 @PreAuthorize")
    class DeptControllerAnnotations {

        private final Class<?> controller = DeptController.class;

        @Test
        @DisplayName("POST add 需要 system:dept:add")
        void add_requiresAdd() {
            assertHasPreAuthorize(findMethod(controller, "add"), "system:dept:add");
        }

        @Test
        @DisplayName("PUT update 需要 system:dept:edit")
        void update_requiresEdit() {
            assertHasPreAuthorize(findMethod(controller, "update"), "system:dept:edit");
        }

        @Test
        @DisplayName("DELETE delete 需要 system:dept:delete")
        void delete_requiresDelete() {
            assertHasPreAuthorize(findMethod(controller, "delete"), "system:dept:delete");
        }
    }
}
