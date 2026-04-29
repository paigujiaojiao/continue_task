# 小程序打卡与积分商城系统（后端）

基于 `Spring Boot 3.x + MyBatis-Plus + MySQL 8 + JWT` 的后端实现，支持：
- 打卡任务、审核加分、连续打卡重置
- 积分商城兑换（行锁防超卖）
- 抽奖、发货、确认收货全流程
- 阿里云 OSS 直传签名（小程序 `wx.uploadFile`）

---

## 1. 快速启动

1) 创建数据库并导入初始化脚本：
- 执行 `sql/init.sql`

2) 修改配置：
- `src/main/resources/application.yml`（JWT、MySQL、微信小程序 `wx.miniapp.app-id` / `app-secret`、OSS 等）

3) 启动：
- `mvn spring-boot:run`

---

## 2. OSS 配置与使用攻略

### 2.1 配置项

在 `application.yml` 中配置：

```yml
oss:
  endpoint: "oss-cn-hangzhou.aliyuncs.com"
  bucket: "checkin-images"
  cdn-domain: "https://cdn.example.com"
  access-key-id: "你的AK"
  access-key-secret: "你的SK"
  security-token: ""
  object-prefix: "uploads/"
  thumbnail-width: 200
```

字段说明：
- `endpoint`: OSS 地域域名（不带 bucket）
- `bucket`: bucket 名称
- `cdn-domain`: 对外访问域名（推荐 CDN）
- `access-key-id/access-key-secret`: 用于生成 policy/signature
- `security-token`: 可选；若使用临时凭证可填
- `object-prefix`: 上传目录前缀
- `thumbnail-width`: 列表缩略图宽度（默认 200）

### 2.2 直传流程（后端签名，前端直传）

1) 前端调用后端：
- `GET /api/mp/oss/policy?fileName=xxx.jpg`（需小程序用户 JWT）

2) 后端返回：
- `uploadUrl`
- `key`（相对路径，建议直接写入数据库 `image_url`）
- `formData`（含 `policy/signature/OSSAccessKeyId/key` 等）

3) 小程序用 `wx.uploadFile` 直传到 OSS（不走后端中转）。

### 2.3 URL 存储与显示策略

- 数据库存 `image_url`：**只存相对路径**，例如 `uploads/2026/04/abc.jpg`
- 返回给前端时由 Service 层统一拼接：
  - 完整 URL：`cdn-domain + "/" + image_url`
  - 列表缩略图：追加 `?x-oss-process=image/resize,w_200`

---

## 3. 鉴权说明

### 3.1 路由划分

| 前缀 | 说明 |
|------|------|
| `/api/mp/**` | 微信小程序用户端（需 `role=USER` 的 JWT） |
| `/api/admin/**` | 管理后台（需 `role=ADMIN` 的 JWT） |

公开接口（无需登录）：

- `POST /api/mp/auth/login`：小程序 `wx.login` 的 `code` 换 JWT，首次访问自动写入 `user` 表
- `POST /api/admin/auth/login`：管理员账号密码换 JWT

其余接口默认需要 JWT。请求头：`Authorization: Bearer <token>`

JWT 载荷至少包含：`uid`、`role`（`USER` 或 `ADMIN`），以及可选的 `iss`（与 `jwt.issuer` 一致）。

### 3.2 默认管理员账号

初始化脚本会插入默认管理员（若不存在）：用户名 `admin`，密码 `Admin@123`。**生产环境请立即修改密码或禁用该账号。**

### 3.3 微信小程序配置

在 `application.yml` 或环境变量中配置：

- `WX_MINIAPP_APP_ID` / `wx.miniapp.app-id`
- `WX_MINIAPP_APP_SECRET` / `wx.miniapp.app-secret`

---

## 4. 接口调用示例

> 示例使用 `curl`；你的网关前缀可自行替换。以下 `<user-token>` 为 `POST /api/mp/auth/login` 返回的 `accessToken`，`<admin-token>` 为 `POST /api/admin/auth/login` 返回。

### 4.0 登录（示例）

小程序：

```bash
curl -X POST "http://localhost:8080/api/mp/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"code":"wx.login 返回的 code"}'
```

管理端：

```bash
curl -X POST "http://localhost:8080/api/admin/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}'
```

### 4.1 获取 OSS 直传签名

```bash
curl -X GET "http://localhost:8080/api/mp/oss/policy?fileName=checkin.jpg" \
  -H "Authorization: Bearer <token>"
```

示例响应（简化）：

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "uploadUrl": "https://checkin-images.oss-cn-hangzhou.aliyuncs.com",
    "key": "uploads/2026/04/8f4d....jpg",
    "policy": "xxx",
    "signature": "xxx",
    "ossAccessKeyId": "LTAI...",
    "securityToken": "",
    "expiresInSeconds": 300,
    "formData": {
      "key": "uploads/2026/04/8f4d....jpg",
      "policy": "xxx",
      "OSSAccessKeyId": "LTAI...",
      "signature": "xxx",
      "success_action_status": "200"
    }
  }
}
```

### 4.2 小程序 `wx.uploadFile` 示例（核心）

```javascript
// 1) 先向后端拿签名
const policyRes = await request({
  url: '/api/mp/oss/policy',
  method: 'GET',
  data: { fileName: 'checkin.jpg' }
})

const oss = policyRes.data

// 2) 直接上传到 OSS
await new Promise((resolve, reject) => {
  wx.uploadFile({
    url: oss.uploadUrl,
    filePath: localFilePath,          // 选择的本地图片路径
    name: 'file',                     // OSS 表单上传固定字段名
    formData: oss.formData,           // 关键：policy/signature/key 等全部透传
    success: (res) => {
      if (res.statusCode === 200) resolve()
      else reject(new Error('upload failed: ' + res.statusCode))
    },
    fail: reject
  })
})

// 3) 上传成功后把 oss.key 保存到业务表 image_url
// 例如调用 /api/mp/checkin/submit 时传 imageUrl = oss.key
```

### 4.3 提交打卡

```bash
curl -X POST "http://localhost:8080/api/mp/checkin/submit" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "taskId": 1,
    "imageUrl": "uploads/2026/04/8f4d....jpg",
    "content": "今日打卡"
  }'
```

### 4.4 管理员审核

```bash
curl -X POST "http://localhost:8080/api/admin/checkin/audit" \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "recordId": 1001,
    "status": 1,
    "rejectReason": ""
  }'
```

### 4.4.1 管理端：发布/编辑打卡任务（含 `prizeGoodsIds` 数组）

`POST /api/admin/tasks`

创建/编辑任务请求体示例（创建时不传 `id`）。`prizeGoodsIds` 为可选数组，可绑定多个礼品，顺序保留；空数组表示不绑定。
```bash
curl -X POST "http://localhost:8080/api/admin/tasks" \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "每日打卡任务",
    "image": "uploads/tasks/task1.jpg",
    "content": "完成今天的打卡",
    "rules": "按要求提交图片与文案",
    "endTime": "2026-04-10T12:00:00",
    "status": 1,
    "pointsReward": 20,
    "prizeGoodsIds": [1, 2]
  }'
```

### 4.5 积分兑换

```bash
curl -X POST "http://localhost:8080/api/mp/goods/exchange" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"goodsId": 1}'
```

### 4.6 填写地址 / 发货 / 确认收货

填写地址（`0 -> 1`）：
```bash
curl -X POST "http://localhost:8080/api/mp/order/update-address" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 2001,
    "receiverName": "张三",
    "receiverPhone": "13800000000",
    "receiverAddress": "杭州市西湖区xx路"
  }'
```

管理员发货（`1 -> 2`）：
```bash
curl -X POST "http://localhost:8080/api/admin/orders/delivery" \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 2001,
    "trackingNumber": "SF1234567890"
  }'
```

用户确认收货（`2 -> 3`）：
```bash
curl -X POST "http://localhost:8080/api/mp/order/confirm-received" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 2001
  }'
```

### 4.7 礼品返图（动态广场）

订单必须已完成（`order.status=3`）才能发布返图。

返图入口校验：
```bash
curl -X GET "http://localhost:8080/api/mp/return/entry?orderId=2001" \
  -H "Authorization: Bearer <token>"
```

发布返图（新增/覆盖同一订单的返图动态）：
```bash
curl -X POST "http://localhost:8080/api/mp/return/submit" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 2001,
    "goodsId": 1,
    "imageUrl": "uploads/2026/04/xx.jpg",
    "content": "收到礼品啦，感谢！"
  }'
```

动态广场列表：
```bash
curl -X GET "http://localhost:8080/api/mp/return/list?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer <token>"
```

点赞/取消点赞：
```bash
curl -X POST "http://localhost:8080/api/mp/return/like" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "postId": 3001,
    "action": 1
  }'
```

### 4.8 管理端：选择中奖用户并分配礼品（下单写入 goodsId）

创建/编辑打卡任务时可传 `prizeGoodsIds`（数组）绑定多个候选礼品。

当任务结束后，抽奖接口 `POST /api/admin/tasks/{id}/draw` 支持：
- `winnerUserId`：指定中奖用户（可选；不传则随机从通过记录抽取）
- `goodsId`：指定给该中奖用户分配的礼品（可选；须为任务已绑定的礼品 id；不传则从绑定列表中随机一件）

示例（给中奖用户 2 分配礼品 3）：
```bash
curl -X POST "http://localhost:8080/api/admin/tasks/1/draw" \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "winnerUserId": 2,
    "goodsId": 3
  }'
```

> 返回的中奖订单 `order.goods_id` 会被正确写入，供后续返图功能关联礼品。

---

## 5. 状态枚举（当前实现）

`checkin_record.status`:
- `0=待审核`
- `1=通过`
- `2=驳回`

`order.type`:
- `0=兑换`
- `1=中奖`

`order.status`:
- `0=待填写发货地址`
- `1=待发货`
- `2=已发货`
- `3=已完成`

"# code-stroy" 
"# code-stroy" 
