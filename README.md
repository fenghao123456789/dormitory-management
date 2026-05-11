# 宿舍管理系统

一个完整的学生宿舍管理系统，包含楼栋管理、房间管理、学生入住、访客登记、报修管理、水电费管理等功能。

## 技术栈

### 后端
- Java 17+
- Spring Boot 3.2.0
- MyBatis
- MySQL 8.0+
- JWT 认证

### 前端
- Vue 3
- Vite
- Element Plus
- Vue Router
- Axios

## 项目结构

```
dormitory-management/
├── backend/                 # Java后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/dormitory/
│   │   │   │   ├── controller/   # API控制器
│   │   │   │   ├── service/      # 业务逻辑
│   │   │   │   ├── mapper/       # MyBatis Mapper
│   │   │   │   ├── model/        # 数据模型
│   │   │   │   ├── config/       # 配置类
│   │   │   │   └── util/         # 工具类
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── pom.xml
│
├── frontend/                # Vue前端
│   ├── src/
│   │   ├── views/           # 页面组件
│   │   ├── api/            # API接口
│   │   ├── router/         # 路由配置
│   │   ├── utils/          # 工具函数
│   │   └── App.vue
│   └── package.json
│
└── database/
    └── schema.sql           # 数据库初始化脚本
```

## 功能模块

1. **用户管理** - 登录、注册、权限控制
2. **楼栋管理** - 楼栋信息CRUD
3. **房间管理** - 房间信息、入住情况
4. **学生管理** - 学生信息、入住/退宿
5. **访客管理** - 来访登记、离开记录
6. **报修管理** - 报修申请、处理流程
7. **水电费管理** - 抄表、计费、缴费
8. **公告管理** - 通知公告发布
9. **数据统计** - Dashboard数据展示

## 快速开始

### 1. 数据库初始化

```bash
# 登录MySQL
mysql -u root -p

# 执行初始化脚本
source database/schema.sql
```

或直接执行：
```bash
mysql -u root -p < database/schema.sql
```

### 2. 后端启动

#### 方式一：使用 Maven 命令行

```bash
cd backend

# 修改数据库配置（如需要）
# 编辑 src/main/resources/application.yml
# 修改数据库连接信息

# 编译运行
mvn spring-boot:run
```

#### 方式二：使用 IntelliJ IDEA（推荐）

1. 打开 IntelliJ IDEA
2. 选择 `File` → `Open`，选择项目的 `backend` 文件夹
3. 等待 IDEA 自动识别 Maven 项目并下载依赖
4. 找到主启动类：`src/main/java/com/dormitory/DormitoryManagementApplication.java`
5. 右键点击该文件 → `Run 'DormitoryManagementApplication'`
6. 控制台显示 "Started DormitoryManagementApplication" 即启动成功

> **提示**: 首次运行时，IDEA 可能会提示配置 JDK，请确保使用 JDK 17 或更高版本。

#### 方式三：使用 VS Code

1. 安装扩展：`Extension Pack for Java` 和 `Spring Boot Extension Pack`
2. 打开 `backend` 文件夹
3. 在 `SPRING BOOT DASHBOARD` 面板中点击启动按钮
4. 或直接打开 `DormitoryManagementApplication.java`，点击 main 方法上方的 `Run`

后端启动后访问：http://localhost:8080

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev
```

前端启动后访问：http://localhost:5173

## 默认账号

- 用户名：`admin`
- 密码：`admin123`

## API文档

后端启动后访问：http://localhost:8080/swagger-ui.html

## 配置说明

### 后端配置 (application.yml)

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/dormitory?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 113298  # 请修改为你的MySQL密码

jwt:
  secret: your-secret-key  # 请修改为安全的密钥
  expiration: 86400000
```

### 前端配置

API基础URL配置在 `src/utils/api.js`：
```javascript
baseURL: 'http://localhost:8080/api'
```

## 开发进度

- [x] 后端框架搭建
- [x] 数据库设计
- [x] 用户认证模块
- [x] 楼栋管理
- [x] 房间管理
- [x] 学生管理
- [x] 访客管理
- [x] 报修管理
- [x] 水电费管理
- [x] 公告管理
- [x] Dashboard统计
- [x] 前端页面开发
- [ ] 测试与优化

## License

MIT