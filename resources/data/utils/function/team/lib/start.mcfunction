scoreboard players set tmp.utils.n board 0
execute store result score tmp.utils.n board run data get storage minecraft:utils_tmp team.list
execute unless score tmp.utils.n board matches 1.. run return run tellraw @s [{"text":"[分队API] 队伍列表为空，无法分队。","color":"red"}]
tag @a remove utils.team.pool
$tag $(players) add utils.team.pool
scoreboard players set tmp.utils.pool board 0
execute as @a[tag=utils.team.pool] run scoreboard players add tmp.utils.pool board 1
execute unless score tmp.utils.pool board matches 1.. run return run tellraw @s [{"text":"[分队API] 选择器没有匹配到任何玩家。","color":"red"}]
scoreboard players operation tmp.utils.total board = tmp.utils.pool board
execute if data storage minecraft:utils_tmp team.total store result score tmp.utils.total board run data get storage minecraft:utils_tmp team.total
execute if score tmp.utils.total board < tmp.utils.pool board run scoreboard players operation tmp.utils.total board = tmp.utils.pool board
scoreboard players operation tmp.utils.cap board = tmp.utils.total board
scoreboard players operation tmp.utils.cap board /= tmp.utils.n board
scoreboard players operation tmp.utils.rem board = tmp.utils.total board
scoreboard players operation tmp.utils.rem board %= tmp.utils.n board
execute if score tmp.utils.rem board matches 1.. run scoreboard players add tmp.utils.cap board 1
execute if data storage minecraft:utils_tmp team.seed run data modify storage minecraft:utils_tmp team.counts set from storage minecraft:utils_tmp team.seed
execute unless data storage minecraft:utils_tmp team.seed run data modify storage minecraft:utils_tmp team.counts set value {}
function utils:team/lib/step
