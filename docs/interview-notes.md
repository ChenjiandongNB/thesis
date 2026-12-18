# Java 后端面试复习笔记

农业合作社产供销管理系统 · 首次整理于 2026-12-17

**先做[种植计划模拟面试](#种植计划模拟面试)第 16 题。** 先合上答案，用项目里的一个例子讲 30 秒，再展开核对。能换一个例子独立讲清，才记为「能独立回答」。想练习从零写接口时再做[独立练习](#独立练习)。

同一个问题再次卡住时，在末尾追加日期和具体卡点，沿用原题号。项目收尾时，把多次忘记、仍需提示的题放到最前面，已能独立回答的题留作快速自测。

| 从哪里开始 | 题号 | 练习目标 |
| --- | --- | --- |
| [新增和校验](#新增和校验) | 11–12 | 从表结构推导 DTO，讲清为什么判空后可以返回 true |
| [手写 SQL](#手写-sql) | 13–14 | 写出可选筛选条件，区分表里的列名与 VO 属性 |
| [面积占用](#面积占用) | 15 | 用同一块地上的两条计划判断第三条能否保存 |
| [种植计划模拟面试](#种植计划模拟面试) | 16–18 | 讲清面积冲突、修改排除自身、取消时如何区分失败原因 |
| [优先复述](#优先复述) | 01–04 | 说出泛型、静态方法、参数绑定和分页对象的用途 |
| [换例子再讲](#换例子再讲) | 05–07 | 解释索引、外键和 JOIN 的适用条件 |
| [动手验证](#动手验证) | 08–10 | 用请求、SQL 或两个同时到达的操作验证自己的判断 |

## 独立练习

**用 30 分钟写一个新增供应商接口。** 这是纸面练习，在笔记里写即可。项目中尚未实现该接口，无需往数据库建表。

假设接口为 `POST /api/suppliers`。编号、名称必须填写且不能全是空格，电话和地址可以省略。编号不能重复，新增默认启用。表结构如下。

```sql
CREATE TABLE supplier (
    id INT PRIMARY KEY AUTO_INCREMENT,
    supplier_no VARCHAR(30) NOT NULL UNIQUE,
    supplier_name VARCHAR(50) NOT NULL,
    phone VARCHAR(11),
    address VARCHAR(200),
    status TINYINT NOT NULL DEFAULT 1
);
```

1. **前 5 分钟**，写一个合法的 JSON 请求。再写出哪些字段留给数据库生成。
2. **接下来 15 分钟**，先写 DTO 和 Controller，再写 Service、实体和 Mapper 的关键几行。允许用 IDEA 补全。想不起注解名时，先用中文写明它应该检查什么。
3. **最后 10 分钟**，分别用合法请求、全空格名称、重复编号推演请求走到了哪一层。再打开下方答案，标出自己靠提示才补上的步骤。

### 我的第一遍答案

在编辑器中直接替换下方的空位。第二次练习另起一段，保留第一遍的答案以便比较。

```text
日期和用时 ________
请求 JSON ________
DTO 字段和校验 ________
Controller 方法签名 ________
Service 收到请求后依次做什么 ________
实体的表名、主键和 Mapper ________
三个请求各自的 HTTP 状态码与数据库变化 ________
最先卡住的一步 ________
```

<details>
<summary>写完再展开 · 新增接口对照清单</summary>

最小请求可以只传 `{"supplierNo":"GY-001","supplierName":"南田农资"}`。数据库生成主键，插入时省略 `status`，数据库使用默认值 1。

| 层次 | 自查要点 |
| --- | --- |
| DTO | 编号、名称用 `@NotBlank`，再用 `@Size` 限制 30、50 字符。电话、地址分别最多 11、200 字符。`VARCHAR(11)` 只规定最大长度，是否只允许 11 位数字还要看业务要求。 |
| Controller | `@RestController` 与 `@RequestMapping("/api/suppliers")` 放在类上。方法用 `@PostMapping`，参数用 `@Valid @RequestBody SupplierCreateDTO dto`。 |
| Service | `@Service` 类通过构造器接收 Mapper。创建实体，复制允许写入的字段，调用 `insert`，把编号唯一键冲突转换成 HTTP 409。 |
| 实体和 Mapper | 实体对应 `supplier`，主键用 `@TableId(type = IdType.AUTO)`。接口用 `@Mapper` 并继承 `BaseMapper<Supplier>`。 |

按项目现有约定，新增成功返回 200 并增加一行。名称全是空格返回 400，不能调用插入方法。再次提交同一编号返回 409，库里仍只有一行。

对照已有的 [PlotCreateDTO](../backend/src/main/java/com/thesis/agricoop/production/dto/PlotCreateDTO.java)、[PlotController](../backend/src/main/java/com/thesis/agricoop/production/controller/PlotController.java) 和 [PlotService](../backend/src/main/java/com/thesis/agricoop/production/service/PlotService.java)，只重写刚才卡住的那一步。

</details>

## 优先复述

### 01 · 为什么 `Result<T>` 已经有了 T，`success` 还要再写一次？

看 [Result.java](../backend/src/main/java/com/thesis/agricoop/common/Result.java)，试着指出下面哪一个 T 是声明，哪两个是使用。

```java
public static <T> Result<T> success(String message, T data)
```

<details>
<summary>展开核对 · 泛型声明、类型推断和 Void</summary>

`static` 后的 `<T>` 声明这个方法自己的类型参数。`Result<T>` 和 `T data` 都在使用它。类上的 T 属于泛型类，静态方法无法直接引用它。把方法里的三个 T 一起改成 R，含义不变。

`Result<Integer> r = Result.success("查询成功", 123)` 中，编译器根据实参和目标类型推断出 `Integer`。这样同一个方法能封装多种数据，编译器也能检查类型是否匹配。

**追问**　为什么删除接口返回 `Result<Void>`，Service 却写 `void`？Service 没有返回值。Controller 仍返回一个有状态码和消息的对象，`data` 为 `null`。泛型位置需要引用类型，所以写 `Void`。

</details>

### 02 · 为什么能直接调用 `IdValidator.validate(id)`？

<details>
<summary>展开核对 · 静态方法和实例数据</summary>

[IdValidator](../backend/src/main/java/com/thesis/agricoop/common/IdValidator.java) 只检查这次传入的 ID，调用时不需要一个校验器对象。静态方法属于类，没有隐含的 `this`。静态字段由同一个类的实例共享，每次方法调用的参数和局部变量各自独立。

**追问**　两个请求分别传入 7 和 9，会串吗？方法参数各自独立。如果改成把当前 ID 存在一个可变的静态字段中，两个请求就可能互相覆盖。

</details>

### 03 · 同样能得到 Java 对象，为什么接收参数时用的注解不同？

<details>
<summary>展开核对 · 从请求找到参数来源</summary>

对照 [MemberController](../backend/src/main/java/com/thesis/agricoop/production/controller/MemberController.java) 讲三个请求。

| 请求 | Spring 从哪里取值 |
| --- | --- |
| `GET /api/members/7` | `@PathVariable` 取路径模板中 `{id}` 对应的 7 |
| `GET /api/members?name=张三&age=18` | `@ModelAttribute` 将查询参数绑定到 DTO，也能绑定表单字段。单独取一个参数可用 `@RequestParam` |
| `POST /api/members`，请求体为 JSON | `@RequestBody` 读取请求体，按内容类型转换成 DTO |

**追问**　`@Valid` 做什么？触发对已经绑定的对象进行校验。比如查询条件允许省略年龄，新增社员却必须填写姓名。

</details>

### 04 · 页码已经在 DTO 中，为什么还要传 `Page<PlantingPlanVO>`？

假设共有 23 条符合条件的记录，查询第 3 页，每页 10 条，`total` 和 `records.size()` 分别是多少？

<details>
<summary>展开核对 · 分页条件和查询结果</summary>

`PlanQueryDTO` 接收筛选条件和页码。Service 用页码和每页条数构造 `Page`，MyBatis-Plus 分页插件据此处理分页。查询后，`total` 为 23，`records` 只装本页的 3 条记录。

`PlantingPlanVO` 表示每条记录的类型。计划面积 `plannedAreaMu` 和地块总面积 `plotAreaMu` 来自不同的表。XML 的 `resultType` 写一行对应的 VO 类型。

**追问**　自己写 `LIMIT` 怎么算？跳过 `(3 - 1) × 10 = 20` 条。若前端要总条数，手写分页还要处理相同筛选条件下的总数查询。

</details>

## 换例子再讲

### 05 · 为什么 `LIKE 'DK-00%'` 和 `LIKE '%002'` 的查找方式不同？

**今天已经想通的点**　开头未知时，没法只看编号的排序就判断该往哪一个分支走。

假设地块编号按如下顺序排列，先找出两种条件各自命中的编号。

```text
DK-001   DK-002   DK-003   NT-001   NT-002   NT-003
```

<details>
<summary>展开核对 · B+ 树和模糊查询</summary>

第一种匹配前三项，固定前缀让 MySQL 有机会直接定位到连续区间。第二种匹配 `DK-002` 和 `NT-002`，相同后缀可能散落在许多区间。仅凭这个后缀，普通 B+ 树索引通常无法缩小查找范围。

**面试容易说错的地方**　不能断言一定全表扫描。也可能扫描整个索引，或者靠其他条件先缩小范围。最终看 `EXPLAIN`。其中 `range` 表示范围扫描，`index` 表示全索引扫描，`ALL` 表示全表扫描。

**试着这样回答**　“地块编号的 B+ 树索引按编号从左到右排序。查以 DK 开头的编号，可以定位到一段连续范围。查以 002 结尾的编号，匹配项可能分散在各处，光靠后缀通常没法定位范围。具体扫了索引还是整张表，要看执行计划。”

[建表脚本](../backend/src/main/resources/db/migration/V1__create_production_tables.sql) 给 `land_plot.plot_no` 建了唯一索引。下面两句是待验证的练习，未记录实际执行计划。

```sql
EXPLAIN SELECT plot_no FROM land_plot WHERE plot_no LIKE 'DK-00%';
EXPLAIN SELECT plot_no FROM land_plot WHERE plot_no LIKE '%002';
```

**追问**　`LIKE 'DK-%02'` 能先利用哪一段？可以尝试用固定前缀 `DK-` 缩小范围，再检查后缀。

</details>

### 06 · 地块 7 不存在和地块 7 已逻辑删除，外键都能拦住吗？

<details>
<summary>展开核对 · 外键检查与业务校验</summary>

启用外键检查时，如果 `land_plot` 中根本没有 ID 为 7 的行，插入引用它的种植计划会失败。如果地块只是被标为 `status = 0`，这一行还在，外键仍可通过。新增计划时应另行检查地块是否可用。

**追问**　手写 JOIN 会自动过滤已删除地块吗？不能依赖 `@TableLogic` 替自定义 SQL 补条件。先确定是查历史记录还是查可用地块，再决定是否加状态限制。

</details>

### 07 · 查所有地块，包括没有种植计划的地块，哪张表放左边？

<details>
<summary>展开核对 · LEFT JOIN 的保留规则</summary>

`FROM land_plot l LEFT JOIN planting_plan p ON l.id = p.plot_id` 保留每块地。没有计划时，计划字段为 `NULL`。如果一块地有两条匹配的计划，结果会有两行。

**追问**　只显示待种植的计划，同时仍要列出所有地块，`p.status = 0` 放哪？放在 `ON` 中限制右表匹配。直接放进 `WHERE` 会过滤掉没有匹配计划的地块。

</details>

## 动手验证

### 08 · 同样调用社员详情接口，为什么 ID 为 0 和不存在的 999 返回不同状态？

<details>
<summary>展开核对 · 异常从哪里抛出，谁来处理</summary>

ID 为 0 时，`IdValidator.validate` 在查库前抛出 400。999 是正数，可以通过格式校验。假设数据库里查不到这名在社社员，[MemberService](../backend/src/main/java/com/thesis/agricoop/production/service/MemberService.java) 会抛出 404。

**追问**　处理方法里的 `e` 从哪来？异常沿请求调用链向上抛出，Spring MVC 找到匹配的 [全局异常处理方法](../backend/src/main/java/com/thesis/agricoop/exception/GlobalExceptionHandler.java)，把异常对象传给它。处理方法取出状态码和原因，返回 HTTP 状态和错误响应体。

</details>

### 09 · 只改社员年龄，为什么姓名能保留？传空对象又会怎样？

<details>
<summary>展开核对 · 赋值、校验与更新</summary>

复制到新实体只改变内存里的对象。按项目当前的更新策略，`updateById` 跳过值为 `null` 的普通字段。只传年龄，姓名保留。传 `{}` 时 Service 会拒绝这次空更新。

如果把只含年龄的 DTO 直接复制到刚查回的对象上，`BeanUtils.copyProperties` 也会把姓名的 `null` 复制过去。种植计划修改还要计算面积，所以先用原值补齐校验需要的数据，再把 DTO 复制到新实体做部分更新。更新成功后查回详情，Controller 只调用一次 Service，把返回对象交给 `Result.success`。

**追问**　姓名不传和传入三个空格一样吗？不传时字段为 `null`，允许跳过。三个空格是实际传入的字符串，会被更新 DTO 的姓名校验拦住。

</details>

### 10 · 两个请求同时新增同一个地块编号，先查一次能保证不重复吗？

<details>
<summary>展开核对 · 并发写入与唯一约束</summary>

请求 A 和 B 都可能在对方写入前查到编号不存在。若 A 成功写入并提交，B 再写同一编号就会触发唯一约束。[PlotService](../backend/src/main/java/com/thesis/agricoop/production/service/PlotService.java) 捕获 `DuplicateKeyException` 并转为 409。

**追问**　怎样证明处理正确？用两个并发请求提交同一个新编号，核对响应和数据库最终行数。预期一次成功、一次 409、库里只有一条。这里记录的是验收目标，尚未以本笔记中的案例实测。

</details>

## 新增和校验

### 11 · 拿到一张表，怎么判断新增时前端要传什么？

先看[建表脚本中的 planting_plan](../backend/src/main/resources/db/migration/V1__create_production_tables.sql)。写出一个最小请求，再说说哪些规则只看请求就能判断，哪些必须查数据库。

<details>
<summary>展开核对 · 从一条请求推导字段和注解</summary>

```json
{
  "planNo": "JH-001",
  "plotId": 7,
  "cropName": "水稻",
  "plannedAreaMu": 3.50,
  "startDate": "2027-03-01",
  "endDate": "2027-03-10"
}
```

先问谁提供这个值。`id` 自增，创建和修改时间有数据库默认值。`status` 虽然是 `NOT NULL`，但新增时省略该列就会用默认值 0。`remark` 可选。剩下六项由请求提供。

| 请求字段 | 在 [PlanCreateDTO](../backend/src/main/java/com/thesis/agricoop/production/dto/PlanCreateDTO.java) 中怎么判断 |
| --- | --- |
| `planNo`、`cropName` | `@NotBlank` 拒绝缺失、空串和全空白。`@Size(max = 50)` 限制长度。 |
| `plotId` | 页面可以显示地块名称，选中后提交 ID。`@NotNull` 要求填写，`@Positive` 要求大于 0。 |
| `plannedAreaMu` | `BigDecimal` 配合 `@NotNull`、`@Positive` 和 `@Digits(integer = 8, fraction = 2)`。`3.50` 合格，`3.501` 小数位超限。 |
| `startDate`、`endDate` | 两个 `LocalDate` 都加 `@NotNull`，再一起比较日期先后。 |
| `remark` | `@Size(max = 500)` 允许省略，填写后最多 500 个字符。 |

**追问**　传入 `plotId = 7`，注解都通过，能直接插入吗？仍要确认 7 号地块存在、可用，计划日期内每天都有足够的面积。计划编号重复由唯一约束兜底。这些是新增接口后续要实现的业务处理。

</details>

### 12 · 结束日期没传，为什么方法返回 true，整个请求仍然校验失败？

先遮住答案，分别写下「日期顺序检查的结果」和「整个 DTO 的校验结果」。

```java
@AssertTrue(message = "结束日期不能早于开始日期")
public boolean isDateRangeValid() {
    return startDate == null || endDate == null || endDate.compareTo(startDate) >= 0;
}
```

<details>
<summary>展开核对 · 只跟踪一次缺少结束日期的请求</summary>

假设开始日期是 3 月 1 日，结束日期为 `null`，其他字段都合法。

1. `startDate == null` 得到 `false`，继续往右判断。
2. `endDate == null` 得到 `true`。`||` 已经能确定结果，跳过 `compareTo`，避免对空对象调用方法。
3. `@AssertTrue` 只管日期顺序。这一项通过了。`endDate` 上的 `@NotNull` 仍然失败，因此整个 DTO 校验失败。

`@Valid` 触发对象校验。这两条规则没有约定谁先执行，日期方法本身必须能处理空值。

| 开始 | 结束 | 日期顺序检查 | 整个 DTO |
| --- | --- | --- | --- |
| 3 月 1 日 | 没传 | true，跳过比较 | 失败，缺结束日期 |
| 3 月 1 日 | 3 月 1 日 | true，比较结果为 0 | 通过 |
| 3 月 2 日 | 3 月 1 日 | false，结束更早 | 失败，日期倒置 |

**追问**　换成 `startDate != null && endDate != null && endDate.compareTo(startDate) >= 0` 会怎样？也能避免空指针，但缺日期时会让顺序检查一起失败，可能同时出现「日期必填」和「结束日期不能早于开始日期」两条提示。

</details>

## 手写 SQL

### 13 · 只传作物名、状态和面积上限，WHERE 怎么拼？

输入 `cropName=稻`、`status=0`、`maxPlannedAreaMu=5`。先写普通 SQL 的筛选条件，再把每个条件包进 MyBatis 的 `<if>`。如果所有条件都没传，SQL 末尾应该剩下什么？

<details>
<summary>展开核对 · 从固定条件改成可选条件</summary>

把参数代入便于看懂，这次需要的筛选条件是 `WHERE p.crop_name LIKE '%稻%' AND p.status = 0 AND p.planned_area_mu <= 5`。

```xml
<where>
    <if test="queryDTO.cropName != null and queryDTO.cropName.trim() != ''">
        AND p.crop_name LIKE CONCAT('%', #{queryDTO.cropName}, '%')
    </if>
    <if test="queryDTO.status != null">
        AND p.status = #{queryDTO.status}
    </if>
    <if test="queryDTO.maxPlannedAreaMu != null">
        AND p.planned_area_mu &lt;= #{queryDTO.maxPlannedAreaMu}
    </if>
</where>
```

`<where>` 会去掉开头多余的 `AND`。没有条件时，整段 `WHERE` 都不会生成。`status = 0` 是合法的待种植状态，用 `!= null` 能保留它。XML 中的 `&lt;=` 交给数据库时是 `<=`。

**追问**　想查 3 月内开始的计划，该比较哪一列？用 `p.start_date` 分别和 `startDateFrom`、`startDateTo` 比较，包含上下限。只填下限就只拼 `>=`。自己写完再对照 [PlantingPlanMapper.xml](../backend/src/main/resources/mapper/PlantingPlanMapper.xml)。

</details>

### 14 · 计划种了 3.5 亩，地块有 5 亩，怎么让 VO 同时拿到这两个数？

<details>
<summary>展开核对 · 联表和别名</summary>

```sql
SELECT p.id, p.planned_area_mu, l.plot_name, l.area_mu AS plotAreaMu
FROM planting_plan p
JOIN land_plot l ON p.plot_id = l.id
```

| 查询列 | 结果中的属性 | 示例值 |
| --- | --- | --- |
| `p.planned_area_mu` | `plannedAreaMu` | 3.50 |
| `l.plot_name` | `plotName` | 北区一号田 |
| `l.area_mu AS plotAreaMu` | `plotAreaMu` | 5.00 |

去掉最后的别名，`area_mu` 按驼峰规则只能得到 `areaMu`。表别名 `l` 不会自动给属性名加上 `plot`。直接写 `l.plot_area_mu` 会引用一列实际不存在的字段。

**追问**　`resultType` 为什么写 `PlantingPlanVO`？每一行都要包含计划和地块的信息。`Page<PlantingPlanVO>` 再把多行记录、页码和总条数组合起来。分页还应有稳定排序，例如 `ORDER BY p.id DESC`，当前 XML 待补。

</details>

## 面积占用

### 15 · 同一块 5 亩地，3 月 8 日至 15 日最多还能安排几亩？

假设计划 A 在 3 月 1 日至 10 日占 3 亩，计划 B 在 3 月 11 日至 20 日占 2 亩，两条计划都在占用面积。起止日都算在内。先算一遍，再把 B 的开始日期提前到 3 月 10 日重算。

<details>
<summary>展开核对 · 先按日期分段，再找剩余面积最少的那一天</summary>

| 新计划覆盖的日期 | 已有计划 | 已占 | 剩余 |
| --- | --- | --- | --- |
| 3 月 8 日至 10 日 | A | 3 亩 | 2 亩 |
| 3 月 11 日至 15 日 | B | 2 亩 | 3 亩 |

新计划每天都要有足够的地可用，所以最多安排 **2 亩**。直接把两条计划加起来会误判为剩余 0 亩，因为原来的 A 和 B 没有一天同时占地。

把 B 提前一天后，3 月 10 日两条计划合计占用 5 亩，新计划当天连 0.01 亩也放不下。

**追问**　如果 B 已取消呢？按项目约定，待种植和种植中占用面积，已完成和已取消释放面积。只剩 A 占用，最多还能安排 2 亩。

按日计算已写在 [PlantingPlanService.java](../backend/src/main/java/com/thesis/agricoop/production/service/PlantingPlanService.java) 的 `calculateMaxArea()` 中。模拟检查覆盖了错期和首尾同日的例子，真实数据库并发提交仍待验证。

</details>

## 种植计划模拟面试

一次只答一题。先用自己的话说，再由面试官指出哪一步讲清了、哪一步还缺依据，最后换一个条件追问。卡住时先在纸上写出日期、已有占用和本次申请三个数。

### 16 · 新增种植计划时，你怎么发现和已有计划的面积冲突？

一块地有 5 亩。A 在 5 月 1 日到 5 日用 3 亩，B 在 6 日到 10 日用 4 亩。现在有人申请 4 日到 7 日每天用 1 亩。请从收到申请讲到决定能否保存。

<details>
<summary>讲完再展开 · 沿着一笔申请看变量怎么变</summary>

我先查地块总面积，再一次查出同一地块日期相交的待种植或种植中计划，并带上逾期仍在种植的计划。然后逐日累计，每天只算当天实际应计入的计划。申请期间每天都要放得下，所以用地块总面积减去单日最大占用。

| 日期 | 当天算谁 | 当天占用 currentArea | 到这天为止的最大占用 currentMaxArea |
| --- | --- | --- | --- |
| 5 月 4 日 | A | 3 | 3 |
| 5 月 5 日 | A | 3 | 3 |
| 5 月 6 日 | B | 4 | 4 |
| 5 月 7 日 | B | 4 | 4 |

换一天，`currentArea` 从零开始。跨天要记得之前最挤的那天，所以 `currentMaxArea` 留在循环外。最后 `availableArea = 5 - 4 = 1`。申请 1 亩刚好能放下，1.01 亩会被拒绝。逾期仍在种植的计划从自身开始日算起，完成或取消后释放面积。

**换个条件**　如果 B 提前到 5 日开始，哪一天会出问题？已有计划本身是否已经超额？

**方案边界**　两个不同编号的请求可能同时读到相同的剩余面积。编号唯一约束只能防编号重复。当前代码尚未验证并发下不会超额。

</details>

### 17 · 把一条计划从 3 亩改为 4 亩，为什么查询时要排除它自己？

<details>
<summary>讲完再展开 · 先分清数据库里和请求里的两个数</summary>

5 亩地上还有另一条同期计划占 1 亩。校验时还没调用 `updateById`，数据库里的旧计划仍占 3 亩。若连自己一起算，就只剩 1 亩，误把这次申请的 4 亩判成超额。修改时传入当前计划 ID，查询只算其他计划，剩下 4 亩正好够用。新增时没有旧记录，`excludePlanId` 传 `null`。

**换个条件**　如果只把结束日延长三天，新的地块 ID、面积和开始日分别从哪里取？还需要排除自己吗？

</details>

### 18 · 取消种植计划时，为什么只有更新行数为零才补查？

<details>
<summary>讲完再展开 · 用两个 ID 走一遍取消逻辑</summary>

`cancelPlan` 只把指定 ID 且状态为 0 或 1 的计划改成 3。更新一行就成功。不存在的 99999 和已经完成的 7 都可能返回零行，所以零行时再按 ID 查一次。查不到报 404，查到但状态不允许取消报 409。条件没匹配到是正常的 SQL 执行结果，靠 `catch` 无法区分。

**换个条件**　两个人先后取消同一条待种植计划，第二个人会执行几条 SQL，得到什么提示？

</details>

## 复习记录

| 日期 | 题号 | 表现 | 下次复习 |
| --- | --- | --- | --- |
| 2026-12-17 | 01–04 | 对声明位置、参数来源和分页对象用途有过多次追问 | 不看代码讲一遍，再举一个不同的例子 |
| 2026-12-17 | 05 | 能解释开头未知时难以选择分支，曾将其推断为一定全表扫描 | 解释扫描整个索引和扫描整张表的区别 |
| 2026-12-17 | 06–07 | 已说出先有地块才能建计划，问过哪张表放左边 | 分别以「列出所有地块」和「列出所有计划」为目标选择左表，说明原因 |
| 2026-12-17 | 08–10 | 讨论过异常对象、空字段和重复提交 | 先写出预期结果，实测后再补证据 |
| 2026-12-17 | 11–12 | 能说出判空为了防止报错，仍需独立解释单项通过和整体失败 | 换成缺少开始日期，逐步写出结果 |
| 2026-12-17 | 13–14 | 写过联表筛选，追问过动态 WHERE、范围和列别名 | 不看 XML，独立写一次只传上限的查询 |
| 2026-12-17 | 15 | 已想到要校验地块剩余面积，按天计算还没实测 | 独立画出两段日期，重算边界重合的那一天 |
| 2026-12-18 | 09、17 | 已说出复制空值和更新时跳过空值的区别，曾混淆原计划和待写入的数据 | 只改结束日，独立讲一遍如何校验和返回详情 |
| 2026-12-18 | 15–16 | 已写出逐日累加和最大值更新，变量多时容易混淆每天和整个周期的值 | 先不看表复述，再换一个日期检查结果 |
| 2026-12-18 | 18 | 问过 ID 不存在能否用 try/catch 判断 | 分别走一次取消成功、不存在、已完成的流程 |

### 下次自己填

每次复制一行，记下最先想不起来的地方。能独立讲出来、能自己写出来、用真实数据验证过，分别记录。

| 日期 | 练习或题号 | 第一遍怎么答的 | 看了什么提示 | 换个例子能否独立完成 | 验证结果或下次目标 |
| --- | --- | --- | --- | --- | --- |
| ____ | ____ | ____ | ____ | ____ | ____ |
