# Supabase 加密备份与恢复演练

`scripts/supabase_monthly_backup.sh` 只会在取得至少 20 字符的口令后工作，输出
`*.tar.gz.enc` 与同名 `*.sha256`。中间明文只存在于权限为 `0700` 的系统临时目录，
脚本退出时会清理；历史备份不会被覆盖。

## 1. 准备口令

推荐创建只允许当前用户读取的口令文件，并通过环境变量传入路径：

```bash
chmod 600 /安全位置/rongrong-backup-passphrase
export RONGRONG_BACKUP_PASSPHRASE_FILE=/安全位置/rongrong-backup-passphrase
```

macOS 自动任务也可以从钥匙串服务
`online.xiaoxing.rongrong.supabase-backup` 读取口令。环境变量
`RONGRONG_BACKUP_PASSPHRASE` 仅作为临时兼容入口，不建议写入 shell 历史或配置仓库。

## 2. 先验证密文完整性

```bash
cd backups/supabase
shasum -a 256 -c plush-ledger-supabase-YYYYMMDD-HHMMSS.tar.gz.enc.sha256
```

校验失败时不要尝试恢复，应从其他备份副本重新取得文件。

## 3. 解密到一次性临时目录

```bash
restore_dir="$(mktemp -d "${TMPDIR:-/tmp}/rongrong-restore.XXXXXX")"
archive="backups/supabase/plush-ledger-supabase-YYYYMMDD-HHMMSS.tar.gz.enc"
printf '%s' "$(<"$RONGRONG_BACKUP_PASSPHRASE_FILE")" \
  | openssl enc -d -aes-256-cbc -pbkdf2 -iter 600000 -md sha256 \
      -in "$archive" -pass stdin \
  | tar -xzf - -C "$restore_dir"
```

打开解压目录内的 `MANIFEST.json`，逐项执行 `shasum -a 256`，确认文件摘要与
清单一致。演练结束后，将这个明确的临时目录移入废纸篓或安全删除。

## 4. 恢复策略

- `sql-dump`：先在一个全新的隔离 Supabase 项目恢复并验收，禁止直接覆盖生产库。
  依次审阅 `schema.sql` 与 `data.sql`，使用当前 Supabase CLI 帮助确认导入命令后执行。
- `json-snapshot`：这是可读的应急副本。按 `auth → public → storage metadata` 顺序编写
  一次性导入脚本，并在隔离项目校验外键、行数与应用登录/同步流程；它不是一键恢复包。
- Storage：备份包含 bucket/object 元数据，不包含对象二进制。头像或发布物成为关键资产后，
  必须为相应 bucket 增加独立的对象导出与异地副本。
- Secrets：微信、邮件、AI、管理员白名单等项目 Secrets 不在备份内，应在独立密码库维护。

## 5. 恢复验收

至少核对：Auth 用户数、Android 账目/分类/日记行数、小程序用户/快照数、最新快照
`revision`、版本发布记录、反馈记录、Storage 对象数；随后用测试账号完成 Android 登录与
同步、小程序登录/pull/push 冲突处理、管理后台健康检查。只有全部通过后才允许规划生产切换。
