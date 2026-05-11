package com.everything.system.service;

import com.everything.common.exception.ServiceException;
import com.everything.system.entity.GenTable;
import com.everything.system.entity.GenTableColumn;
import com.everything.system.mapper.GenTableColumnMapper;
import com.everything.system.mapper.GenTableMapper;
import com.everything.system.service.impl.GenTableServiceImpl;
import com.everything.system.service.impl.GenTemplateEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GenTableServiceImpl Tests")
class GenTableServiceImplTest {

    @Mock
    private GenTableMapper genTableMapper;

    @Mock
    private GenTableColumnMapper genTableColumnMapper;

    @Mock
    private GenTemplateEngine templateEngine;

    @InjectMocks
    private GenTableServiceImpl genTableService;

    private GenTable sampleTable;
    private GenTableColumn sampleColumn;

    @BeforeEach
    void setUp() {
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

        sampleColumn = new GenTableColumn();
        sampleColumn.setColumnId(1L);
        sampleColumn.setTableId(1L);
        sampleColumn.setColumnName("user_id");
        sampleColumn.setColumnComment("用户ID");
        sampleColumn.setColumnType("bigint");
        sampleColumn.setJavaType("Long");
        sampleColumn.setJavaField("userId");
        sampleColumn.setIsPk("1");
        sampleColumn.setIsIncrement("1");
        sampleColumn.setIsList("1");
        sampleColumn.setIsQuery("1");
    }

    @Nested
    @DisplayName("selectDbTableList Tests")
    class SelectDbTableListTests {

        @Test
        @DisplayName("should return database tables from mapper")
        void selectDbTableList_returnsTables() {
            List<GenTable> expected = List.of(sampleTable);
            when(genTableMapper.selectDbTableList(anyMap())).thenReturn(expected);

            List<GenTable> result = genTableService.selectDbTableList(new HashMap<>());

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTableName()).isEqualTo("sys_user");
            verify(genTableMapper).selectDbTableList(anyMap());
        }

        @Test
        @DisplayName("should pass query parameters to mapper")
        void selectDbTableList_passesQueryParams() {
            Map<String, Object> query = new HashMap<>();
            query.put("tableName", "sys");
            when(genTableMapper.selectDbTableList(query)).thenReturn(new ArrayList<>());

            genTableService.selectDbTableList(query);

            verify(genTableMapper).selectDbTableList(query);
        }

        @Test
        @DisplayName("should return empty list when no tables found")
        void selectDbTableList_returnsEmptyWhenNoTables() {
            when(genTableMapper.selectDbTableList(anyMap())).thenReturn(new ArrayList<>());

            List<GenTable> result = genTableService.selectDbTableList(new HashMap<>());

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("downloadCode Tests")
    class DownloadCodeTests {

        @Test
        @DisplayName("should generate ZIP for single table")
        void downloadCode_singleTable_returnsZipBytes() throws Exception {
            when(genTableMapper.selectOne(any())).thenReturn(sampleTable);
            when(genTableColumnMapper.selectList(any())).thenReturn(List.of(sampleColumn));
            doReturn("// generated code").when(templateEngine).process(anyString(), any(GenTable.class));

            byte[] result = genTableService.downloadCode("sys_user");

            assertThat(result).isNotNull();
            assertThat(result.length).isGreaterThan(0);
            // ZIP magic bytes: PK\x03\x04
            assertThat(result[0]).isEqualTo((byte) 0x50);
            assertThat(result[1]).isEqualTo((byte) 0x4B);
        }

        @Test
        @DisplayName("should generate ZIP for multiple tables")
        void downloadCode_multipleTables_returnsZipBytes() throws Exception {
            GenTable table2 = new GenTable();
            table2.setTableId(2L);
            table2.setTableName("sys_role");
            table2.setClassName("SysRole");
            table2.setPackageName("com.everything.system");
            table2.setModuleName("system");
            table2.setBusinessName("role");
            table2.setTableComment("角色表");

            when(genTableMapper.selectOne(any())).thenReturn(sampleTable).thenReturn(table2);
            when(genTableColumnMapper.selectList(any())).thenReturn(List.of(sampleColumn));
            doReturn("// generated code").when(templateEngine).process(anyString(), any(GenTable.class));

            byte[] result = genTableService.downloadCode("sys_user,sys_role");

            assertThat(result).isNotNull();
            assertThat(result.length).isGreaterThan(0);
        }

        @Test
        @DisplayName("should throw exception for non-existent table")
        void downloadCode_nonExistentTable_throwsException() {
            when(genTableMapper.selectOne(any())).thenReturn(null);

            assertThatThrownBy(() -> genTableService.downloadCode("non_existent"))
                    .isInstanceOf(ServiceException.class);
        }
    }

    @Nested
    @DisplayName("synchDb Tests")
    class SynchDbTests {

        @Test
        @DisplayName("should sync columns from database")
        void synchDb_updatesColumns() {
            GenTableColumn dbColumn = new GenTableColumn();
            dbColumn.setColumnName("user_name");
            dbColumn.setColumnComment("用户名");
            dbColumn.setColumnType("varchar(100)");
            dbColumn.setColumnKey("");
            dbColumn.setExtra("");

            when(genTableMapper.selectOne(any())).thenReturn(sampleTable);
            when(genTableMapper.selectDbColumns("sys_user")).thenReturn(List.of(dbColumn));

            genTableService.synchDb("sys_user");

            verify(genTableColumnMapper).delete(any());
            verify(genTableColumnMapper, atLeastOnce()).insert(any());
        }

        @Test
        @DisplayName("should throw exception for non-existent table")
        void synchDb_nonExistentTable_throwsException() {
            when(genTableMapper.selectOne(any())).thenReturn(null);

            assertThatThrownBy(() -> genTableService.synchDb("non_existent"))
                    .isInstanceOf(ServiceException.class);
        }
    }
}
