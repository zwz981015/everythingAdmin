# Graph Report - .  (2026-04-20)

## Corpus Check
- Corpus is ~15,244 words - fits in a single context window. You may not need a graph.

## Summary
- 337 nodes · 421 edges · 63 communities detected
- Extraction: 71% EXTRACTED · 29% INFERRED · 0% AMBIGUOUS · INFERRED: 120 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_API Controllers Layer|API Controllers Layer]]
- [[_COMMUNITY_Service Implementations|Service Implementations]]
- [[_COMMUNITY_System Mgmt & Exceptions|System Mgmt & Exceptions]]
- [[_COMMUNITY_Project Architecture & Config|Project Architecture & Config]]
- [[_COMMUNITY_Exception Handling & Views|Exception Handling & Views]]
- [[_COMMUNITY_JWT Auth & Security Filter|JWT Auth & Security Filter]]
- [[_COMMUNITY_User Service Interface|User Service Interface]]
- [[_COMMUNITY_Pagination & Page Results|Pagination & Page Results]]
- [[_COMMUNITY_Role Service Interface|Role Service Interface]]
- [[_COMMUNITY_API Response Types|API Response Types]]
- [[_COMMUNITY_Date Utilities|Date Utilities]]
- [[_COMMUNITY_Menu Service Interface|Menu Service Interface]]
- [[_COMMUNITY_Auth Service Interface|Auth Service Interface]]
- [[_COMMUNITY_IP Utilities|IP Utilities]]
- [[_COMMUNITY_Status Enumerations|Status Enumerations]]
- [[_COMMUNITY_Spring Security Config|Spring Security Config]]
- [[_COMMUNITY_Application Bootstrap|Application Bootstrap]]
- [[_COMMUNITY_Redis Configuration|Redis Configuration]]
- [[_COMMUNITY_Dashboard Service|Dashboard Service]]
- [[_COMMUNITY_Dashboard Implementation|Dashboard Implementation]]
- [[_COMMUNITY_Module Group 20|Module Group 20]]
- [[_COMMUNITY_Module Group 21|Module Group 21]]
- [[_COMMUNITY_Module Group 22|Module Group 22]]
- [[_COMMUNITY_Module Group 23|Module Group 23]]
- [[_COMMUNITY_Module Group 24|Module Group 24]]
- [[_COMMUNITY_Module Group 25|Module Group 25]]
- [[_COMMUNITY_Module Group 26|Module Group 26]]
- [[_COMMUNITY_Module Group 27|Module Group 27]]
- [[_COMMUNITY_Module Group 28|Module Group 28]]
- [[_COMMUNITY_Module Group 29|Module Group 29]]
- [[_COMMUNITY_Module Group 30|Module Group 30]]
- [[_COMMUNITY_Module Group 31|Module Group 31]]
- [[_COMMUNITY_Module Group 32|Module Group 32]]
- [[_COMMUNITY_Module Group 33|Module Group 33]]
- [[_COMMUNITY_Module Group 34|Module Group 34]]
- [[_COMMUNITY_Module Group 35|Module Group 35]]
- [[_COMMUNITY_Module Group 36|Module Group 36]]
- [[_COMMUNITY_Module Group 37|Module Group 37]]
- [[_COMMUNITY_Module Group 38|Module Group 38]]
- [[_COMMUNITY_Module Group 39|Module Group 39]]
- [[_COMMUNITY_Module Group 40|Module Group 40]]
- [[_COMMUNITY_Module Group 41|Module Group 41]]
- [[_COMMUNITY_Module Group 42|Module Group 42]]
- [[_COMMUNITY_Module Group 43|Module Group 43]]
- [[_COMMUNITY_Module Group 44|Module Group 44]]
- [[_COMMUNITY_Module Group 45|Module Group 45]]
- [[_COMMUNITY_Module Group 46|Module Group 46]]
- [[_COMMUNITY_Module Group 47|Module Group 47]]
- [[_COMMUNITY_Module Group 48|Module Group 48]]
- [[_COMMUNITY_Module Group 49|Module Group 49]]
- [[_COMMUNITY_Module Group 50|Module Group 50]]
- [[_COMMUNITY_Module Group 51|Module Group 51]]
- [[_COMMUNITY_Module Group 52|Module Group 52]]
- [[_COMMUNITY_Module Group 53|Module Group 53]]
- [[_COMMUNITY_Module Group 54|Module Group 54]]
- [[_COMMUNITY_Module Group 55|Module Group 55]]
- [[_COMMUNITY_Module Group 56|Module Group 56]]
- [[_COMMUNITY_Module Group 57|Module Group 57]]
- [[_COMMUNITY_Module Group 58|Module Group 58]]
- [[_COMMUNITY_Module Group 59|Module Group 59]]
- [[_COMMUNITY_Module Group 60|Module Group 60]]
- [[_COMMUNITY_Module Group 61|Module Group 61]]
- [[_COMMUNITY_Module Group 62|Module Group 62]]

## God Nodes (most connected - your core abstractions)
1. `Result` - 13 edges
2. `UserController` - 11 edges
3. `UserService` - 11 edges
4. `UserServiceImpl` - 11 edges
5. `PageResult` - 11 edges
6. `JwtUtils` - 11 edges
7. `RoleController` - 10 edges
8. `RoleService` - 10 edges
9. `RoleServiceImpl` - 10 edges
10. `MenuServiceImpl` - 9 edges

## Surprising Connections (you probably didn't know these)
- `index.html SPA Entry Point` --references--> `everything-admin-ui Frontend Module`  [INFERRED]
  everything-admin-ui/index.html → CLAUDE.md
- `/src/main.ts Frontend Bootstrap` --references--> `User Store (user.ts - Pinia)`  [INFERRED]
  everything-admin-ui/index.html → CLAUDE.md
- `/src/main.ts Frontend Bootstrap` --references--> `Vue Router with Auth Guards`  [INFERRED]
  everything-admin-ui/index.html → CLAUDE.md

## Communities

### Community 0 - "API Controllers Layer"
Cohesion: 0.1
Nodes (5): AuthController, DashboardController, MenuController, RoleController, UserController

### Community 1 - "Service Implementations"
Cohesion: 0.09
Nodes (5): AuthServiceImpl, MenuMapper, SecurityUtils, StringUtils, UserServiceImpl

### Community 2 - "System Mgmt & Exceptions"
Cohesion: 0.09
Nodes (7): AuthException, loadMenuTree(), MenuServiceImpl, handleClose(), handleSubmit(), open(), RoleServiceImpl

### Community 3 - "Project Architecture & Config"
Cohesion: 0.11
Nodes (27): API Request Module (request.ts), API Response Envelope Format, AuthController.java, Authentication Flow, Docker Config (MySQL + Redis), everythingAdmin Project, everything-admin-ui Frontend Module, everything-common Backend Module (+19 more)

### Community 4 - "Exception Handling & Views"
Cohesion: 0.14
Nodes (3): GlobalExceptionHandler, if(), ServiceException

### Community 5 - "JWT Auth & Security Filter"
Cohesion: 0.21
Nodes (2): JwtAuthenticationFilter, JwtUtils

### Community 6 - "User Service Interface"
Cohesion: 0.17
Nodes (1): UserService

### Community 7 - "Pagination & Page Results"
Cohesion: 0.17
Nodes (1): PageResult

### Community 8 - "Role Service Interface"
Cohesion: 0.18
Nodes (1): RoleService

### Community 9 - "API Response Types"
Cohesion: 0.18
Nodes (1): Result

### Community 10 - "Date Utilities"
Cohesion: 0.33
Nodes (1): DateUtils

### Community 11 - "Menu Service Interface"
Cohesion: 0.25
Nodes (1): MenuService

### Community 12 - "Auth Service Interface"
Cohesion: 0.29
Nodes (1): AuthService

### Community 13 - "IP Utilities"
Cohesion: 0.38
Nodes (1): IpUtils

### Community 14 - "Status Enumerations"
Cohesion: 0.4
Nodes (0): 

### Community 15 - "Spring Security Config"
Cohesion: 0.5
Nodes (1): SecurityConfig

### Community 16 - "Application Bootstrap"
Cohesion: 0.67
Nodes (1): SystemApplication

### Community 17 - "Redis Configuration"
Cohesion: 0.67
Nodes (1): RedisConfig

### Community 18 - "Dashboard Service"
Cohesion: 0.67
Nodes (1): DashboardService

### Community 19 - "Dashboard Implementation"
Cohesion: 0.67
Nodes (1): DashboardServiceImpl

### Community 20 - "Module Group 20"
Cohesion: 0.67
Nodes (0): 

### Community 21 - "Module Group 21"
Cohesion: 0.67
Nodes (1): RedisConstant

### Community 22 - "Module Group 22"
Cohesion: 0.67
Nodes (1): EverythingAdminApplication

### Community 23 - "Module Group 23"
Cohesion: 1.0
Nodes (0): 

### Community 24 - "Module Group 24"
Cohesion: 1.0
Nodes (0): 

### Community 25 - "Module Group 25"
Cohesion: 1.0
Nodes (1): UserRole

### Community 26 - "Module Group 26"
Cohesion: 1.0
Nodes (1): Dept

### Community 27 - "Module Group 27"
Cohesion: 1.0
Nodes (1): RoleMenu

### Community 28 - "Module Group 28"
Cohesion: 1.0
Nodes (1): Menu

### Community 29 - "Module Group 29"
Cohesion: 1.0
Nodes (1): User

### Community 30 - "Module Group 30"
Cohesion: 1.0
Nodes (1): Role

### Community 31 - "Module Group 31"
Cohesion: 1.0
Nodes (1): DeptMapper

### Community 32 - "Module Group 32"
Cohesion: 1.0
Nodes (1): UserMapper

### Community 33 - "Module Group 33"
Cohesion: 1.0
Nodes (1): UserRoleMapper

### Community 34 - "Module Group 34"
Cohesion: 1.0
Nodes (1): RoleMapper

### Community 35 - "Module Group 35"
Cohesion: 1.0
Nodes (1): RoleMenuMapper

### Community 36 - "Module Group 36"
Cohesion: 1.0
Nodes (1): LoginUser

### Community 37 - "Module Group 37"
Cohesion: 1.0
Nodes (0): 

### Community 38 - "Module Group 38"
Cohesion: 1.0
Nodes (0): 

### Community 39 - "Module Group 39"
Cohesion: 1.0
Nodes (0): 

### Community 40 - "Module Group 40"
Cohesion: 1.0
Nodes (0): 

### Community 41 - "Module Group 41"
Cohesion: 1.0
Nodes (0): 

### Community 42 - "Module Group 42"
Cohesion: 1.0
Nodes (0): 

### Community 43 - "Module Group 43"
Cohesion: 1.0
Nodes (0): 

### Community 44 - "Module Group 44"
Cohesion: 1.0
Nodes (0): 

### Community 45 - "Module Group 45"
Cohesion: 1.0
Nodes (0): 

### Community 46 - "Module Group 46"
Cohesion: 1.0
Nodes (0): 

### Community 47 - "Module Group 47"
Cohesion: 1.0
Nodes (0): 

### Community 48 - "Module Group 48"
Cohesion: 1.0
Nodes (0): 

### Community 49 - "Module Group 49"
Cohesion: 1.0
Nodes (0): 

### Community 50 - "Module Group 50"
Cohesion: 1.0
Nodes (0): 

### Community 51 - "Module Group 51"
Cohesion: 1.0
Nodes (0): 

### Community 52 - "Module Group 52"
Cohesion: 1.0
Nodes (0): 

### Community 53 - "Module Group 53"
Cohesion: 1.0
Nodes (0): 

### Community 54 - "Module Group 54"
Cohesion: 1.0
Nodes (0): 

### Community 55 - "Module Group 55"
Cohesion: 1.0
Nodes (0): 

### Community 56 - "Module Group 56"
Cohesion: 1.0
Nodes (0): 

### Community 57 - "Module Group 57"
Cohesion: 1.0
Nodes (0): 

### Community 58 - "Module Group 58"
Cohesion: 1.0
Nodes (0): 

### Community 59 - "Module Group 59"
Cohesion: 1.0
Nodes (0): 

### Community 60 - "Module Group 60"
Cohesion: 1.0
Nodes (0): 

### Community 61 - "Module Group 61"
Cohesion: 1.0
Nodes (0): 

### Community 62 - "Module Group 62"
Cohesion: 1.0
Nodes (0): 

## Knowledge Gaps
- **16 isolated node(s):** `UserRole`, `Dept`, `RoleMenu`, `Menu`, `User` (+11 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **Thin community `Module Group 23`** (2 nodes): `App.vue`, `main.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 24`** (2 nodes): `index.vue`, `fetchMenus()`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 25`** (2 nodes): `UserRole.java`, `UserRole`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 26`** (2 nodes): `Dept`, `Dept.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 27`** (2 nodes): `RoleMenu.java`, `RoleMenu`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 28`** (2 nodes): `Menu.java`, `Menu`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 29`** (2 nodes): `User.java`, `User`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 30`** (2 nodes): `Role.java`, `Role`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 31`** (2 nodes): `DeptMapper`, `DeptMapper.java`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 32`** (2 nodes): `UserMapper.java`, `UserMapper`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 33`** (2 nodes): `UserRoleMapper.java`, `UserRoleMapper`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 34`** (2 nodes): `RoleMapper.java`, `RoleMapper`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 35`** (2 nodes): `RoleMenuMapper.java`, `RoleMenuMapper`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 36`** (2 nodes): `LoginUser.java`, `LoginUser`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 37`** (1 nodes): `uno.config.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 38`** (1 nodes): `vite.config.d.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 39`** (1 nodes): `vite.config.js`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 40`** (1 nodes): `vite.config.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 41`** (1 nodes): `user.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 42`** (1 nodes): `UserDropdown.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 43`** (1 nodes): `Breadcrumb.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 44`** (1 nodes): `StatCard.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 45`** (1 nodes): `EmptyState.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 46`** (1 nodes): `request.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 47`** (1 nodes): `index.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 48`** (1 nodes): `menu.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 49`** (1 nodes): `dashboard.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 50`** (1 nodes): `role.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 51`** (1 nodes): `index.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 52`** (1 nodes): `user.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 53`** (1 nodes): `auth.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 54`** (1 nodes): `index.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 55`** (1 nodes): `RoleModal.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 56`** (1 nodes): `UserModal.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 57`** (1 nodes): `DeptModal.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 58`** (1 nodes): `index.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 59`** (1 nodes): `404.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 60`** (1 nodes): `index.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 61`** (1 nodes): `BackgroundEffect.vue`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.
- **Thin community `Module Group 62`** (1 nodes): `index.ts`
  Too small to be a meaningful cluster - may be noise or needs more connections extracted.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Result` connect `API Response Types` to `API Controllers Layer`, `Exception Handling & Views`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Why does `handleSubmit()` connect `System Mgmt & Exceptions` to `API Controllers Layer`, `Exception Handling & Views`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Why does `UserServiceImpl` connect `Service Implementations` to `API Controllers Layer`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **What connects `UserRole`, `Dept`, `RoleMenu` to the rest of the system?**
  _16 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `API Controllers Layer` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Should `Service Implementations` be split into smaller, more focused modules?**
  _Cohesion score 0.09 - nodes in this community are weakly interconnected._
- **Should `System Mgmt & Exceptions` be split into smaller, more focused modules?**
  _Cohesion score 0.09 - nodes in this community are weakly interconnected._