# 前端布局优化说明

## 布局设计

### 1. 管理员布局 - 左侧固定侧边栏
- 左侧固定250px宽侧边栏，渐变紫色背景 (#667eea → #764ba2)
- 菜单项带图标和激活状态高亮
- 底部包含个人中心、修改密码、退出登录
- 右侧主内容区自适应宽度

**适用页面**: dashboard.jsp, adminUserList.jsp, repairList.jsp, bills.jsp, violations.jsp, devices.jsp, accessLogs.jsp, announcements.jsp, credit.jsp

### 2. 学生布局 - 顶部导航栏
- 顶部固定导航栏（sticky定位），渐变紫色背景
- 水平菜单排列，显示用户名和角色徽章
- 响应式设计，移动端自动换行

**适用页面**: announcements.jsp, myRepairList.jsp, bills.jsp, visitorApply.jsp, credit.jsp, accessQRCode.jsp, accessLogs.jsp

### 3. 维修工布局 - 顶部导航栏（简化版）
- 与学生相同样式，菜单项更简洁聚焦工单处理

**适用页面**: announcements.jsp, repairList.jsp, myRepairList.jsp, credit.jsp

## 使用方法

在JSP中使用新布局：
1. 移除旧引用 `<%@ include file="/WEB-INF/include/header.jsp" %>`
2. 添加新布局 `<%@ include file="/WEB-INF/include/layout.jsp" %>`
3. 页面内容放在 `layout.jsp` 的主内容区中

## 核心特性
- 角色自动识别：根据 `sessionScope.user.role` 自动选择布局
- 菜单激活状态：当前页面自动高亮
- 响应式设计：桌面端完整菜单，移动端（<768px）自动调整
- 统一样式：渐变紫主色调、圆角10px、柔和阴影、0.3s过渡动画

## 文件结构
```
src/main/webapp/WEB-INF/include/
├── header.jsp          # 旧版顶部导航（已废弃）
└── layout.jsp          # 新版统一布局组件
```
