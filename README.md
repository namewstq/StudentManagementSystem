# 攀枝花学院"智慧公寓"综合服务系统

## 项目简介

这是一个基于 Java Web 技术栈的学生公寓综合管理系统，实现了学生管理、报修服务、水电缴费、门禁通行、公告发布等核心功能。系统采用经典的 MVC 架构，支持多角色（学生、维修员、宿管、管理员）协同工作。

## 技术栈

- **后端**: Java Servlet + Jakarta EE 10
- **前端**: JSP + HTML5 + CSS3 + JavaScript + Bootstrap
- **数据库**: MySQL 8.0
- **缓存**: Redis 6.x (Jedis 客户端)
- **认证**: JWT (JJWT 0.11.5)
- **密码加密**: BCrypt
- **JSON 处理**: Gson 2.10.1
- **Excel 处理**: Apache POI 5.3.0
- **实时通信**: WebSocket
- **构建工具**: Maven 3.6+
- **应用服务器**: Apache Tomcat 10.x

## 核心功能

### 1. 用户认证模块
- ✅ 用户登录/登出
- ✅ JWT Token 认证
- ✅ Session 会话管理
- ✅ 防暴力破解（IP 锁定）
- ✅ Token 自动刷新

### 2. 学生管理模块
- ✅ 学生信息 CRUD
- ✅ Excel 批量导入
- ✅ 学生列表查询
- ✅ 宿舍分配

### 3. 报修管理模块
- ✅ 在线提交报修工单
- ✅ 工单状态跟踪
- ✅ 维修员派单
- ✅ 维修进度更新
- ✅ WebSocket 实时通知

### 4. 水电账单模块
- ✅ 账单查询
- ✅ 用量统计
- ✅ 缴费记录
- ✅ 欠费提醒

### 5. 门禁管理模块
- ✅ 访客预约
- ✅ 二维码生成
- ✅ 开门记录查询
- ✅ 权限控制

### 6. 公告管理模块
- ✅ 公告发布
- ✅ 公告查看
- ✅ 阅读统计
- ✅ 分页查询

### 7. 信用积分模块
- ✅ 积分查询
- ✅ 违章记录
- ✅ 信用等级评定
- ✅ 积分变动日志

### 8. 设备管理模块
- ✅ 设备台账
- ✅ 状态监控
- ✅ 设备分类查询

### 9. 违章管理模块
- ✅ 违章记录
- ✅ 处罚管理
- ✅ 违章统计

## 项目结构

```
StudentManagementSystem/
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── bean/           # 实体类
│   │   │   ├── dao/            # 数据访问层
│   │   │   ├── filter/         # 过滤器
│   │   │   ├── listener/       # 监听器
│   │   │   ├── servlet/        # 控制器
│   │   │   ├── util/           # 工具类
│   │   │   └── websocket/      # WebSocket
│   │   ├── resources/
│   │   │   └── db.properties   # 数据库配置
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml     # Web 配置
│   │       │   └── include/    # 公共组件
│   │       ├── css/            # 样式文件
│   │       ├── js/             # JavaScript
│   │       └── *.jsp           # JSP 页面
│   └── test/                   # 测试代码
├── pom.xml                     # Maven 配置
├── build.bat                   # Windows 构建脚本
├── database_init.sql           # 数据库初始化脚本
├── mock_data.sql               # 模拟数据
└── README.md                   # 项目说明
```

## 快速开始

### 环境要求

- JDK 17 或以上
- Apache Tomcat 10.x
- MySQL 8.0
- Redis 6.x
- Maven 3.6+

### 安装步骤

#### 1. 克隆项目

```bash
git clone <repository-url>
cd StudentManagementSystem
```

#### 2. 初始化数据库

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE smart_dorm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入表结构和数据
mysql -u root -p smart_dorm < database_init.sql
mysql -u root -p smart_dorm < mock_data.sql
```

#### 3. 配置数据库连接

编辑 `src/main/resources/db.properties`:

```properties
url=jdbc:mysql://localhost:3306/smart_dorm?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
user=root
password=你的数据库密码
```

#### 4. 配置 Redis

编辑 `src/main/java/com/example/util/RedisUtil.java`:

```java
private static final String REDIS_HOST = "localhost";
private static final int REDIS_PORT = 6379;
private static final String REDIS_PASSWORD = ""; // 如果有密码则填写
```

#### 5. 启动 Redis

```bash
# Windows
redis-server.exe

# Linux/Mac
redis-server
```

#### 6. 编译打包

```bash
# 使用构建脚本（Windows）
build.bat

# 或使用 Maven 命令
mvn clean package
```

#### 7. 部署到 Tomcat

```bash
# 复制 WAR 包到 Tomcat
cp target/StudentManagementSystem-1.0-SNAPSHOT.war $TOMCAT_HOME/webapps/

# 启动 Tomcat
$TOMCAT_HOME/bin/startup.sh  # Linux/Mac
$TOMCAT_HOME\bin\startup.bat  # Windows
```

#### 8. 访问系统

打开浏览器访问: `http://localhost:8080/StudentManagementSystem-1.0-SNAPSHOT/`

默认账号:
- 管理员: `admin` / `admin123`
- 学生: `student1` / `123456`

## API 文档

详细的 API 接口文档请查看 [开发实现说明书.md](开发实现说明书.md) 第 8.3 节。

### 主要接口

| 模块 | 接口路径 | 方法 | 说明 |
|------|---------|------|------|
| 认证 | `/api/login` | POST | 用户登录 |
| 学生 | `/api/student/list` | GET | 查询学生列表 |
| 报修 | `/api/repair/submit` | POST | 提交报修 |
| 账单 | `/api/bill/list` | GET | 查询账单 |
| 访客 | `/api/visitor/apply` | POST | 访客预约 |
| 公告 | `/api/announcement/list` | GET | 查询公告 |
| 信用 | `/api/credit/info` | GET | 查询信用积分 |
| 设备 | `/api/device/list` | GET | 查询设备列表 |

## 安全特性

- ✅ **JWT 认证**: 无状态身份验证
- ✅ **BCrypt 加密**: 密码安全存储
- ✅ **防暴力破解**: IP 锁定机制
- ✅ **CORS 支持**: 跨域请求控制
- ✅ **Session 管理**: 会话超时控制
- ✅ **输入验证**: 防止 SQL 注入和 XSS

## 性能优化

- ✅ **Redis 缓存**: 减少数据库查询
- ✅ **连接池**: 高效数据库连接管理
- ✅ **分页查询**: 大数据量优化
- ✅ **WebSocket**: 实时推送替代轮询

## 常见问题

### 1. 登录失败

**问题**: 提示"用户名或密码错误"

**解决方案**:
- 检查数据库中是否存在该用户
- 确认用户状态 `status = 1`
- 检查 Redis 中 IP 是否被锁定

### 2. Token 过期

**问题**: API 请求返回 401

**解决方案**:
- 使用 Refresh Token 刷新: `POST /api/token/refresh`
- 重新登录获取新的 Access Token

### 3. 数据库连接失败

**问题**: 提示"无法连接数据库"

**解决方案**:
- 检查 MySQL 服务是否启动
- 确认 `db.properties` 配置正确
- 检查数据库用户名密码

### 4. Redis 连接失败

**问题**: 登录时提示 Redis 错误

**解决方案**:
- 检查 Redis 服务是否启动
- 确认 Redis 端口（默认 6379）
- 检查防火墙设置

## 开发团队

- 项目负责人: [姓名]
- 后端开发: [姓名]
- 前端开发: [姓名]
- 数据库设计: [姓名]

## 许可证

本项目仅供学习和研究使用。

## 联系方式

如有问题，请联系: [邮箱地址]

---

**最后更新**: 2026-05-12
