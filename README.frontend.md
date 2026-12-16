# 农业合作社产供销一体化管理系统

先在[社员管理](http://localhost:15173/#/members)测试已写好的 Spring Boot 接口，再用[地块管理](http://localhost:15173/#/plots)和[种植计划](http://localhost:15173/#/plans)的演示数据练习。开发下一组接口时，对照[接口约定和请求示例](docs/api.md)逐个实现。

## 启动页面

准备 Node.js 20.19 或更高版本。联调社员时先按[后端启动说明](README.md#本地启动后端)运行 `BackendApplication`。在仓库根目录打开 PowerShell，首次启动前端执行以下命令。

```powershell
Set-Location frontend
npm.cmd ci
npm.cmd run dev
```

以后在 `frontend` 目录运行 `npm.cmd run dev`，打开 [http://localhost:15173](http://localhost:15173)。毕设前端固定使用 `15173`。如果该端口已被占用，Vite 会提示并退出，避免自动切换到其他项目的端口。

## 选对数据来源

| 页面 | 初始来源 | 能测什么 |
| --- | --- | --- |
| 社员管理 | 后端接口 | 条件查询、分页、详情、新增、修改、逻辑删除 |
| 地块管理 | 本地演示 | 地块登记、面积、关联计划限制 |
| 种植计划 | 本地演示 | 按地块安排作物和日期，检查可用面积，取消计划 |
| 经营概览、生产批次、采收入库、库存查询、销售出库 | 本地演示 | 建批次、登记采收、核对库存、办理销售出库 |

前三个页面可以各自切换来源，浏览器会记住选择。计划表单始终从与计划相同的来源读取地块。实现地块接口后，可以先单独切换地块页，等种植计划接口也完成后再切换计划页。

**后端模式中的新增、修改、删除会写入后端连接的数据库。** 请使用毕设专用测试库和虚构数据。连接失败时页面会显示错误，想单独练习页面可以手动选择本地演示。演示记录保存在浏览器的 `localStorage`，与 MySQL 各自独立。

## 用一次查询理解前后端

1. 在社员管理选择后端接口，输入姓名「张」，发起查询。打开页面的请求记录，或在浏览器按 F12，打开「网络」并筛选 `members`。
2. [页面组件](frontend/src/production/ProductionView.vue)收集输入，[接口模块](frontend/src/production/api.ts)拼出查询条件，[请求函数](frontend/src/http.ts)用浏览器自带的 `fetch` 发送 `GET /api/members?name=张&pageNum=1&pageSize=10`。浏览器可能显示编码后的 `%E5%BC%A0`。
3. 浏览器把请求发给前端开发服务器。Vite 根据[代理配置](frontend/vite.config.ts)把 `/api` 开头的请求转发到 `http://localhost:8081`，开发时浏览器只需访问同一个地址和端口。
4. [MemberController](backend/src/main/java/com/thesis/agricoop/production/controller/MemberController.java) 用 `@ModelAttribute` 接收查询参数，`@Valid` 触发校验。[MemberService](backend/src/main/java/com/thesis/agricoop/production/service/MemberService.java) 组织姓名模糊查询和分页条件，调用 Mapper 的 `selectPage` 查询 MySQL。
5. Spring 将 `Result<Page<CoopMember>>` 转为 JSON。Vue 用 `data.records` 渲染表格，用 `data.total` 显示总条数。新增时改用 POST，把表单转成 JSON 放进请求体，后端用 `@RequestBody` 接收。

**面试时可以这样讲**

项目的前端用 Vue 3 和 TypeScript，通过 HTTP 调用我写的 Spring Boot 接口。查询条件放在 URL，新增和修改字段放在 JSON 请求体。开发环境用 Vite 代理转发请求。后端负责校验和读写数据库，前端根据返回的状态和数据刷新列表或显示错误原因。

## 用页面检查结果

- 新增一名测试社员，按编号查询。重复新增同一编号应收到 HTTP 409 和「社员编号已存在」。只改年龄，再查详情确认姓名和编号保持不变。
- 在演示模式为 5 亩的「北区 1 号田」登记 3 亩作物。相同日期再登记 3 亩应被拦截。真实接口实现后，在测试库创建同样的空闲地块复测。
- 在社员管理选择「后端接口」，打开右上角「请求记录」里的「社员分页测试」。页码填 1，每页条数先填 100 再填 101，分别点击「发送查询」。前一次应为 HTTP 200，后一次应为 HTTP 400，响应中应有「每页数量不能超过100」。这里会直接发送输入的文本，方便测试空字符串和字母。查询不会改动社员列表或触发写入。
- 请求记录会显示返回的社员信息。只保留最近 15 次请求，刷新或点击「清空记录」即可清空，分享截图前请遮盖个人信息。

## 配置说明

如需更改后端端口，按 [环境变量示例](frontend/.env.example) 在 `frontend/.env.local` 设置 `VITE_API_PROXY_TARGET`，重启 Vite。部署时需要另行配置 `/api` 转发。

`VITE_DATA_MODE` 只控制经营概览和原有产销页面，默认 `mock`。这些页面通过 [repository.ts](frontend/src/repository.ts) 读取数据。接入产品、批次、入库、库存与销售这五组查询接口后，将该变量设为 `api` 并重启 Vite。验证库存时，新建生产批次、登记采收，在库存页查看数量并办理销售出库。

## 在 frontend 目录检查源码

```powershell
npm.cmd run typecheck
npm.cmd run build
```
