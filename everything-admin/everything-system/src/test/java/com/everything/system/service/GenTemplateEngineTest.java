package com.everything.system.service;

import com.everything.system.entity.GenTable;
import com.everything.system.entity.GenTableColumn;
import com.everything.system.service.impl.GenTemplateEngine;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GenTemplateEngine Tests")
class GenTemplateEngineTest {

    private Configuration freemarkerConfig;
    private GenTemplateEngine templateEngine;
    private GenTable sampleTable;

    @BeforeEach
    void setUp() throws Exception {
        freemarkerConfig = new Configuration(Configuration.VERSION_2_3_32);
        freemarkerConfig.setClassLoaderForTemplateLoading(
                getClass().getClassLoader(), "templates/gen");
        freemarkerConfig.setDefaultEncoding("UTF-8");

        templateEngine = new GenTemplateEngine(freemarkerConfig);

        sampleTable = new GenTable();
        sampleTable.setTableId(1L);
        sampleTable.setTableName("sys_user");
        sampleTable.setTableComment("用户表");
        sampleTable.setClassName("SysUser");
        sampleTable.setPackageName("com.everything.system");
        sampleTable.setModuleName("system");
        sampleTable.setBusinessName("user");
        sampleTable.setFunctionName("用户管理");
        sampleTable.setFunctionAuthor("admin");
        sampleTable.setTplCategory("crud");

        GenTableColumn idColumn = new GenTableColumn();
        idColumn.setColumnName("user_id");
        idColumn.setColumnComment("用户ID");
        idColumn.setColumnType("bigint");
        idColumn.setJavaType("Long");
        idColumn.setJavaField("userId");
        idColumn.setIsPk("1");
        idColumn.setIsIncrement("1");
        idColumn.setIsList("1");
        idColumn.setIsQuery("1");
        idColumn.setQueryType("EQ");
        idColumn.setHtmlType("input");

        GenTableColumn nameColumn = new GenTableColumn();
        nameColumn.setColumnName("user_name");
        nameColumn.setColumnComment("用户名");
        nameColumn.setColumnType("varchar(100)");
        nameColumn.setJavaType("String");
        nameColumn.setJavaField("userName");
        nameColumn.setIsPk("0");
        nameColumn.setIsRequired("1");
        nameColumn.setIsInsert("1");
        nameColumn.setIsEdit("1");
        nameColumn.setIsList("1");
        nameColumn.setIsQuery("1");
        nameColumn.setQueryType("LIKE");
        nameColumn.setHtmlType("input");

        sampleTable.setColumns(List.of(idColumn, nameColumn));
    }

    @Nested
    @DisplayName("Entity Template Tests")
    class EntityTemplateTests {

        @Test
        @DisplayName("should generate entity with package, class name, and columns")
        void generateEntity_containsPackageClassNameAndColumns() throws Exception {
            String result = templateEngine.process("entity.ftl", sampleTable);

            assertThat(result).contains("package com.everything.system.entity");
            assertThat(result).contains("public class SysUser");
            assertThat(result).contains("@TableName(\"sys_user\")");
            assertThat(result).contains("private Long userId");
            assertThat(result).contains("private String userName");
            assertThat(result).contains("@TableId(type = IdType.AUTO)");
        }

        @Test
        @DisplayName("should include table comment as Javadoc")
        void generateEntity_containsTableComment() throws Exception {
            String result = templateEngine.process("entity.ftl", sampleTable);

            assertThat(result).contains("用户表");
        }
    }

    @Nested
    @DisplayName("Mapper Template Tests")
    class MapperTemplateTests {

        @Test
        @DisplayName("should generate mapper interface extending BaseMapper")
        void generateMapper_extendsBaseMapper() throws Exception {
            String result = templateEngine.process("mapper.ftl", sampleTable);

            assertThat(result).contains("package com.everything.system.mapper");
            assertThat(result).contains("public interface SysUserMapper extends BaseMapper<SysUser>");
            assertThat(result).contains("@Mapper");
        }
    }

    @Nested
    @DisplayName("Service Template Tests")
    class ServiceTemplateTests {

        @Test
        @DisplayName("should generate service interface with CRUD methods")
        void generateService_containsCrudMethods() throws Exception {
            String result = templateEngine.process("service.ftl", sampleTable);

            assertThat(result).contains("package com.everything.system.service");
            assertThat(result).contains("public interface SysUserService");
            assertThat(result).contains("pageList");
            assertThat(result).contains("getById");
            assertThat(result).contains("create");
            assertThat(result).contains("update");
            assertThat(result).contains("delete");
        }
    }

    @Nested
    @DisplayName("ServiceImpl Template Tests")
    class ServiceImplTemplateTests {

        @Test
        @DisplayName("should generate service impl with query conditions from column config")
        void generateServiceImpl_containsQueryConditions() throws Exception {
            String result = templateEngine.process("serviceImpl.ftl", sampleTable);

            assertThat(result).contains("package com.everything.system.service.impl");
            assertThat(result).contains("public class SysUserServiceImpl implements SysUserService");
            assertThat(result).contains("SysUserMapper sysUserMapper");
            // Should have query conditions based on isQuery columns
            assertThat(result).contains("userName");
        }
    }

    @Nested
    @DisplayName("Controller Template Tests")
    class ControllerTemplateTests {

        @Test
        @DisplayName("should generate controller with REST endpoints")
        void generateController_containsRestEndpoints() throws Exception {
            String result = templateEngine.process("controller.ftl", sampleTable);

            assertThat(result).contains("package com.everything.system.controller");
            assertThat(result).contains("public class SysUserController");
            assertThat(result).contains("@RequestMapping(\"/system/user\")");
            assertThat(result).contains("@GetMapping(\"/page\")");
            assertThat(result).contains("@PostMapping");
            assertThat(result).contains("@PutMapping");
            assertThat(result).contains("@DeleteMapping(\"/{id}\")");
            assertThat(result).contains("@OperLog");
        }
    }

    @Nested
    @DisplayName("Vue Template Tests")
    class VueTemplateTests {

        @Test
        @DisplayName("should generate Vue page with search, table, and pagination")
        void generateVue_containsSearchTablePagination() throws Exception {
            String result = templateEngine.process("vue.ftl", sampleTable);

            assertThat(result).contains("<template>");
            assertThat(result).contains("<script setup");
            assertThat(result).contains("el-table");
            assertThat(result).contains("el-pagination");
            assertThat(result).contains("el-form");
            // Should have search fields for isQuery columns
            assertThat(result).contains("queryForm");
        }
    }

    @Nested
    @DisplayName("API Template Tests")
    class ApiTemplateTests {

        @Test
        @DisplayName("should generate TypeScript API module")
        void generateApi_containsCrudMethods() throws Exception {
            String result = templateEngine.process("api.ftl", sampleTable);

            assertThat(result).contains("import request from");
            assertThat(result).contains("sysUserApi");
            assertThat(result).contains("/system/user/page");
            assertThat(result).contains("/system/user/${id}");
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("should throw exception for non-existent template")
        void process_nonExistentTemplate_throwsException() {
            assertThatThrownBy(() -> templateEngine.process("nonexistent.ftl", sampleTable))
                    .isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("should handle null columns gracefully")
        void process_nullColumns_handlesGracefully() throws Exception {
            sampleTable.setColumns(null);

            String result = templateEngine.process("entity.ftl", sampleTable);

            assertThat(result).contains("public class SysUser");
        }
    }
}
