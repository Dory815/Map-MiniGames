execute if data storage bedwars:maps current{id:"ancient_city"} run function bwr:city/register
execute if data storage bedwars:maps current{id:"zhongmodi"} run function bwr:end/register
# 应用当前地图条目（宏 $(id) = 地图 id，$(teams) = 支持的最大队伍数）
# 1) 取出该地图的定点配置（床 / 出生点 / 生成器 / 商店）
# 2) 记下队伍上限，并把地图 id 交给公共重置 API
$data modify storage bedwars:points current set from storage bedwars:points maps.$(id)
execute if data storage bedwars:maps current{id:"zhongmodi"} if score bw.mode state matches 3 run function bwr:end/xp
$data modify storage bedwars:points current.maxteams set value $(teams)
$function utils:reset/start {map:"$(id)"}
