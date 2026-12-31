# 实验四 · 登录、角色权限与 AI 输入安全

从本目录打开两个 PowerShell 窗口。环境为 JDK 17 或 21、Maven 3.9、Node.js 22.12+ 或 24。
第一个窗口启动后端：

```powershell
.\start-backend.ps1
```

默认使用 H2 内存数据库，停止服务后演示数据清空。按提示分别设置 admin 和 student 的初始密码（至少 8 个字符，最多 72 个 UTF-8 字节）；脚本为本次启动生成随机 JWT 签名密钥。

第二个窗口启动 Vue 前端：

```powershell
Set-Location frontend
npm.cmd run dev
```

打开 http://127.0.0.1:5174 。后端地址为 http://127.0.0.1:8084 。当前目录已安装前端依赖；复制工程到另一台电脑后先在 frontend 执行 `npm.cmd ci`。构建静态页面使用 `npm.cmd run build`，输出在 frontend/dist。静态站点用同一允许的前端端口提供服务；若更换地址，同时调整 WebConfig.java 的来源和构建时的 VITE_API_BASE。

## 使用 MySQL 持久化

在本机 MySQL 中执行一次：

```sql
CREATE DATABASE IF NOT EXISTS study_lab4 CHARACTER SET utf8mb4;
```

在本目录执行 `.\start-backend.ps1 -MySQL`，输入有该库建表和读写权限的账号。默认端口 3306，可通过 DB_PORT 修改。持久库中的登录账号只在首次启动时创建，再次输入初始密码不会覆盖已有密码。

## 运行验证

1. 以 student 登录，修改自己的显示名，提交课程问题，检查预览中的 system 和 user 消息。普通用户只能访问个人资料和问题预览。
2. 退出后以 admin 登录，检查用户列表并新增、修改、删除测试记录。目录数据与用于登录的账号单独存储。
3. 后端通过 Spring Security 和 @PreAuthorize 校验权限。JWT 有效期 15 分钟，前端仅在内存中持有 Bearer Token，刷新或退出页面会清除登录状态。客户端退出后，已签发令牌在服务端有效期内仍可使用。
4. AccessTest 通过真实登录获取令牌，验证未登录访问 401、普通用户尝试管理操作 403、管理员访问 200 等场景。密码通过 BCrypt 哈希保存，角色与权限关系见 schema.sql。
5. AI 接口只构造消息预览。它校验输入长度和控制字符，独立构造系统指令与用户消息，不连接外部模型或工具；这一步不能保证未来模型抵御所有提示注入。

修改 Java 后，先关闭该实验的后端，再在 backend 目录执行：

```powershell
mvn.cmd -s lab-settings.xml -gs lab-settings.xml package
```

然后再次运行启动脚本。自动化测试使用独立 H2 数据库和模拟 Mapper。
