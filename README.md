# 起床战争 2.0.0 · Fabric 服务端

基于 [Map-MiniGames 的 V15 版本](https://github.com/Dory815/Map-MiniGames/tree/6a533723f33405c0b576c5ba8071a89811455bf3) 改编。保留起床战争和等待房间，移除综合大厅与其他小游戏。使用 Minecraft Java 版 26.3 的原版客户端即可加入。

## 新建服务器

1. 准备独立目录、JDK 25、Minecraft 26.3 和 Fabric Loader 0.20.1。服务器管理员须自行阅读并同意 Minecraft EULA。使用新目录保留旧服作为回退。
2. **第一次启动前**将本项目的 `server.properties` 放在服务端根目录，确保使用全新的虚空超平坦世界。默认世界目录为 `world`。模组会改写比赛区域，启动时会检查生成器。已有普通世界的目录不能直接使用。
3. 把 `bedwars-server-2.0.0.jar` 与 Fabric API 0.169.0+26.3 放入服务端 `mods`。本地部署压缩包已附带这两个文件。使用 GitHub 源码包时需另装 Fabric API。移除旧小游戏数据包和旧 bedwars_stats 模组。无需 Carpet、客户端模组或额外资源包。
4. 按部署环境核对端口、白名单和认证方式，保留原服的 UUID 来源。示例配置开启正版验证，视距 6，模拟距离 5，人数上限 24。通过 Fabric 启动器启动，例如 `java -Xms1G -Xmx4G -jar fabric-server-launch.jar nogui`。
5. 确认启动日志中的 `[BedWars] 2.0.0 ready, 17 arenas`、存档数量与下一局编号。进服后应直接出现在等待房间。中途加入的玩家默认旁观，原参赛者按重连规则处理。

## 等待房间

可使用房间内的告示牌。下列指令也可由玩家在等待房间执行。

| 指令 | 操作 |
| --- | --- |
| `/bw start` | 至少两名参赛者时申请开始 |
| `/bw spec` | 切换旁观和参赛 |
| `/bw map` | 切换地图 |
| `/bw mode` | 切换普通、无床、全解锁、经验、双倍资源、职业、僵尸潮、永久床 |
| `/bw teams` | 切换队伍数量 |

## 迁移和备份

公开版本从空档案开始。需要保留原服数据时，先停止写入并备份旧世界。取出旧世界的 `data/bwr/command_storage.dat`，在新服第一次启动前放入 `world/data/bwr/command_storage.dat`。已附存档的私有部署包可直接使用。如旧服务器在导出后又进行了对局，应重新从最终停服快照迁移，避免遗漏。

从源码目录可以用 Python 3.10 或更高版本检查和复制档案。省略 `--world` 只检查。目标已有不同文件时工具会停止。

```sh
python migrate.py /backup/data/bwr/command_storage.dat --world /srv/bedwars/world
```

保留原有 UUID、当前分、贡献统计和整份历史。启动时按历史编号续局，中断的进行中对局标为中止。新记录继续写入 `bwr:history` 和 `bwr:db`，同时异步导出到世界目录下的 `bedwars-history`。备份时先执行 `save-all flush` 并正常停服。世界、对局 JSON、用户缓存和日志应始终留在私有服务器。

## 实现和复测

- Java 主循环处理游戏阶段、资源生成、商店与装备、床和陷阱检查、计时、分队、积分及存档。17 张地图和等待房间存为压缩模板，按批次预加载区块，跳过空区段，分刻重建。
- 攻击和实体击退继续走游戏原有路径。保留 V15 的道具属性和特殊规则。火焰弹和大型爆炸的方块破坏使用 Java 射线判定。初始化、告示牌、部分特殊道具和对局事件沿用 JAR 内置函数。没有另外安装的数据包或每刻触发的函数标签。
- 对局中每 600 刻在日志中输出在线人数下限、TPS、平均耗时、P95、P99、最大值和超过 50 毫秒的刻数。统计范围是对局阶段的服务端 tick。进服和换图可另用控制台 `tick query` 观察。网络延迟需要在实际部署环境测量。
- 本地测试使用 20 个服务端模拟玩家。检查过 17 张地图的开局、不同模式、商店内容、结算、旁观、断线重连、爆炸和成对攻击。仍建议用原版客户端在目标机器上复测实战和网络延迟。

## 从源码构建

另备已启动过的 Fabric 26.3 服务端，以提供 `versions/26.3` 和 `libraries`。在仓库根目录执行以下命令，可用 `--jdk` 指定 JDK 25 目录。

```sh
python build.py /path/to/initialized-fabric-server --test
```

构建输出为 `build/bedwars-server-2.0.0.jar`。测试覆盖均衡分队、商店目录、装备和迁移工具。地图模板及物品目录已随源码提供。发行版附带的模组可用 `sha256sum -c SHA256SUMS` 核对。

## 署名和许可

原作由 [wifi-left/Map-MiniGames](https://github.com/wifi-left/Map-MiniGames) 及其贡献者制作。Dory815 的修改包括数据统计与分队、地图和道具调整，以及本版的独立服务端移植。遵守原作的 [LISENCE](LISENCE) 和附加协议，分享时保留署名、修改说明和许可，禁止售卖。本地部署包附带的 Fabric API 采用其自身许可。

## 感谢列表
排名不分先后

- 感谢 Domnick_JYH 提供的大量帮助
- 感谢 00ɹɐəlϽ 提供的战利品表设计
- 感谢 616789 提供的大量帮助
- 感谢 lawyer112 提供的服务器支持
- 感谢 LateTea 提供的支持
- 感谢 Wemsur 进行的测试、反馈
- 感谢 残月sama 提供的支持
- 感谢 群友、地图使用者 的支持
- 感谢 Akita丶 有偿提供的建筑
  >
  > 如果您有需要建筑地图的可以与他（Akita丶）联系。
  > 
  > MineBBS链接地址：[https://www.minebbs.com/threads/1-12-1-20-4-rpg-pvp.30597/](https://www.minebbs.com/threads/1-12-1-20-4-rpg-pvp.30597/)
  >
  > 不保证该第三方作者的质量，如果出现问题请双方自行解决。
  >
