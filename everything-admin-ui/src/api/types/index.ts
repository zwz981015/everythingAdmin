export interface LoginRequest {
  username: string
  password: string
  captchaKey?: string
  captchaCode?: string
}

export interface LoginResponse {
  token: string
  userInfo: UserInfo
}

export interface UserInfo {
  userId: number
  username: string
  nickname: string
  email: string
  phone: string
  avatar: string
  gender?: string
  deptId: number
  deptName?: string
  permissions: string[]
  menus: string[]
}

export interface Result<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PageResult<T = any> {
  total: number
  records: T[]
  pageNum: number
  pageSize: number
}

// 用户管理
export interface User {
  id?: number
  username: string
  password?: string
  nickname: string
  email?: string
  phone?: string
  gender?: string
  avatar?: string
  status: number
  deptId?: number
  deptName?: string
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
  deleted?: number
}

export interface UserQuery {
  username?: string
  nickname?: string
  status?: number
  deptId?: number
  gender?: string
}

// 角色管理
export interface Role {
  id?: number
  name: string
  code: string
  description?: string
  dataScope?: number
  sort?: number
  status: number
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
  deleted?: number
}

export interface RoleQuery {
  name?: string
  code?: string
  status?: number
}

// 菜单管理
export interface Menu {
  id?: number
  parentId: number
  name: string
  code?: string
  type: string
  path?: string
  icon?: string
  component?: string
  formKey?: string
  menuMode?: string
  sort?: number
  visible?: number
  status: number
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
  deleted?: number
  children?: Menu[]
}

export interface MenuTreeNode {
  id: number
  parentId: number
  name: string
  code?: string
  type: string
  path?: string
  icon?: string
  component?: string
  formKey?: string
  menuMode?: string
  sort?: number
  visible?: number
  status?: number
  children?: MenuTreeNode[]
}

// 部门管理
export interface Dept {
  id?: number
  parentId: number
  name: string
  code?: string
  leader?: number
  leaderName?: string
  phone?: string
  email?: string
  sort?: number
  status: number
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
  deleted?: number
  children?: Dept[]
}

// 分页请求
export interface PageQuery {
  pageNum?: number
  pageSize?: number
  [key: string]: any
}

// 代码生成
export interface GenTable {
  tableId?: number
  tableName?: string
  tableComment?: string
  className?: string
  tplCategory?: string
  packageName?: string
  moduleName?: string
  businessName?: string
  functionName?: string
  functionAuthor?: string
  genType?: string
  genPath?: string
  options?: string
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
}

export interface GenTableQuery {
  tableName?: string
  tableComment?: string
}

export interface GenTableColumn {
  columnId?: number
  tableId?: number
  columnName?: string
  columnComment?: string
  columnType?: string
  javaType?: string
  javaField?: string
  isPk?: string
  isIncrement?: string
  isRequired?: string
  isInsert?: string
  isEdit?: string
  isList?: string
  isQuery?: string
  queryType?: string
  htmlType?: string
  dictType?: string
  sort?: number
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
}

// 定时任务
export interface Job {
  jobId?: number
  jobName: string
  jobGroup: string
  invokeTarget: string
  cronExpression: string
  misfirePolicy?: string
  concurrent?: number
  status: number
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
  remark?: string
}

export interface JobQuery {
  jobName?: string
  jobGroup?: string
  status?: number
}

export interface JobLog {
  jobLogId?: number
  jobId: number
  jobName: string
  jobGroup: string
  invokeTarget: string
  jobMessage?: string
  status: number
  exceptionInfo?: string
  startTime?: string
  stopTime?: string
  createTime?: string
}

export interface JobLogQuery {
  jobName?: string
  jobGroup?: string
  status?: number
}

// Excel导入导出结果
export interface ExcelResultVO {
  success: boolean
  message: string
  totalRows: number
  successRows: number
  failRows: number
  errors?: string[]
}
