## 这次改了什么

<!-- 用 2–5 条说明用户能感知的变化。 -->

## 为什么要改

<!-- 写清问题、证据和取舍。 -->

## 验证

- [ ] `./gradlew testDebugUnitTest`
- [ ] `./gradlew lintDebug`
- [ ] `./gradlew assembleRelease -PRONGRONG_SIGNING_MODE=unsigned`
- [ ] 涉及 UI 时已在真机或模拟器检查
- [ ] 涉及 Supabase 时已检查 grants、RLS、回滚和旧客户端兼容

## 发布影响

- [ ] 不需要发布
- [ ] Android 候选版本
- [ ] Supabase 迁移 / Edge Function（需独立备份和线上变更确认）
- [ ] 官网 / 管理台

> 不要在 PR、日志或截图中提交密钥、Token、用户数据、签名文件或原始备份。

