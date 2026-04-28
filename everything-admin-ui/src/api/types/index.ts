export interface LoginRequest {
  username: string
  password: string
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
