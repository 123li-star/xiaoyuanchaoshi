# 超市售货管理系统

## 项目简介

这是一个基于Spring Boot + Vue3的超市售货管理系统，包含用户端和管理端功能。

## 技术栈

### 后端
- Java 1.8
- Spring Boot 2.7.14
- MyBatis-Plus 3.5.3.1
- MySQL 8.0
- Druid 数据库连接池

### 前端
- Vue 3
- Element Plus
- Vite
- Axios
- Vue Router
- Pinia

## 项目结构

```
xiaoyuanchaoshi/
├── backend/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/xiaoyuanchaoshi/
│   │   │   │   ├── controller/    # 控制器层
│   │   │   │   ├── service/       # 服务层
│   │   │   │   ├── mapper/        # 数据访问层
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── config/        # 配置类
│   │   │   │   └── common/        # 公共类
│   │   │   └── resources/
│   │   │       ├── application.yml # 配置文件
│   │   │       └── sql/           # 数据库脚本
│   └── pom.xml
└── admin/            # 前端管理端项目
    ├── src/
    │   ├── views/      # 页面组件
    │   ├── router/     # 路由配置
    │   └── utils/      # 工具类
    ├── package.json
    └── vite.config.js
```

## 功能模块

### 用户端功能
- 商品浏览、分类查询
- 购物车操作
- 下单支付
- 订单查询
- 收货地址管理
- 会员积分查询

### 管理端功能
- 商品管理
- 分类管理
- 供应商管理
- 订单管理
- 会员管理
- 出入库管理
- 公告管理
- 字典管理
- 用户管理
- 管理员管理

## 快速开始

### 1. 数据库准备

```sql
-- 创建数据库
CREATE DATABASE xiaoyuanchaoshi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 导入数据库脚本
mysql -u root -p xiaoyuanchaoshi < backend/src/main/resources/sql/xiaoyuanchaoshi.sql
```

### 2. 后端启动

```bash
cd backend

# 修改数据库配置
# 编辑 src/main/resources/application.yml，修改数据库用户名和密码

# 启动项目
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 3. 前端启动

```bash
cd admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 http://localhost:3000 启动

## 默认账号

### 管理员
- 用户名: admin
- 密码: admin123

## API接口

### 用户端接口
- POST /api/user/register - 用户注册
- POST /api/user/login - 用户登录
- GET /api/product/list - 商品列表
- GET /api/product/{id} - 商品详情
- GET /api/cart/list - 购物车列表
- POST /api/cart/add - 添加购物车
- PUT /api/cart/update - 更新购物车
- DELETE /api/cart/delete/{id} - 删除购物车
- GET /api/order/list - 订单列表
- POST /api/order/create - 创建订单

### 管理端接口
- POST /api/admin/login - 管理员登录
- GET /api/admin/product/list - 商品列表
- POST /api/admin/product/add - 新增商品
- PUT /api/admin/product/update - 更新商品
- DELETE /api/admin/product/delete/{id} - 删除商品
- GET /api/admin/category/list - 分类列表
- POST /api/admin/category/add - 新增分类
- PUT /api/admin/category/update - 更新分类
- DELETE /api/admin/category/delete/{id} - 删除分类
- GET /api/admin/supplier/list - 供应商列表
- POST /api/admin/supplier/add - 新增供应商
- PUT /api/admin/supplier/update - 更新供应商
- DELETE /api/admin/supplier/delete/{id} - 删除供应商
- GET /api/admin/order/list - 订单列表
- GET /api/admin/member/list - 会员列表
- GET /api/admin/stock/list - 出入库列表
- POST /api/admin/stock/add - 新增出入库
- GET /api/admin/notice/list - 公告列表
- POST /api/admin/notice/add - 新增公告
- PUT /api/admin/notice/update - 更新公告
- DELETE /api/admin/notice/delete/{id} - 删除公告
- GET /api/admin/dict/list - 字典列表
- POST /api/admin/dict/add - 新增字典
- PUT /api/admin/dict/update - 更新字典
- DELETE /api/admin/dict/delete/{id} - 删除字典
- GET /api/admin/user/list - 用户列表
- GET /api/admin/admin/list - 管理员列表
- POST /api/admin/admin/add - 新增管理员
- PUT /api/admin/admin/update - 更新管理员
- DELETE /api/admin/admin/delete/{id} - 删除管理员

## 注意事项

1. 确保MySQL服务已启动
2. 修改数据库连接配置（用户名和密码）
3. 首次运行需要导入数据库脚本
4. 前端开发环境需要Node.js 16+版本

## 开发建议

1. 后端开发：使用IDEA或Eclipse
2. 前端开发：使用VS Code
3. 数据库管理：使用Navicat或MySQL Workbench
4. API测试：使用Postman或Apifox

## 许可证

MIT License
