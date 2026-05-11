# Phase 2 实施计划

## 目标
实施高优先级功能，使 everythingAdmin 达到主流管理后台框架水平。

## 优先级排序

| 优先级 | 功能 | 工作量 | 状态 |
|--------|------|--------|------|
| #1 | 代码生成器 | 2-3天 | ✅ 已完成 |
| #2 | 定时任务管理 | 2-3天 | ⏳ 待开始 |
| #3 | 系统监控 | 1-2天 | ⏳ 待开始 |
| #4 | 数据权限 | 1-2天 | ⏳ 待开始 |

---

## 1. 代码生成器

### 目标
根据数据库表自动生成完整 CRUD 代码：Entity, Mapper, Service, Controller, Vue 页面

### 后端实现

#### 1.1 数据库表设计

```sql
-- 代码生成业务表
CREATE TABLE gen_table (
  table_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号',
  table_name VARCHAR(200) DEFAULT '' COMMENT '表名称',
  table_comment VARCHAR(500) DEFAULT '' COMMENT '表描述',
  class_name VARCHAR(100) DEFAULT '' COMMENT '实体类名称',
  tpl_category VARCHAR(200) DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
  package_name VARCHAR(100) DEFAULT '' COMMENT '生成包路径',
  module_name VARCHAR(30) DEFAULT '' COMMENT '生成模块名',
  business_name VARCHAR(30) DEFAULT '' COMMENT '生成业务名',
  function_name VARCHAR(50) DEFAULT '' COMMENT '生成功能名',
  function_author VARCHAR(50) DEFAULT '' COMMENT '生成功能作者',
  gen_type CHAR DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
  gen_path VARCHAR(200) DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
  options VARCHAR(1000) DEFAULT '' COMMENT '其它生成选项',
  create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
  create_time DATETIME COMMENT '创建时间',
  update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
  update_time DATETIME COMMENT '更新时间',
  remark VARCHAR(500) DEFAULT NULL COMMENT '备注'
) COMMENT '代码生成业务表';

-- 代码生成业务表字段
CREATE TABLE gen_table_column (
  column_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '编号',
  table_id VARCHAR(64) DEFAULT '' COMMENT '归属表编号',
  column_name VARCHAR(200) DEFAULT '' COMMENT '列名称',
  column_comment VARCHAR(500) DEFAULT '' COMMENT '列描述',
  column_type VARCHAR(100) DEFAULT '' COMMENT '列类型',
  java_type VARCHAR(500) DEFAULT '' COMMENT 'JAVA类型',
  java_field VARCHAR(200) DEFAULT '' COMMENT 'JAVA字段名',
  is_pk CHAR DEFAULT '0' COMMENT '是否主键（1是）',
  is_increment CHAR DEFAULT '0' COMMENT '是否自增（1是）',
  is_required CHAR DEFAULT '0' COMMENT '是否必填（1是）',
  is_insert CHAR DEFAULT '0' COMMENT '是否为插入字段（1是）',
  is_edit CHAR DEFAULT '0' COMMENT '是否编辑字段（1是）',
  is_list CHAR DEFAULT '0' COMMENT '是否列表字段（1是）',
  is_query CHAR DEFAULT '0' COMMENT '是否查询字段（1是）',
  query_type VARCHAR(200) DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
  html_type VARCHAR(200) DEFAULT '' COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  dict_type VARCHAR(200) DEFAULT '' COMMENT '字典类型',
  sort INT COMMENT '排序',
  create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
  create_time DATETIME COMMENT '创建时间',
  update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
  update_time DATETIME COMMENT '更新时间',
  remark VARCHAR(500) DEFAULT NULL COMMENT '备注'
) COMMENT '代码生成业务表字段';
```

#### 1.2 后端文件

| 文件 | 路径 | 说明 |
|------|------|------|
| GenTable.java | entity/ | 代码生成表实体 |
| GenTableColumn.java | entity/ | 列配置实体 |
| GenTableMapper.java | mapper/ | 表Mapper |
| GenTableColumnMapper.java | mapper/ | 列Mapper |
| GenTableMapper.xml | resources/mapper/ | 表SQL映射 |
| GenTableColumnMapper.xml | resources/mapper/ | 列SQL映射 |
| GenTableService.java | service/ | 服务接口 |
| GenTableServiceImpl.java | service/impl/ | 服务实现 |
| GenController.java | controller/ | 控制器 |

#### 1.3 FreeMarker 模板

| 模板 | 说明 |
|------|------|
| gen/entity.ftl | Entity 实体类 |
| gen/mapper.ftl | Mapper 接口 |
| gen/service.ftl | Service 接口 |
| gen/serviceImpl.ftl | Service 实现 |
| gen/controller.ftl | Controller |
| gen/vue.ftl | Vue 页面 |
| gen/api.ftl | API 模块 |
| gen/sql.ftl | SQL 脚本 |

### 前端实现

| 文件 | 路径 | 说明 |
|------|------|------|
| gen.ts | api/modules/gen.ts | API 模块 |
| index.vue | views/system/gen/index.vue | 代码生成列表 |
| GenModal.vue | views/system/gen/components/GenModal.vue | 配置弹窗 |

---

## 2. 定时任务管理

### 目标
集成 Quartz 实现定时任务的增删改查、暂停恢复、执行日志

### 后端实现

| 文件 | 路径 | 说明 |
|------|------|------|
| Job.java | entity/ | 任务实体 |
| JobLog.java | entity/ | 执行日志实体 |
| JobMapper.java | mapper/ | 任务Mapper |
| JobLogMapper.java | mapper/ | 日志Mapper |
| JobService.java | service/ | 任务服务 |
| JobLogService.java | service/ | 日志服务 |
| JobController.java | controller/ | 控制器 |
| QuartzJob.java | quartz/ | Quartz Job实现 |
| QuartzDisallowConcurrentExecution.java | quartz/ | 并发控制 |

### 前端实现

| 文件 | 路径 | 说明 |
|------|------|------|
| job.ts | api/modules/job.ts | API 模块 |
| index.vue | views/system/job/index.vue | 任务列表 |
| JobLog.vue | views/system/job/jobLog.vue | 执行日志 |

---

## 3. 系统监控

### 目标
展示服务器 CPU/内存/磁盘、JVM、Redis 运行状态

### 后端实现

| 文件 | 路径 | 说明 |
|------|------|------|
| MonitorController.java | controller/ | 监控控制器 |
| Server.java | model/monitor/ | 服务器信息 |
| Cpu.java | model/monitor/ | CPU信息 |
| Mem.java | model/monitor/ | 内存信息 |
| Sys.java | model/monitor/ | 系统信息 |
| Jvm.java | model/monitor/ | JVM信息 |
| SysFile.java | model/monitor/ | 磁盘信息 |

### 前端实现

| 文件 | 路径 | 说明 |
|------|------|------|
| monitor.ts | api/modules/monitor.ts | API 模块 |
| index.vue | views/system/monitor/index.vue | 监控页面 |

---

## 4. 数据权限

### 目标
根据角色的 dataScope 字段自动过滤查询数据

### 后端实现

| 文件 | 路径 | 说明 |
|------|------|------|
| DataScope.java | annotation/ | 数据权限注解 |
| DataScopeAspect.java | aspect/ | 数据权限切面 |

### 修改现有 Service
- UserServiceImpl: 增加数据权限过滤
- DeptServiceImpl: 增加数据权限过滤

---

## 实施顺序

### Day 1-3: 代码生成器
- [x] 创建数据库表
- [x] 实现后端 Entity/Mapper/Service/Controller
- [x] 创建 FreeMarker 模板
- [x] 实现前端页面
- [x] 测试生成代码

### Day 4-5: 定时任务管理
- [ ] 添加 Quartz 依赖
- [ ] 创建数据库表
- [ ] 实现后端服务
- [ ] 实现前端页面
- [ ] 测试任务执行

### Day 6: 系统监控
- [ ] 实现后端监控API
- [ ] 实现前端监控页面
- [ ] 测试数据展示

### Day 7: 数据权限
- [ ] 实现注解和切面
- [ ] 修改现有Service
- [ ] 测试权限过滤

---

## 技术依赖

### 后端
- Quartz 2.3.2 (定时任务)
- FreeMarker 2.3.32 (模板引擎)
- OSHI 6.4.0 (系统监控)

### 前端
- 无新增依赖

---

## 验收标准

### 代码生成器
- [x] 能读取数据库表结构
- [x] 能配置列的显示、查询、编辑属性
- [x] 能生成完整可运行的 CRUD 代码
- [x] 生成的代码包含：Entity, Mapper, Service, Controller, Vue, API, SQL

### 定时任务
- [ ] 能创建/编辑/删除任务
- [ ] 能暂停/恢复任务
- [ ] 能立即执行一次任务
- [ ] 能查看执行日志

### 系统监控
- [ ] 展示 CPU 使用率、核心数
- [ ] 展示内存总量、已用、剩余
- [ ] 展示磁盘使用情况
- [ ] 展示 JVM 信息
- [ ] 展示 Redis 信息

### 数据权限
- [ ] 全部数据权限：不过滤
- [ ] 本部门数据权限：只查本部门
- [ ] 本部门及以下：查本部门和下级部门
- [ ] 仅本人数据：只查自己创建的数据

---

*计划创建时间: 2026-05-02*
*最后更新时间: 2026-05-07*
*预计完成时间: 2026-05-09*
