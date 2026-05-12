import request from '../request'

export interface CpuInfo {
  coreCount: number
  usedRate: number
  sysRate: number
  userRate: number
  idleRate: number
}

export interface MemInfo {
  total: number
  used: number
  free: number
  usageRate: number
}

export interface JvmInfo {
  version: string
  home: string
  maxMemory: number
  totalMemory: number
  freeMemory: number
  usedMemory: number
  usageRate: number
  startTime: string
  runTime: string
}

export interface SysInfo {
  osName: string
  osArch: string
  hostname: string
  serverIp: string
}

export interface DiskInfo {
  mount: string
  type: string
  total: number
  used: number
  free: number
  usageRate: number
}

export interface ServerInfo {
  cpu: CpuInfo
  mem: MemInfo
  jvm: JvmInfo
  sys: SysInfo
  disks: DiskInfo[]
}

export const monitorApi = {
  getServerInfo() {
    return request.get<any, { data: ServerInfo }>('/monitor/server')
  }
}
