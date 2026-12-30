# 起床战争 V15 · 分队人数最多差一人、弓箭命中破隐、镐斧原槽升级


**此为修改版。** 原地图及基础数据包由 [wifi-left 等作者](https://github.com/wifi-left/Map-MiniGames) 制作。基于 [Minecraft 26.3 原版项目快照](https://github.com/wifi-left/Map-MiniGames/tree/f8be3426f81bf8ef2dcb6622deb2210b4d9e3f08) 修改，由 Dory815 维护。保留原作者信息、CC BY-NC-SA 4.0 及附加协议，详见根目录 LISENCE。仅供免费、非商业分享，修改和再分发时请保留原署名、许可及显著的修改说明。

## 更新内容

- 自动分队时，每支参赛队的人数只能是总人数除以队数后向下或向上取整的结果。评分、连胜连败修正、重复队友惩罚和高斯随机仍然生效。
- 对局中被其他参赛玩家的箭射伤会立即解除隐身。近战破隐规则保持不变。
- 普通商店和经验商店购买铁镐、钻石镐、铁斧或钻石斧时，新工具替换原工具所在的槽位。保留原价、附魔和死亡降级规则。

## 安装

使用 Minecraft Java 26.3、Fabric Loader 0.20.1 和 Java 25。先正常停服并备份存档。保留原地图的基础数据包及其依赖。

1. 将 BedWars-Balance-26.3.zip 放进地图存档的 datapacks 目录，覆盖同名旧版，保持压缩状态。
2. 把 bedwars-stats-2.12.0.jar 放进服务端 mods 目录，移出其他 bedwars-stats 版本。不要将整个发行包放进 datapacks。
3. 重启后执行 datapack list enabled 检查加载顺序。补丁应在原包之后加载。如未启用，在大厅执行 datapack enable "file/BedWars-Balance-26.3.zip" last。

若已启用但优先级偏低，请在无对局时先禁用本补丁，再将其放到最后加载。

~~~mcfunction
datapack disable "file/BedWars-Balance-26.3.zip"
datapack enable "file/BedWars-Balance-26.3.zip" last
~~~

执行以下命令应显示 V15，等待房间排行榜应显示模组 2.12.0。

~~~mcfunction
data get storage bwr:live packVersion
~~~

## 源码与构建

仓库的 bedwars/pack 存放数据包文本源码。结构文件位于 datapacks/BedWars-Balance-26.3.zip 内，可按相同相对路径在 bedwars/pack 下覆盖。在仓库根目录执行以下命令。模组构建使用本地已有的 26.3 服务端游戏 JAR、Fabric 依赖目录和 JDK 25 目录。

~~~bash
python3 bedwars/build_pack.py
python3 bedwars/server-mod/build.py /path/to/game.jar /path/to/libraries /path/to/jdk-25
~~~

构建结果在 bedwars/build 和 bedwars/server-mod/build 目录。

使用 JDK 25 检查分队约束及小规模最优解。

~~~bash
javac -encoding UTF-8 -d build/tests bedwars/server-mod/src/main/java/bedwars/stats/TeamBalance.java bedwars/tests/BalanceTest.java
java -ea -cp build/tests bedwars.stats.BalanceTest
~~~
