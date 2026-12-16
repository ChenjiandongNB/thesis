# 农业合作社产供销一体化管理系统 API 文档

**后端现状**　社员接口已有 Java 实现。地块、种植计划已有数据库表，下面给出待实现的 Java 接口约定。生产批次、采收、库存和销售保留原有前端演示，文末给出后续接口设计。实际运行结果请按[前端联调说明](../README.frontend.md)验证。

## 联调地址和响应格式

社员页默认请求后端。地块页和种植计划页默认使用浏览器中的演示记录，可以分别在页面切换到后端。计划表单的地块选项沿用计划页当前的数据来源。开发时 Vite 把浏览器发往 `/api` 的请求转发到 Spring Boot。以下是 `frontend/.env.local` 的默认值，按需覆盖后重启 Vite。

```dotenv
VITE_DATA_MODE=mock
VITE_API_BASE_URL=/api
VITE_API_PROXY_TARGET=http://localhost:8081
```

`VITE_DATA_MODE` 只切换经营概览和原有产销页面，`api` 表示接入后端。不同来源的数据独立保存。当前项目在本机开发，未配置登录鉴权。

## 社员、地块和种植计划

以下各表中的 `{id}` 都是数据库主键，例如 `/api/members/7`。表单里填写的 `M001` 是业务编号，不能直接代替主键。

| 操作 | 社员，已实现 | 地块，待实现 | 种植计划，待实现 |
| --- | --- | --- | --- |
| GET 分页 | `/api/members` | `/api/plots` | `/api/planting-plans` |
| GET 详情 | `/api/members/{id}` | `/api/plots/{id}` | `/api/planting-plans/{id}` |
| POST 新增 | `/api/members` | `/api/plots` | `/api/planting-plans` |
| PUT 修改 | `/api/members/{id}` | `/api/plots/{id}` | `/api/planting-plans/{id}` |
| DELETE 退社、删除或取消 | `/api/members/{id}` | `/api/plots/{id}` | `/api/planting-plans/{id}` |

### 查询和分页

GET 把参数放在 URL。每页默认显示 10 条，`pageNum` 从 1 起，`pageSize` 允许 1 至 100。未传的筛选项跳过，多项同时传入时要求全部符合。建议按 `id` 降序排列。

| 资源 | 模糊查询 | 精确查询 | 请求示例 |
| --- | --- | --- | --- |
| 社员 | `name`、`phone` | `age`、`memberNo` | `GET /api/members?name=张&pageNum=1&pageSize=10` |
| 地块 | `plotName`、`location` | `plotNo` | `GET /api/plots?plotNo=DK-007` |
| 种植计划 | `cropName` | `planNo`、`plotId`、`status` | `GET /api/planting-plans?plotId=7&status=0` |

示例中查询匹配到一条虚构社员记录。分页接口将本页对象放进 `data.records`，`total` 是符合条件的总条数，`current` 是当前页码，`size` 是每页条数，`pages` 是总页数。没有记录时返回 `records: []` 和 `total: 0`。详情接口的 `data` 直接放一个对象。

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 7, "memberNo": "M001", "name": "张三", "age": 35,
        "phone": null, "address": null, "joinDate": "2026-12-15", "status": 1,
        "createTime": "2026-12-15T09:00:00", "updateTime": "2026-12-15T09:00:00"
      }
    ],
    "total": 1, "current": 1, "size": 10, "pages": 1
  }
}
```

### 新增和修改

POST 和 PUT 请求体使用 `Content-Type: application/json`。新增时手填唯一编号。修改时沿用现有社员接口的习惯，PUT 只发送有变动的字段，编号不可修改。省略或传 `null` 表示保留原值，暂不支持清空已有可选字段。DELETE 的 ID 放在路径中。

下文编号和 ID 仅作示例。本地演示已包含 `DK-007`，重复新增会提示编号已存在。测试新增时换一个未使用的编号，测试修改和计划关联时使用列表实际返回的 `id`。

三个模块写入成功都可返回 `{"code":200,"message":"添加成功","data":null}`，按操作调整提示。失败时返回对应的 HTTP 状态码和 JSON，例如 HTTP 409 对应 `{"code":409,"message":"社员编号已存在","data":null}`。参数错误用 400，目标记录不存在用 404，编号重复或业务状态冲突用 409。

#### 社员

`POST /api/members` 请求示例

```json
{"memberNo":"M001","name":"张三","age":35,"joinDate":"2026-12-15"}
```

- `memberNo` 和 `name` 必填，分别最多 30 和 50 个字符。选填的 `age` 为非负整数，`phone` 为 11 位数字字符串，`address` 最多 50 个字符，`joinDate` 格式为 `YYYY-MM-DD`。
- 仅改年龄时向 `PUT /api/members/7` 发送 `{"age":36}`，再用同一 ID 查询详情，姓名应保持不变。提交 `{}` 应收到 HTTP 400。
- `DELETE /api/members/7` 将 `status` 从 1 改为 0。退社记录仍占用原编号，默认列表和详情只查在社人员。

#### 地块

`POST /api/plots` 请求示例

```json
{
  "plotNo":"DK-007", "plotName":"北区 1 号田", "location":"北区主路东侧",
  "areaMu":5, "soilType":"壤土", "remark":"靠近水渠"
}
```

- 必填 `plotNo`、`plotName`、`location`、`areaMu`。前三项长度上限依次为 30、50、225。选填的 `soilType` 最多 50 个字符，`remark` 最多 500 个字符。地块面积和计划面积均以亩为单位，要求大于 0 并且最多两位小数，Java 端使用 `BigDecimal`。
- 列表和详情返回以上字段及 `id`、`status`、`createTime`、`updateTime`。地块默认 `status=1`，删除改成 0。只要仍有关联计划，就应拒绝删除以保留追溯依据。修改面积时也要检查已有计划的最大同时占用面积。

#### 种植计划

先通过 `GET /api/plots` 提供地块选项。假设查到的地块主键是 7，`POST /api/planting-plans` 可以发送以下请求。

```json
{
  "planNo":"JH-001", "plotId":7, "cropName":"番茄", "plannedAreaMu":3,
  "startDate":"2027-03-01", "endDate":"2027-06-30", "remark":"春季种植"
}
```

- 除 `remark` 外上述字段必填。编号和作物名称各最多 50 个字符，备注最多 500 个字符。结束日期不得早于开始日期。列表及详情建议通过关联查询补充 `plotName` 和 `plotNo`，同时返回 `id`、`status`、`createTime`、`updateTime`。
- 状态约定为 0 待种植、1 种植中、2 已完成、3 已取消。新增默认 0，修改可用 `PUT /api/planting-plans/{id}` 发送 `{"status":1}`，可选 0、1、2。DELETE 表示取消，保留记录供查询。已完成和已取消的计划禁止编辑和再次取消。
- **后端应复核每一天的占用面积。** 状态 0 和 1 计入，状态 2 和 3 释放面积，开始和结束当天都算占用。修改时先排除当前计划。以 5 亩的空闲地块为例，种 3 亩可以保存，种 6 亩应拒绝。已经种了 3 亩时，同期再种 2 亩刚好，3 亩则超出。没有重叠的日期可以重复利用土地。

## 后续产销接口

这一组接口串起生产批次、采收入库、库存查询和销售出库。经营概览依赖这里的五个 GET 接口。以下是供后端实现的约定。

- 统一成功码为 `200`，原有产销接口兼容旧成功码 `0`。GET 的 `data` 是数组。POST 和 PATCH 的 JSON 请求成功后，`data` 是新建或更新后的完整对象。
- 错误响应返回与 HTTP 状态一致的 `code`、可直接显示的 `message` 和 `data: null`。参数错误返回 HTTP 400，引用的产品或批次不存在返回 HTTP 404，库存不足或状态冲突返回 HTTP 409。
- 日期使用 `YYYY-MM-DD`。数量和价格在 JSON 中用数字表示，必须大于 0，最多两位小数。后端用 `BigDecimal` 做数量和金额计算。
- 写入接口的 `note` 可以省略。响应中的 `note` 固定为字符串，无备注时返回空字符串。以下示例产品均以 kg 为单位。

### 产销接口一览

| 方法 | 路径 | 用途 | 成功响应中的 `data` |
| --- | --- | --- | --- |
| GET | `/api/products` | 获取产品列表 | `Product[]` |
| GET | `/api/batches` | 获取生产批次 | `ProductionBatch[]` |
| POST | `/api/batches` | 创建生产批次 | `ProductionBatch` |
| PATCH | `/api/batches/{id}/status` | 将采收中的批次标记为完成 | `ProductionBatch` |
| GET | `/api/receipts` | 获取采收入库记录 | `Receipt[]` |
| POST | `/api/receipts` | 登记采收入库 | `Receipt` |
| GET | `/api/inventory` | 获取批次库存 | `InventoryLot[]` |
| GET | `/api/sales` | 获取销售记录 | `Sale[]` |
| POST | `/api/sales` | 登记销售 | `Sale` |

下文展示写入接口的请求体和响应体中的 `data`。GET 列表复用同一对象结构。产品和库存只有查询接口。

### 1. 查询产品

`GET /api/products` 返回产品列表，供创建批次时选择。准备至少一条产品数据即可从真实接口开始联调。

```json
[
  {"id": 1, "name": "番茄", "unit": "kg"}
]
```

### 2. 创建生产批次

`POST /api/batches` 的 JSON 请求体如下。

```json
{
  "productId": 1,
  "plot": "1 号大棚",
  "plantedOn": "2026-10-08",
  "expectedHarvestOn": "2026-11-20",
  "plannedQuantity": 150,
  "note": "秋季第一批"
}
```

成功响应中的 `data` 如下。

```json
{
  "id": 11,
  "batchNo": "B202611230001",
  "productId": 1,
  "productName": "番茄",
  "unit": "kg",
  "plot": "1 号大棚",
  "plantedOn": "2026-10-08",
  "expectedHarvestOn": "2026-11-20",
  "plannedQuantity": 150,
  "receivedQuantity": 0,
  "status": "GROWING",
  "note": "秋季第一批"
}
```

后端根据 `productId` 读取产品信息，生成 `id` 和 `batchNo`。预计采收日期必须等于或晚于种植日期。新批次从 `GROWING` 开始，累计入库量为 0。计划量用于记录预期产量，可售库存按实际入库计算。

### 3. 登记采收入库

`POST /api/receipts` 的 JSON 请求体如下。

```json
{
  "batchId": 11,
  "quantity": 120.5,
  "receivedOn": "2026-11-23",
  "operator": "张三",
  "note": "上午采收"
}
```

成功响应中的 `data` 如下。

```json
{
  "id": 21,
  "receiptNo": "R202611230001",
  "batchId": 11,
  "batchNo": "B202611230001",
  "productId": 1,
  "productName": "番茄",
  "unit": "kg",
  "quantity": 120.5,
  "receivedOn": "2026-11-23",
  "operator": "张三",
  "note": "上午采收"
}
```

同一批次可以分多次入库。入库日期必须等于或晚于种植日期。首次入库成功后，批次自动从 `GROWING` 进入 `HARVESTING`。已完成的批次再次入库，返回 HTTP 409。

### 4. 登记销售并查询库存

`POST /api/sales` 的 JSON 请求体如下。

```json
{
  "batchId": 11,
  "quantity": 20,
  "unitPrice": 4.5,
  "customer": "城南蔬菜店",
  "soldOn": "2026-11-23",
  "note": ""
}
```

成功响应中的 `data` 如下。

```json
{
  "id": 31,
  "saleNo": "S202611230001",
  "batchId": 11,
  "batchNo": "B202611230001",
  "productId": 1,
  "productName": "番茄",
  "unit": "kg",
  "quantity": 20,
  "unitPrice": 4.5,
  "totalAmount": 90,
  "customer": "城南蔬菜店",
  "soldOn": "2026-11-23",
  "note": ""
}
```

后端使用 BigDecimal 计算销售数量与单价的乘积，按 HALF_UP 舍入至两位小数，得到 `totalAmount`。销售数量超过所选批次的可售库存时，返回 HTTP 409。响应示例如下。

```json
{
  "code": 409,
  "message": "库存不足，当前可售 100.5 kg",
  "data": null
}
```

`GET /api/inventory` 返回本例销售完成后的库存。

```json
[
  {
    "batchId": 11,
    "batchNo": "B202611230001",
    "productId": 1,
    "productName": "番茄",
    "unit": "kg",
    "plot": "1 号大棚",
    "receivedQuantity": 120.5,
    "soldQuantity": 20,
    "availableQuantity": 100.5
  }
]
```

库存按批次分行。`receivedQuantity` 和 `soldQuantity` 分别为该批次的累计入库量和累计销售量。`availableQuantity = receivedQuantity - soldQuantity`。有过入库记录的批次售罄后仍保留一行，可售量显示为 0。

### 5. 完成生产批次

`PATCH /api/batches/11/status` 的 JSON 请求体如下。

```json
{"status": "COMPLETED"}
```

`data` 返回完整的 `ProductionBatch`，本例中 `status` 为 `COMPLETED`、`receivedQuantity` 为 `120.5`。状态顺序为 `GROWING → HARVESTING → COMPLETED`。只有 `HARVESTING` 可以手动完成。批次完成后可以继续销售剩余库存。

### 后端落库和事务

可从四张业务表开始，表名可按 Java 项目的命名约定调整。

| 表 | 用途和关联 |
| --- | --- |
| `product` | 产品主数据，保存名称和单位 |
| `production_batch` | 生产批次，`product_id` 关联产品，`batch_no` 唯一 |
| `receipt` | 采收入库流水，`batch_id` 关联批次，`receipt_no` 唯一 |
| `sale` | 销售流水，`batch_id` 关联批次，`sale_no` 唯一 |

一个产品可以有多个批次，一个批次可以有多条入库或销售流水。查询明细时通过批次关联产品。库存可以由两类流水分别按 `batch_id` 聚合后相减。先分别聚合再 JOIN，可避免同一批的多条入库与多条销售相乘造成重复累计。为两个流水表的 `batch_id` 建立索引。数量和金额用 MySQL `DECIMAL` 保存，金额字段的精度足以保存两位小数的数量与两位小数的单价相乘结果。

建议先实现 Controller、Service 和 Mapper 三层。Controller 校验请求并统一响应。Service 负责业务状态和事务。Mapper 提供查询、对批次行加锁及读写操作。销售时的关键步骤都放在同一个事务里。

1. Mapper 按批次主键锁定 `production_batch` 对应行，例如使用 `SELECT ... FOR UPDATE`。
2. 拿到锁后查询累计入库和累计销售，用数据库记录重新计算可售量。
3. 库存足够时写入销售流水并提交事务。库存不足时返回冲突，数据库保留原有库存。

入库和标记完成也按同一批次行加锁。入库流水和首次入库触发的状态变化一并提交。这样两个销售请求同时从 100 kg 库存各买 80 kg 时，后拿到锁的请求会看到只剩 20 kg，并收到库存不足响应。

### 联调验收

1. 后端启动后，从 `GET /api/products` 取到可选产品。切换前端到 `api` 模式。
2. 创建番茄批次。列表应显示生长中，累计入库量为 0。
3. 登记 120.5 kg 入库。刷新批次和库存，应显示采收中和 120.5 kg 可售。
4. 销售 20 kg，单价 4.5。销售额应为 90 元，可售量应降为 100.5 kg。
5. 尝试出售 101 kg。应收到库存不足提示，销售记录和库存数量保持原值。
6. 完成采收批次。再次入库应返回状态冲突，剩余库存仍可销售。售罄后，库存行显示 0。
