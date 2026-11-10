# 社区健康管理系统API接口文档

## 1. 用户认证与管理接口

### 1.1 用户注册
- **接口地址**：`POST /user/register`
- **功能描述**：新用户注册
- **请求参数**：
  ```json
  {
    "username": "用户名",
    "password": "密码",
    "phone": "手机号",
    "idCard": "身份证号"
  }
  ```
- **响应参数**：
  - 成功：`"registered_pending"`（注册成功，等待审核）
  - 失败：错误信息字符串
- **权限要求**：无需登录

### 1.2 发送验证码
- **接口地址**：`POST /user/send-verification-code`
- **功能描述**：发送手机验证码
- **请求参数**：
  - `phone`：手机号（请求参数）
- **响应参数**：
  - 成功：`"验证码已发送"`
  - 失败：`"手机号格式不正确"`

### 1.3 验证验证码
- **接口地址**：`POST /user/verify-code`
- **功能描述**：验证手机验证码
- **请求参数**：
  - `phone`：手机号（请求参数）
  - `code`：验证码（请求参数）
- **响应参数**：
  - 成功：`"验证成功"`
  - 失败：`"验证码错误或已过期"`

### 1.4 忘记密码/重置密码
- **接口地址**：`POST /user/reset-password`
- **功能描述**：通过用户名、手机号和身份证号验证身份并重置密码
- **请求参数**：
  ```json
  {
    "username": "用户名",
    "phone": "手机号",
    "idCard": "身份证号",
    "newPassword": "新密码"
  }
  ```
- **响应参数**：
  - 成功：`"密码重置成功"`
  - 失败：错误信息字符串（如：`"用户不存在"`、`"手机号不匹配"`、`"身份证号不匹配"`）
- **权限要求**：无需登录

### 1.5 用户登录
- **接口地址**：`POST /user/login`
- **功能描述**：用户登录
- **请求参数**：
  ```json
  {
    "username": "用户名/手机号/身份证号",
    "password": "密码"
  }
  ```
- **响应参数**：
  ```json
  {
    "token": "JWT令牌",
    "role": "用户角色"
  }
  ```
- **错误响应**：
  - 401: `"invalid credentials"`（凭据无效）
  - 403: `"account_not_active"`（账户未激活）

### 1.6 管理员审批用户
- **接口地址**：`POST /user/approve/{id}`
- **功能描述**：管理员审批用户（激活账户）
- **路径参数**：
  - `id`：用户ID
- **响应参数**：`"activated"`（激活成功）
- **权限要求**：管理员及以上权限

### 1.7 管理员停用用户
- **接口地址**：`POST /user/deactivate/{id}`
- **功能描述**：管理员停用用户
- **路径参数**：
  - `id`：用户ID
- **响应参数**：`"deactivated"`（停用成功）
- **权限要求**：管理员及以上权限

### 1.8 获取所有用户
- **接口地址**：`GET /user/users`
- **功能描述**：获取所有用户信息
- **响应参数**：用户对象数组
- **权限要求**：管理员及以上权限

### 1.9 创建管理员
- **接口地址**：`POST /user/create-admin`
- **功能描述**：超级管理员创建管理员账户
- **请求参数**：
  ```json
  {
    "username": "用户名",
    "password": "密码",
    "role": "角色(ROLE_ADMIN或ROLE_SUPER_ADMIN)",
    "phone": "手机号",
    "idCard": "身份证号"
  }
  ```
- **响应参数**：
  - 成功：`"管理员创建成功"`
  - 失败：错误信息字符串
- **权限要求**：超级管理员权限

### 1.10 管理员创建用户
- **接口地址**：`POST /admin/create`
- **功能描述**：管理员创建用户
- **请求参数**：
  ```json
  {
    "username": "用户名",
    "password": "密码",
    "phone": "手机号",
    "idCard": "身份证号",
    "role": "角色"
  }
  ```
- **响应参数**：创建的用户对象
- **权限要求**：管理员及以上权限

### 1.11 禁用用户
- **接口地址**：`POST /admin/{id}/disable`
- **功能描述**：禁用指定用户
- **路径参数**：
  - `id`：用户ID
- **响应参数**：`"disabled"`（禁用成功）
- **权限要求**：管理员及以上权限

### 1.12 启用用户
- **接口地址**：`POST /admin/{id}/enable`
- **功能描述**：启用指定用户
- **路径参数**：
  - `id`：用户ID
- **响应参数**：`"enabled"`（启用成功）
- **权限要求**：管理员及以上权限

### 1.13 更新用户角色
- **接口地址**：`PUT /admin/{id}/role`
- **功能描述**：更新用户角色
- **路径参数**：
  - `id`：用户ID
- **请求参数**：
  ```json
  {
    "role": "新角色"
  }
  ```
- **响应参数**：更新后的用户对象
- **权限要求**：管理员及以上权限

### 1.14 获取当前用户信息
- **接口地址**：`GET /admin/whoami`
- **功能描述**：获取当前认证用户信息
- **响应参数**：认证对象
- **权限要求**：已登录用户

### 1.15 更新个人资料
- **接口地址**：`PUT /admin/profile`
- **功能描述**：用户更新自己的个人资料
- **请求参数**：
  ```json
  {
    "realName": "真实姓名",
    "phone": "手机号",
    "idCard": "身份证号",
    "address": "地址"
  }
  ```
- **响应参数**：更新后的用户对象
- **权限要求**：已登录用户（管理员及以上权限）

## 2. 居民信息管理接口

### 2.1 添加居民
- **接口地址**：`POST /resident/add`
- **功能描述**：添加居民信息
- **请求参数**：
  ```json
  {
    "name": "姓名",
    "gender": "性别",
    "age": "年龄",
    "idCard": "身份证号",
    "phone": "电话",
    "address": "地址",
    "pastHistory": "既往病史",
    "allergyHistory": "过敏史"
  }
  ```
- **响应参数**：创建的居民对象

### 2.2 搜索居民
- **接口地址**：`GET /resident/search`
- **功能描述**：按条件搜索居民
- **请求参数**（可选）：
  - `name`：姓名
  - `idCard`：身份证号
  - `address`：地址
- **响应参数**：居民对象数组

### 2.3 更新居民信息
- **接口地址**：`PUT /resident/{id}/update`
- **功能描述**：更新居民信息（部分字段需审批）
- **路径参数**：
  - `id`：居民ID
- **请求参数**：
  ```json
  {
    "name": "姓名",
    "gender": "性别",
    "age": "年龄",
    "idCard": "身份证号",
    "phone": "电话",
    "address": "地址",
    "pastHistory": "既往病史",
    "allergyHistory": "过敏史"
  }
  ```
- **响应参数**：
  ```json
  {
    "message": "update_processed",
    "resident": 更新后的居民对象
  }
  ```

### 2.4 获取居民历史记录
- **接口地址**：`GET /resident/{id}/history`
- **功能描述**：获取居民的历史变更记录
- **路径参数**：
  - `id`：居民ID
- **响应参数**：
  ```json
  {
    "resident": 居民对象,
    "history": 历史记录数组
  }
  ```

### 2.5 上传证明文件
- **接口地址**：`POST /resident/{id}/upload-proof`
- **功能描述**：为居民上传证明文件
- **路径参数**：
  - `id`：居民ID
- **请求参数**：
  - `file`：文件（表单数据）
- **响应参数**：
  ```json
  {
    "message": "uploaded",
    "document": 上传的文件对象
  }
  ```

### 2.6 审批居民历史记录
- **接口地址**：`POST /resident/history/{historyId}/approve`
- **功能描述**：审批居民信息变更历史
- **路径参数**：
  - `historyId`：历史记录ID
- **响应参数**：`"approved"`（审批成功）
- **权限要求**：管理员及以上权限

### 2.7 更新居民状态
- **接口地址**：`PUT /resident/{id}/status`
- **功能描述**：更新居民健康状态
- **路径参数**：
  - `id`：居民ID
- **请求参数**：
  ```json
  {
    "status": "状态(NORMAL/ABNORMAL/CRITICAL/FROZEN/CANCELLED)",
    "reason": "状态原因"
  }
  ```
- **响应参数**：更新后的居民对象

### 2.8 按状态搜索居民
- **接口地址**：`GET /admin/health/residents`
- **功能描述**：按状态搜索居民
- **请求参数**（可选）：
  - `status`：居民状态
- **响应参数**：居民对象数组
- **权限要求**：管理员及以上权限

### 2.9 冻结居民档案
- **接口地址**：`PUT /admin/health/resident/{id}/freeze`
- **功能描述**：冻结居民档案
- **路径参数**：
  - `id`：居民ID
- **请求参数**（可选）：
  - `reason`：冻结原因
- **响应参数**：更新后的居民对象
- **权限要求**：管理员及以上权限

### 2.10 注销居民档案
- **接口地址**：`PUT /admin/health/resident/{id}/cancel`
- **功能描述**：注销居民档案
- **路径参数**：
  - `id`：居民ID
- **请求参数**（可选）：
  - `reason`：注销原因
- **响应参数**：更新后的居民对象
- **权限要求**：管理员及以上权限

### 2.11 激活居民档案
- **接口地址**：`PUT /admin/health/resident/{id}/activate`
- **功能描述**：激活居民档案
- **路径参数**：
  - `id`：居民ID
- **请求参数**（可选）：
  - `reason`：激活原因
- **响应参数**：更新后的居民对象
- **权限要求**：管理员及以上权限

## 3. 健康报告接口

### 3.1 生成健康报告
- **接口地址**：`POST /health-report/generate`
- **功能描述**：生成健康报告
- **请求参数**：
  ```json
  {
    "residentId": "居民ID",
    "title": "报告标题",
    "content": "报告内容",
    "reportType": "报告类型(GENERAL/ANNUAL/SPECIAL等)"
  }
  ```
- **响应参数**：创建的健康报告对象

### 3.2 获取健康报告
- **接口地址**：`GET /health-report/{id}`
- **功能描述**：获取指定健康报告
- **路径参数**：
  - `id`：报告ID
- **响应参数**：健康报告对象

### 3.3 归档健康报告
- **接口地址**：`POST /health-report/{id}/archive`
- **功能描述**：归档健康报告
- **路径参数**：
  - `id`：报告ID
- **响应参数**：更新后的健康报告对象

### 3.4 标记报告已查看
- **接口地址**：`POST /health-report/{id}/mark-viewed`
- **功能描述**：标记健康报告为已查看
- **路径参数**：
  - `id`：报告ID
- **响应参数**：更新后的健康报告对象

### 3.5 获取居民的健康报告
- **接口地址**：`GET /health-report/resident/{residentId}`
- **功能描述**：获取指定居民的所有健康报告
- **路径参数**：
  - `residentId`：居民ID
- **响应参数**：健康报告对象数组

### 3.6 按类型获取居民的健康报告
- **接口地址**：`GET /health-report/resident/{residentId}/type/{reportType}`
- **功能描述**：按类型获取指定居民的健康报告
- **路径参数**：
  - `residentId`：居民ID
  - `reportType`：报告类型
- **响应参数**：健康报告对象数组

## 4. 健康通知接口

### 4.1 创建健康通知
- **接口地址**：`POST /health-notification/create`
- **功能描述**：创建健康通知
- **请求参数**：
  ```json
  {
    "title": "通知标题",
    "content": "通知内容",
    "eventTime": "事件时间(ISO 8601格式)",
    "location": "地点",
    "targetAudience": "目标受众"
  }
  ```
- **响应参数**：创建的健康通知对象

### 4.2 获取健康通知
- **接口地址**：`GET /health-notification/{id}`
- **功能描述**：获取指定健康通知
- **路径参数**：
  - `id`：通知ID
- **响应参数**：健康通知对象

### 4.3 更新健康通知
- **接口地址**：`PUT /health-notification/{id}`
- **功能描述**：更新健康通知
- **路径参数**：
  - `id`：通知ID
- **请求参数**：
  ```json
  {
    "title": "通知标题",
    "content": "通知内容",
    "eventTime": "事件时间(ISO 8601格式)",
    "location": "地点",
    "targetAudience": "目标受众"
  }
  ```
- **响应参数**：更新后的健康通知对象

### 4.4 撤销健康通知
- **接口地址**：`POST /health-notification/{id}/revoke`
- **功能描述**：撤销健康通知
- **路径参数**：
  - `id`：通知ID
- **响应参数**：更新后的健康通知对象

### 4.5 置顶/取消置顶健康通知
- **接口地址**：`POST /health-notification/{id}/toggle-top`
- **功能描述**：置顶或取消置顶健康通知
- **路径参数**：
  - `id`：通知ID
- **请求参数**：
  - `isTop`：是否置顶（请求参数）
- **响应参数**：更新后的健康通知对象

### 4.6 获取所有健康通知
- **接口地址**：`GET /health-notification/all`
- **功能描述**：获取所有健康通知
- **响应参数**：健康通知对象数组

### 4.7 获取有效健康通知
- **接口地址**：`GET /health-notification/active`
- **功能描述**：获取所有有效（未撤销）的健康通知
- **响应参数**：健康通知对象数组

### 4.8 获取置顶健康通知
- **接口地址**：`GET /health-notification/top`
- **功能描述**：获取所有置顶的健康通知
- **响应参数**：健康通知对象数组

## 5. 统计功能接口

### 5.1 获取总体统计信息
- **接口地址**：`GET /health-data/statistics`
- **功能描述**：获取健康数据总体统计信息
- **响应参数**：统计信息对象

### 5.2 获取居民状态统计
- **接口地址**：`GET /health-data/resident-status`
- **功能描述**：获取居民状态统计信息
- **响应参数**：居民状态统计信息对象

### 5.3 获取报告类型统计
- **接口地址**：`GET /health-data/report-type`
- **功能描述**：获取报告类型统计信息
- **响应参数**：报告类型统计信息对象

## 6. 高级健康统计接口

### 6.1 按年龄组获取健康统计
- **接口地址**：`GET /advanced-health-stats/stats-by-age-group`
- **功能描述**：按年龄组获取健康统计数据
- **请求参数**：
  - `ageGroup`：年龄组
- **响应参数**：健康统计数据对象

### 6.2 按问题类型获取健康统计
- **接口地址**：`GET /advanced-health-stats/stats-by-issue-type`
- **功能描述**：按问题类型获取健康统计数据
- **请求参数**：
  - `issueType`：问题类型
- **响应参数**：健康统计数据对象

### 6.3 按日期范围获取健康统计
- **接口地址**：`GET /advanced-health-stats/stats-by-date-range`
- **功能描述**：按日期范围获取健康统计数据
- **请求参数**：
  - `startDate`：开始日期
  - `endDate`：结束日期
- **响应参数**：健康统计数据对象

### 6.4 获取健康归档统计
- **接口地址**：`GET /advanced-health-stats/archive-stats`
- **功能描述**：获取健康归档统计数据
- **响应参数**：健康归档统计数据对象

### 6.5 获取健康通知覆盖统计
- **接口地址**：`GET /advanced-health-stats/notification-reach-stats`
- **功能描述**：获取健康通知覆盖统计数据
- **响应参数**：健康通知覆盖统计数据对象

### 6.6 获取既往病史分布统计
- **接口地址**：`GET /advanced-health-stats/past-history-distribution`
- **功能描述**：获取既往病史分布统计数据
- **响应参数**：既往病史分布统计数据对象

### 6.7 获取异常指标占比统计
- **接口地址**：`GET /advanced-health-stats/abnormal-indicator-stats`
- **功能描述**：获取异常指标占比统计数据
- **响应参数**：异常指标占比统计数据对象

### 6.8 生成社区健康档案建立汇总表
- **接口地址**：`GET /advanced-health-stats/community-health-profile-summary`
- **功能描述**：生成社区健康档案建立汇总表
- **响应参数**：社区健康档案建立汇总数据对象

### 6.9 生成各网格居民健康状况统计表
- **接口地址**：`GET /advanced-health-stats/grid-health-status-stats`
- **功能描述**：生成各网格居民健康状况统计数据表
- **响应参数**：网格居民健康状况统计数据对象

### 6.10 生成健康报告生成与查看情况统计表
- **接口地址**：`GET /advanced-health-stats/report-generation-view-stats`
- **功能描述**：生成健康报告生成与查看情况统计数据表
- **响应参数**：健康报告生成与查看情况统计数据对象

### 6.11 生成重点健康问题分布与管控效果对比分析表
- **接口地址**：`GET /advanced-health-stats/key-health-issue-analysis`
- **功能描述**：生成重点健康问题分布与管控效果对比分析数据
- **响应参数**：重点健康问题分析数据对象

### 6.12 获取居民健康报告列表
- **接口地址**：`GET /advanced-health-stats/resident/{residentId}/health-reports`
- **功能描述**：获取指定居民的健康报告列表
- **路径参数**：
  - `residentId`：居民ID
- **响应参数**：居民健康报告列表数组

### 6.13 获取居民历史健康信息
- **接口地址**：`GET /advanced-health-stats/resident/{residentId}/historical-info`
- **功能描述**：获取指定居民的历史健康信息
- **路径参数**：
  - `residentId`：居民ID
- **响应参数**：居民历史健康信息对象

### 6.14 获取居民疫苗接种记录
- **接口地址**：`GET /advanced-health-stats/resident/{residentId}/vaccination-records`
- **功能描述**：获取指定居民的疫苗接种记录
- **路径参数**：
  - `residentId`：居民ID
- **响应参数**：居民疫苗接种记录数组

## 7. 健康数据归档接口

### 7.1 归档健康数据
- **接口地址**：`POST /health-data-archive/archive`
- **功能描述**：归档健康数据
- **请求参数**：
  ```json
  {
    "tableName": "表名",
    "recordId": "记录ID",
    "reason": "归档原因",
    "originalData": "原始数据(JSON格式)"
  }
  ```
- **响应参数**：创建的健康数据归档对象

### 7.2 拒绝健康数据
- **接口地址**：`POST /health-data-archive/reject`
- **功能描述**：拒绝健康数据
- **请求参数**：
  ```json
  {
    "tableName": "表名",
    "recordId": "记录ID",
    "reason": "拒绝原因",
    "originalData": "原始数据(JSON格式)"
  }
  ```
- **响应参数**：创建的健康数据归档对象

### 7.3 按表名获取归档数据
- **接口地址**：`GET /health-data-archive/by-table/{tableName}`
- **功能描述**：按表名获取归档数据
- **路径参数**：
  - `tableName`：表名
- **响应参数**：健康数据归档对象数组

### 7.4 获取被拒绝的数据
- **接口地址**：`GET /health-data-archive/rejected`
- **功能描述**：获取被拒绝的健康数据
- **响应参数**：健康数据归档对象数组

### 7.5 按日期范围获取归档数据
- **接口地址**：`GET /health-data-archive/by-date-range`
- **功能描述**：按日期范围获取归档数据
- **请求参数**：
  - `startDate`：开始日期时间
  - `endDate`：结束日期时间
- **响应参数**：健康数据归档对象数组

### 7.6 获取归档记录详情
- **接口地址**：`GET /health-data-archive/{id}`
- **功能描述**：获取指定归档记录详情
- **路径参数**：
  - `id`：归档记录ID
- **响应参数**：健康数据归档对象

## 通用说明

### 认证方式
- 大部分接口需要JWT认证
- 认证信息通过请求头 `Authorization: Bearer {token}` 传递

### 响应状态码
- `200`：成功
- `401`：未认证
- `403`：权限不足
- `404`：资源不存在
- `500`：服务器内部错误

### 常用数据类型说明
- `LocalDateTime`：ISO 8601格式的日期时间字符串
- `ResidentStatus`：居民状态枚举值（NORMAL, ABNORMAL, CRITICAL, FROZEN, CANCELLED）
- `UserRole`：用户角色枚举值（ROLE_RESIDENT, ROLE_ADMIN, ROLE_SUPER_ADMIN）
- `ReportType`：报告类型枚举值（GENERAL, ANNUAL, SPECIAL等）

### 文件上传说明
- 上传的文件存储在配置的上传目录下的`proofs/`子文件夹中，默认路径为项目根目录下的`uploads/proofs/`
- 文件名格式为：`{timestamp}_{original_filename}`（如：`1703456789012_id_front.jpg`）
- 上传路径可在`application.yml`中通过`commheat.file.upload-path`属性配置
- 例如：Windows系统默认路径为`D:\\桌面\\CommHeatManage\\backend\\uploads\\proofs\\`