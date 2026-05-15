package com.everything.system.service;

import com.everything.system.model.excel.DeptExcelModel;
import com.everything.system.model.excel.RoleExcelModel;
import com.everything.system.model.excel.UserExcelModel;
import com.everything.system.service.impl.ExportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * ExportService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExportService 导出服务测试")
class ExportServiceTest {

    private ExportServiceImpl exportService;

    @BeforeEach
    void setUp() {
        exportService = new ExportServiceImpl();
    }

    @Test
    @DisplayName("exportToExcel - 导出用户列表为Excel字节数组")
    void exportToExcel_exportsUserData() {
        // Given
        List<UserExcelModel> data = List.of(
                new UserExcelModel("admin", "管理员", "admin@example.com", "13800000001", "男", "技术部", "正常"),
                new UserExcelModel("zhangsan", "张三", "zhang@example.com", "13800000002", "男", "运营部", "正常")
        );

        // When
        byte[] result = exportService.exportToExcel(data, UserExcelModel.class, "用户列表");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        // Excel文件头:XLSX格式以PK开头(0x504B)
        assertThat(result[0]).isEqualTo((byte) 0x50);
        assertThat(result[1]).isEqualTo((byte) 0x4B);
    }

    @Test
    @DisplayName("exportToExcel - 导出角色列表为Excel字节数组")
    void exportToExcel_exportsRoleData() {
        // Given
        List<RoleExcelModel> data = List.of(
                new RoleExcelModel("管理员", "ROLE_ADMIN", "系统管理员", 1, 1),
                new RoleExcelModel("普通用户", "ROLE_USER", "普通用户角色", 2, 1)
        );

        // When
        byte[] result = exportService.exportToExcel(data, RoleExcelModel.class, "角色列表");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(result[0]).isEqualTo((byte) 0x50);
        assertThat(result[1]).isEqualTo((byte) 0x4B);
    }

    @Test
    @DisplayName("exportToExcel - 导出部门列表为Excel字节数组")
    void exportToExcel_exportsDeptData() {
        // Given
        List<DeptExcelModel> data = List.of(
                new DeptExcelModel("技术部", "DEPT_TECH", 0L, "张三", "13800000001", "tech@example.com", 1, 1)
        );

        // When
        byte[] result = exportService.exportToExcel(data, DeptExcelModel.class, "部门列表");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(result[0]).isEqualTo((byte) 0x50);
        assertThat(result[1]).isEqualTo((byte) 0x4B);
    }

    @Test
    @DisplayName("exportToExcel - 空数据列表仍生成有效Excel")
    void exportToExcel_handlesEmptyDataList() {
        // Given
        List<UserExcelModel> data = List.of();

        // When
        byte[] result = exportService.exportToExcel(data, UserExcelModel.class, "用户列表");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        // 空数据也应生成有效的Excel文件(包含表头)
        assertThat(result[0]).isEqualTo((byte) 0x50);
        assertThat(result[1]).isEqualTo((byte) 0x4B);
    }

    @Test
    @DisplayName("exportToExcel - 大量数据导出不丢失")
    void exportToExcel_handlesLargeDataSet() {
        // Given - 生成100条记录
        List<UserExcelModel> data = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            data.add(new UserExcelModel("user" + i, "用户" + i, "user" + i + "@example.com", "1380000000" + i, "男", "技术部", "正常"));
        }

        // When
        byte[] result = exportService.exportToExcel(data, UserExcelModel.class, "用户列表");

        // Then
        assertThat(result).isNotNull();
        // 100条数据的Excel应显著大于空文件
        assertThat(result.length).isGreaterThan(5000);
    }

    @Test
    @DisplayName("exportToExcel - 导出结果不为空字节数组")
    void exportToExcel_returnsNonEmptyByteArray() {
        // Given
        List<RoleExcelModel> data = List.of(
                new RoleExcelModel("管理员", "ROLE_ADMIN", "系统管理员", 1, 1)
        );

        // When
        byte[] result = exportService.exportToExcel(data, RoleExcelModel.class, "角色列表");

        // Then
        assertThat(result).isNotEmpty();
    }
}
