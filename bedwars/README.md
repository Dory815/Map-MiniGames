# 起床战争 V14 · 基地与商店更新、决斗与旁观修复、防爆玻璃和虚空钻石保护

**此为修改版。** 原地图及基础数据包由 [wifi-left 等作者](https://github.com/wifi-left/Map-MiniGames) 制作。基于 [Minecraft 26.3 原版项目快照](https://github.com/wifi-left/Map-MiniGames/tree/f8be3426f81bf8ef2dcb6622deb2210b4d9e3f08) 修改，由 Dory815 维护。保留原作者信息、CC BY-NC-SA 4.0 及附加协议，详见根目录 LISENCE。仅供免费、非商业分享，修改和再分发时请保留原署名、许可及显著的修改说明。

## 安装

使用 Minecraft Java 26.3、Fabric Loader 0.20.1 和 Java 25。先正常停服并备份存档。保留原地图的基础数据包及其依赖。

1. 将 BedWars-Balance-26.3.zip 放进地图存档的 datapacks 目录，覆盖同名旧版，保持压缩状态。
2. 把 bedwars-stats-2.11.0.jar 放进服务端 mods 目录，移出其他 bedwars-stats 版本。不要将整个发行包放进 datapacks。
3. 重启后执行 datapack list enabled 检查加载顺序。补丁应在原包之后加载。如未启用，在大厅执行 datapack enable "file/BedWars-Balance-26.3.zip" last。

## 源码与构建

仓库的 bedwars/pack 存放数据包文本源码。结构文件位于 datapacks/BedWars-Balance-26.3.zip 内，可按相同相对路径在 bedwars/pack 下覆盖。在仓库根目录执行以下命令。模组构建使用本地已有的 26.3 服务端游戏 JAR、Fabric 依赖目录和 JDK 25 目录。

~~~bash
python3 bedwars/build_pack.py
python3 bedwars/server-mod/build.py /path/to/game.jar /path/to/libraries /path/to/jdk-25
~~~

构建结果在 bedwars/build 和 bedwars/server-mod/build 目录。历史包内的 README 可能沿用早期版本说明，请以本页的版本及安装方法为准。

公开版不附带私人服务器的历史拆床修正数据。重算缺失拆床目标的旧局时会使用代码中的保守估计。

## 本版详情


- 维持 17 张地图。按选图馆的标注更新水族馆、锁链、梦境林地Ⅱ、冰霜、决斗岛、胜之城、讲坛、野餐、海盗湾、斑驳森林、终末地和远古之城。各队按基地朝向旋转或镜像。正式地图使用悬浮商店名，去掉临时告示牌。
- 蘑菇林、蘑菇岛、奇怪的环保太空船、迷途岛、樱花木船沿用 V13。
- 远古之城四个中岛绿宝石点都下移一格，保留改造后的台阶和楼梯。资源点保护范围内的灰色羊毛底衬改为灰色混凝土。中央木桶按存档槽位放入 22 张原版唱片，每次重建时恢复。
- 最终对决取消凋灵召唤，保留倒计时、缩圈和最终平局逻辑。
- 旁观者可看见缩圈轮廓，免受圈外伤害。参赛者隐身期间，旁观者无法跟踪该实体或附身，正在跟随的视角会退出。隐身结束恢复正常。
- 爆炸破坏方块前检查爆心至目标方块中心的路径。防爆玻璃挡住该路径时，后方方块受到保护。保留火焰弹只破坏羊毛的规则。爆炸对实体的伤害和击退不变。
- 参赛者脚下直至 Y=0 无可碰撞方块时，阻止使用丢弃键、整组丢弃和背包拖出方式扔钻石。脚下有正常桥面或平台时允许丢弃。死亡时按原有击杀判定和掠夺流程结算。
- 沿用原评分、分队、物价和对局历史。


## 验证

在服务端控制台执行以下命令，依次核对 V14、17 张地图以及远古之城四个绿宝石点的高度 34。

~~~text
data get storage bwr:live packVersion
scoreboard players get bw.map.count board
data get storage bedwars:points maps.ancient_city.emerald
~~~
