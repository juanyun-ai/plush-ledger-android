# 参与绒绒记账 Android

感谢你愿意改进绒绒记账。本仓库承载 Android 客户端、Supabase 后台、管理台和产品官网；微信小程序与 iOS 使用独立仓库和发布线。

## 开始之前

1. 使用 JDK 17 和 Android SDK 36。
2. 将 `gradle.properties.example` 中的公开客户端配置复制到用户级 Gradle 配置；不要提交本地密钥。
3. 运行：

   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleRelease \
     -PRONGRONG_SIGNING_MODE=unsigned \
     -PPHONE_AUTH_ENABLED=false
   ```

## 代码边界

- App 不得包含 Supabase `service_role`、微信 AppSecret、AI Key、签名文件或管理员凭据。
- 新表必须显式配置 grants 与 RLS；新 Edge Function 必须验证身份、资源归属、输入和频率。
- 数据迁移保持旧客户端兼容，提供回滚说明，线上执行前单独备份和确认。
- 不提交 APK、原始数据库备份、用户导出数据、构建目录或本机配置。
- UI 变化应覆盖浅色/深色、字号放大和无障碍语义。

## 提交与评审

- 一个 PR 解决一个清楚的问题。
- PR 描述写明用户影响、根因、验证和发布影响。
- 版本发布、线上迁移与 Edge Function 部署不是普通代码合并的一部分，需要独立发布检查。
- 安全问题不要开公开 Issue，按 [SECURITY.md](SECURITY.md) 报告。

