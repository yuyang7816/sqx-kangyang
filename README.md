<div align="center">

# **省钱兄 JAVA 社区康养项目全套开源系统（JAVA + Uni-app + Vue）**

**服务端 · 管理端 · 用户端**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-1.8-orange.svg)](docs/服务端-功能说明.md)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.6.11-6DB33F.svg)](docs/服务端-功能说明.md)
[![Vue](https://img.shields.io/badge/Vue-3-42b883.svg)](sqky-admin/package.json)
[![uni-app](https://img.shields.io/badge/uni--app-用户端-2b9939.svg)](sqky-uniapp/manifest.json)

八年沉淀，分批次开源由 AI 辅助开发的系统源码。  
开源为生态，服务才是根基。欢迎各位开发者一同交流。

</div>

---
⭐ 如果觉得项目不错，请点击右上角 Star 收藏支持！您的 Star 是我们持续开源迭代的最大动力！

## **1. 项目简介**

**省钱兄社区康养项目全套开源系统**是一套面向社区居民健康养老与社区生活服务的三端系统，内置 **健康档案、在线问诊、社区活动、邻里互助、食堂订餐、上门服务、康养商城、积分会员**，采用前后端分离架构，服务端、管理端、用户端全套代码开源。

服务端基于 **Spring Boot 2.6.11**（**Java 8**）与 **MyBatis-Plus** 构建，负责接口、数据库，以及短信、对象存储、支付、地图等外部能力。  
管理端基于 **Vue 3 + Element Plus + Vite** 开发，供运营人员与社区管理员在电脑浏览器中维护社区、健康、问诊、食堂、商城、订单、会员、财务与系统设置。  
用户端基于 **uni-app（Vue 3）** 开发，覆盖 H5 与微信小程序。居民绑定社区后可使用健康、问诊、活动、邻里、食堂、报修、商城等能力；部分员工履约入口（食堂、报修、活动等）也在同一套用户端中完成。

本仓库为服务端、管理端、用户端全套源码。线上 H5 演示见 [https://sqky.xianmxkj.com](https://sqky.xianmxkj.com)（与仓库用户端同源）。

- **官方网站开源计划**：[https://www.xiansqx.com](https://www.xiansqx.com)
- **开源计划**：[https://opensource.xiansqx.cn](https://opensource.xiansqx.cn)
- **官方文档**：[功能说明与运行教程](docs/服务端-运行教程.md)
- **Gitee 仓库**：[https://gitee.com/maxiaodong1996/sqx-kangyang.git](https://gitee.com/maxiaodong1996/sqx-kangyang.git)
- **GitHub 仓库**：[https://github.com/yuyang7816/sqx-kangyang.git](https://github.com/yuyang7816/sqx-kangyang.git)


## **2. 移动端界面预览**

截图来自本项目线上 H5 演示站 [https://sqky.xianmxkj.com](https://sqky.xianmxkj.com)（与 `sqky-uniapp` 构建产物一致），手机视口截取。一行放不下时可左右滑动查看。

<div style="overflow-x: auto; -webkit-overflow-scrolling: touch;">
<table>
  <tr>
    <th align="center" nowrap>首页</th>
    <th align="center" nowrap>社区</th>
    <th align="center" nowrap>商城</th>
    <th align="center" nowrap>服务</th>
    <th align="center" nowrap>我的</th>
    <th align="center" nowrap>登录</th>
  </tr>
  <tr>
    <td align="center" nowrap><img src="docs/images/uniapp-home.png" width="160" alt="首页" /></td>
    <td align="center" nowrap><img src="docs/images/uniapp-community.png" width="160" alt="社区" /></td>
    <td align="center" nowrap><img src="docs/images/uniapp-mall.png" width="160" alt="商城" /></td>
    <td align="center" nowrap><img src="docs/images/uniapp-service.png" width="160" alt="服务" /></td>
    <td align="center" nowrap><img src="docs/images/uniapp-my.png" width="160" alt="我的" /></td>
    <td align="center" nowrap><img src="docs/images/uniapp-login.png" width="160" alt="登录" /></td>
  </tr>
</table>
</div>

## **3. 开源说明**

> **【省钱兄科技｜开源计划启动】**
>
> 八年沉淀，我们将分批次开源全套由 AI 辅助开发的系统源码。  
> 本项目采用 **Apache 2.0** 许可协议，源码供学习、技术研究、商业使用、二次开发与参考使用。  
> **开源为生态，服务才是根基；** 欢迎各位开发者一同交流。

## **4. 快速开始**

建议顺序：**先服务端，再管理端，最后用户端。** 管理端和用户端都要等服务端已经启动，才能登录和加载数据。

**说明：** 仓库里**不包含** `node_modules`（体积大、随系统生成）。克隆或下载后，在 **`sqky-admin`** 目录下**必须先执行一次** `npm install`，再启动开发命令。用户端推荐用 HBuilderX 打开 `sqky-uniapp` 运行；界面组件在 `uni_modules/uview-plus` 中，一般无需再单独安装。详细步骤见下方与 [docs](docs/管理端-运行教程.md) 中的运行教程。

### **4.1 服务端**

安装 **JDK 8**、**Maven**、**MySQL 8**。新建数据库 `shequkangyang`，导入 [`sqky-server/sql/shequkangyang.sql`](sqky-server/sql/shequkangyang.sql)。

本地开发时，将 [`sqky-server/sqx-application/src/main/resources/application.yml`](sqky-server/sqx-application/src/main/resources/application.yml) 中的 `spring.profiles.active` 改为 **`dev`**，并按本机环境修改 [`application-dev.yml`](sqky-server/sqx-application/src/main/resources/application-dev.yml) 里的数据库账号密码（库名保持 `shequkangyang`）。

在 `sqky-server` 目录执行 Maven 启动。默认 **端口 9140**，上下文路径 **`/sqx_fast`**。接口文档：`http://127.0.0.1:9140/sqx_fast/doc.html`（Knife4j）。

启动前请先开启本机 Redis（登录态与系统配置缓存会用到，默认 `localhost:6379`）。开发配置见 `application-dev.yml` 中的 `redisson` 段。

更完整的模块划分与接口约定见 [服务端功能说明](docs/服务端-功能说明.md)。

### **4.2 管理端**

安装 **Node.js 18+**（见 `sqky-admin/package.json` 的 `engines`）。进入 `sqky-admin` 目录，**首次运行前**安装依赖并启动：

```bash
cd sqky-admin
npm install
npm run dev
```

`npm install` 会根据 `package.json` / `package-lock.json` 在本机生成 `node_modules`，只需在依赖变更或新克隆后执行。

开发站点默认端口 **5175**。请将接口地址指向本机服务端（`http://localhost:9140`，路径 `/sqx_fast/`），见 [`sqky-admin/.env.development`](sqky-admin/.env.development)。

演示管理端账号：`admin` / `123456`（以库中数据为准）。

### **4.3 用户端**

**HBuilderX（推荐）：** 打开 `sqky-uniapp` 目录，运行到浏览器或微信开发者工具。应用面向社区康养，底部五个入口：**首页、社区、商城、服务、我的**。

本机联调时，请将 [`sqky-uniapp/common/config.js`](sqky-uniapp/common/config.js) 中的接口地址改为：

```javascript
const ROOTPATH = "http://localhost:9140/sqx_fast";
const ROOTPATH3 = "ws://localhost:9140/sqx_fast/";
```

仓库默认可能是线上地址 `https://sqky.xianmxkj.com/sqx_fast`。`manifest.json` 里 H5 已配置开发代理：把 `/sqx_fast` 转到 `http://localhost:9140`。

短信、微信、支付、对象存储、地图等密钥需自行申请，并在管理端相关配置页填写。

## **5. 文档**

| 想做的事 | 打开哪一份 |
|---|---|
| 把服务端跑起来 | [服务端运行教程](docs/服务端-运行教程.md) |
| 看服务端能做什么 | [服务端功能说明](docs/服务端-功能说明.md) |
| 把管理端跑起来 | [管理端运行教程](docs/管理端-运行教程.md) |
| 看管理端能做什么 | [管理端功能说明](docs/管理端-功能说明.md) |
| 把用户端跑起来 | [用户端运行教程](docs/用户端-运行教程.md) |
| 看用户端能做什么 | [用户端功能说明](docs/用户端-功能说明.md) |

## **6. 目录结构**

仓库根目录只放三端代码、说明和协议。编译出来的 `target`、`dist`、`unpackage`、`node_modules` 是运行时生成的，不需要改。

### **6.1 仓库根目录**

| 路径 | 是什么 |
|---|---|
| `sqky-server` | **服务端**。接口、数据库脚本、支付、短信、地图等能力都在这里 |
| `sqky-admin` | **管理端**。运营人员在电脑浏览器里打开的后台 |
| `sqky-uniapp` | **用户端**。居民 / 员工用的手机应用，也可在浏览器 H5 预览 |
| `docs` | 功能说明、运行教程与 README 预览截图 |
| `LICENSE` | Apache License 2.0 全文 |

### **6.2 服务端 `sqky-server`**

| 路径 | 是什么 |
|---|---|
| `sqx-application` | 启动入口与应用配置。主程序在 `com.sqx.SqxApplication` |
| `sqx-modules/sqx-app` | C 端与业务接口：社区、健康、问诊、食堂、商城、会员、积分等 |
| `sqx-modules/sqx-system` | 系统模块：用户、配置、权限等实体与基础能力 |
| `sqx-common` | 公共组件：Web、MyBatis、Redis、短信、支付、文件、文档等 |
| `sqx-application/src/main/resources` | `application.yml` 与各环境配置 |
| `sql/shequkangyang.sql` | 要导入的数据库脚本，库名建议是 `shequkangyang` |

### **6.3 管理端 `sqky-admin`**

| 路径 | 是什么 |
|---|---|
| `src/views/DashboardView.vue` | 数据统计 / 运营看板 |
| `src/views/user` | C 端用户列表与详情 |
| `src/views/operations` | 轮播、金刚区、首页推荐、热搜、社区活动 |
| `src/views/community` | 社区、邻里审核、报修、志愿、岗位 |
| `src/views/health` | 健康档案、健康数据、预警规则 / 事件、家属绑定 |
| `src/views/consultation` | 医生、排班、问诊记录、症状库、药品库、AI 配置 |
| `src/views/service` | 食堂菜单 / 订单、上门服务项目与预约 |
| `src/views/mall` | 商品、订单、售后 |
| `src/views/marketing` | 会员等级、积分、拼团、分销 |
| `src/views/content` | 健康资讯、帮助中心 |
| `src/views/device` | 设备型号、设备绑定、IoT 配置 |
| `src/views/system` | 管理员、角色、菜单、权限、字典、系统配置 |
| `src/router` | 页面地址和菜单对应关系 |
| `src/api` | 请求封装与各业务接口 |

### **6.4 用户端 `sqky-uniapp`**

| 路径 | 是什么 |
|---|---|
| `pages/index` | 首页：搜索、轮播、金刚区与热门活动 |
| `pages/community` | 社区：公告、活动、健康资讯 |
| `pages/mall` | 康养商城：分类、商品、购物车 |
| `pages/service` | 服务：食堂、邻里、报修、志愿 |
| `pages/my` | 我的：钱包、积分、订单、预约、设置等 |
| `pages/auth` | 登录、实名认证 |
| `pages/health` | 健康档案、健康数据、家属绑定 |
| `pages/consultation` | 在线问诊、医生、会话 |
| `pages/canteen` | 社区食堂菜单与订餐 |
| `pages/neighbor` / `repair` / `volunteer` / `job` | 邻里互助、报修、志愿、就业 |
| `common` | 接口地址、请求封装等公共逻辑 |
| `components` | 页面里重复使用的组件 |
| `static` | 图标与默认图片 |
| `pages.json` | 页面路由与底部导航（首页 / 社区 / 商城 / 服务 / 我的） |
| `manifest.json` | 应用名称、小程序 AppId、H5 等配置 |

界面组件使用 **uview-plus**。居民使用、部分员工履约均在用户端完成。

## **7. 核心特性与技术栈**

### **7.1 核心特性**

· **社区绑定后按社区提供活动、食堂、报修、邻里等本地服务**  
· **健康档案、健康数据趋势、预警规则与家属查看**  
· **在线问诊：医生排班、预约会话，可对接 AI 问诊**  
· **社区活动报名、邻里互助、志愿服务、就业招聘、社区报修**  
· **社区食堂订餐、上门服务预约与履约**  
· **康养商城：商品、购物车、下单支付、物流、售后**  
· **会员成长值、积分兑换、钱包充值提现、分销推广**  
· **管理端社区 / 健康 / 问诊 / 食堂 / 商城 / 订单 / 财务 / 系统配置**  
· **短信登录、微信登录、地图选点、适老化字号**

业务细节见 [服务端功能说明](docs/服务端-功能说明.md) 与 Knife4j `doc.html`。

版本以仓库里的配置文件为准。没写死版本号的，按上文快速开始安装对应大版本即可。

### **7.2 服务端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 语言 | **Java** | **1.8** | 整个服务端。不能换成 11 或 17 |
| 框架 | **Spring Boot** | **2.6.11** | 提供网页接口，端口 `9140`，路径 `/sqx_fast` |
| 持久化 | **MyBatis-Plus** | **3.5.3.2** | 读写 MySQL |
| 构建 | **Maven** | 3.6 及以上 | 下载依赖、编译、启动 |
| 数据库 | **MySQL** | 8.0 及以上 | 业务数据。库名 `shequkangyang`，脚本是 `sqky-server/sql/shequkangyang.sql` |
| 连接池 | **Druid** | 随工程 | 管理数据库连接 |
| 缓存 | **Redis / Redisson** | 必须 | 登录态、系统配置缓存等；开发默认 `localhost:6379` |
| 接口文档 | **Knife4j / springdoc** | 随工程 | 浏览器打开 `doc.html` |
| 登录验证码 | **Kaptcha** | 0.0.9 | 管理端登录页上的图片验证码 |
| 对象存储 | **阿里云 OSS** 等（可选） | 随工程 | 不填密钥时图片可存本机路径 |
| 支付 | 微信支付、支付宝等 | 随工程 | 商城、食堂、充值、会员等。密钥要自己申请 |
| 地图 | 定位 / 选点 / 导航 | 可配置 | 收货地址、上门服务与社区选点 |

### **7.3 管理端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 运行环境 | **Node.js** | **18+** | 安装依赖、启动开发网站 |
| 页面框架 | **Vue** | **3.5** | 后台每一个页面 |
| 构建 | **Vite** | **5.x** | 开发时热更新，默认端口 `5175` |
| 界面组件 | **Element Plus** | **2.x** | 表格、表单、弹窗、菜单 |
| 页面跳转 | **Vue Router** | **4.x** | 登录页、看板和各业务页的地址 |
| 状态 | **Pinia** | **3.x** | 记住登录等信息 |
| 请求 | **Axios** | **1.x** | 把操作发给服务端 |

### **7.4 用户端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 框架 | **uni-app** | Vue 3 | 同一套页面可运行到浏览器、微信小程序 |
| 开发工具 | **HBuilderX** 或 CLI | 正式版 | 编译并运行到 Chrome 或微信开发者工具 |
| 界面组件 | **uview-plus** | 3.x | 按钮、输入框、轮播、弹窗等 |
| 状态 | 本地缓存 / 自有 store | 随工程 | 登录与业务状态 |
| 浏览器预览 | H5 | 以控制台为准 | 电脑上看用户端 |
| 微信小程序 | 微信开发者工具 | 可选 | 要自己的小程序 AppId 才能真机预览 |

## **8. 开源协议**

<div align="center">

本仓库使用 **Apache License 2.0**

全文见 [LICENSE](LICENSE)

</div>

## **9. 社区与支持**

运行、二次开发或商务合作，可以联系 **省钱兄科技**。

使用过程中如果接口起不来、页面打不开，先按本文 **4. 快速开始** 和 `docs` 里的运行教程排查。短信、微信、支付、对象存储、地图等密钥需要自行申请，并在管理端系统配置中填写。仍解决不了时，可通过官方渠道说明你的环境和报错。

当前项目正在测试中，如遇到 BUG，可自行修复或者留言反馈，我们将第一时间进行版本迭代。  
欢迎一起交流学习。开源是把源码开放出来，具体落地、定制和长期维护仍由服务来承接。

<div align="center">

<img src="docs/images/community-qr.jpg" alt="省钱兄科技二维码" width="220" />

**省钱兄科技**

</div>
