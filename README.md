# MoBoxGame-Auth-Spigot

MoBoxGame-Auth-Spigot 是登录服专用伴随插件，为 BungeeCord 侧的 MoBoxGame-Auth 提供 Spigot 层兜底限制。

玩家进入登录服后会获得失明和缓慢效果，与其他玩家互相隐藏，并在登录完成前无法普通聊天或执行非白名单命令。收到 Auth 的登录成功通知后，插件会立即移除效果并解除聊天、命令限制；玩家离开登录服后，本地效果与互隐状态也会随会话消失。

## 适用范围

- 仅安装在 Login 登录服。
- 不要安装在大厅服、游戏服或 BungeeCord 代理端。
- 目标服务端：Spigot 1.8.9。
- 运行 Java：Java 8 或更高版本。
- 必须在同一登录服安装共享插件 `MoBoxGame-Lib-Spigot`。
- 必须与 `MoBoxGame-Auth` 配合使用。

## 安装

1. 在登录服安装 `MoBoxGame-Lib-Spigot`。
2. 将 `MoBoxGame-Auth-Spigot-版本.jar` 放入登录服的 `plugins/`。
3. 启动一次服务器，插件会释放：
   - `plugins/MoBoxGame-Auth-Spigot/config.yml`
   - `plugins/MoBoxGame-Auth-Spigot/messages.yml`
4. 确认 `auth-message.channel` 与 Auth 的 `integration.auth-state-channel` 完全一致。
5. 修改配置后执行 `/authspigot reload`，或重启登录服。

首次释放后，插件不会覆盖已有配置和消息文件，也不会删除你额外添加的配置项。升级已有登录服时，新增配置键不会自动写入旧 `config.yml`；缺失键按内置默认值运行，需要自定义时请手动补充对应键。

## 配置

完整中文注释位于 `plugins/MoBoxGame-Auth-Spigot/config.yml`。

### 药水效果

| 配置项 | 默认值 | 说明 |
|---|---:|---|
| `effects.refresh-interval-seconds` | `5` | 重新施加效果的间隔，单位秒 |
| `effects.blindness.enabled` | `true` | 是否施加失明 |
| `effects.blindness.amplifier` | `0` | 失明等级；0 为 I 级 |
| `effects.blindness.duration-seconds` | `3600` | 单次失明持续时间 |
| `effects.slowness.enabled` | `true` | 是否施加缓慢 |
| `effects.slowness.amplifier` | `1` | 缓慢等级；1 为 II 级 |
| `effects.slowness.duration-seconds` | `3600` | 单次缓慢持续时间 |

启用任意效果时，刷新间隔必须小于最短效果持续时间。效果会在玩家重生、喝牛奶或被其他方式清除后自动补回。

### 玩家可见性

| 配置项 | 默认值 | 说明 |
|---|---:|---|
| `visibility.hide-other-players` | `true` | 登录服内所有玩家互相隐藏 |
| `visibility.refresh-interval-seconds` | `5` | 重新应用玩家互隐的间隔，单位秒 |

玩家加入时会立即对在线玩家执行双向隐藏，并定时重新应用。Spigot 1.8 的 `hidePlayer` 会同时影响 Tab 显示；Login 不安装 Tab/Sidebar 插件，因此接受该行为。玩家转服离开 Login 后互隐状态自然结束。

### 玩家伤害兜底

| 配置项 | 默认值 | 说明 |
|---|---:|---|
| `damage.disable-player-damage` | `true` | 取消玩家对玩家的近战与弹射物伤害 |

该项只处理玩家来源伤害；环境伤害、怪物伤害和坠落等仍由服务端原规则决定。生产环境仍应配置 `pvp=false`。
### 聊天与命令

| 配置项 | 默认值 | 说明 |
|---|---:|---|
| `chat.block-unauthenticated` | `true` | 登录完成前禁止普通聊天 |
| `commands.block-unauthenticated` | `true` | 登录完成前禁止非白名单命令 |
| `commands.whitelist` | 见配置文件 | 额外允许的命令根节点 |

`/l`、`/login`、`/reg`、`/register` 始终允许，不受白名单列表删除影响。

### Auth 登录成功通知

| 配置项 | 默认值 | 说明 |
|---|---:|---|
| `auth-message.enabled` | `true` | 是否监听登录成功通知 |
| `auth-message.channel` | `moboxgame:authstate` | 必须与 Auth 的认证状态通道一致 |

`auth-message.channel` 必须与 `MoBoxGame-Auth` 的 `integration.auth-state-channel` 完全相同。

### 消息

所有玩家可见文本位于 `plugins/MoBoxGame-Auth-Spigot/messages.yml`，支持 `&` 颜色代码和 `{name}` 命名占位符。

## 命令

| 命令 | 说明 |
|---|---|
| `/authspigot help` | 查看管理帮助 |
| `/authspigot status` | 查看限制、玩家互隐、伤害兜底和 Auth 通知状态 |
| `/authspigot reload` | 重载配置与消息，并应用新的效果设置 |

## 权限

| 权限 | 默认值 | 说明 |
|---|---|---|
| `moboxgame.authspigot.admin` | OP | 允许使用 `/authspigot` 管理命令 |
| `moboxgame.authspigot.admin.status` | OP | 允许查看运行状态 |
| `moboxgame.authspigot.admin.reload` | OP | 允许重载配置 |

子命令需要同时拥有父权限和对应子权限。

## 常见问题

### 玩家进入登录服后仍有视野或移动速度

检查 `effects.blindness.enabled`、`effects.slowness.enabled` 是否启用；执行 `/authspigot status` 查看当前生效配置。药水效果每 `effects.refresh-interval-seconds` 秒刷新一次。

### 玩家喝牛奶后效果消失

下一次刷新会自动补回。若希望更快恢复，可减小 `effects.refresh-interval-seconds`，同时确保它小于效果持续时间。

### 玩家在登录服看不到其他人或 Tab 列表不完整

这是 `visibility.hide-other-players` 的预期效果。Spigot 1.8 的 `hidePlayer` 会同步影响实体和 Tab。Login 不安装 Tab/Sidebar 插件，因此不需要恢复 Tab；玩家进入大厅后会重新建立正常可见状态。

### 登录服玩家仍能互相造成伤害

确认 `damage.disable-player-damage` 为 `true`，并执行 `/authspigot status` 查看状态。该项只兜底玩家对玩家的近战和弹射物伤害，生产环境仍应设置 `pvp=false`。
### 登录完成后药水没有立即解除

确认：

1. 登录服已安装本插件和 `MoBoxGame-Lib-Spigot`。
2. 本插件的 `auth-message.channel` 与 Auth 的 `integration.auth-state-channel` 完全一致。
3. `auth-message.enabled` 为 `true`。
4. 使用支持该认证状态通知的 Auth 版本。

如果通知未到达，玩家离开登录服后效果仍会随本地会话消失。

### 未认证玩家无法执行普通命令

这是预期行为。默认仅允许 `/l`、`/login`、`/reg`、`/register`。如需追加其他登录辅助命令，请写入 `commands.whitelist`。

### 修改配置后需要重启吗

执行 `/authspigot reload` 即可应用配置和消息。若登录成功通知通道发生变化，重载后也会重新注册监听。

### 可以把插件安装到大厅服吗

不可以。本插件只负责登录服背景效果和 Spigot 层兜底限制，安装到其他服务器会给正常玩家施加错误限制。
