scoreboard players set tmp.utils.cnt board 0
$execute if data storage minecraft:utils_tmp team.counts."$(i)" store result score tmp.utils.cnt board run data get storage minecraft:utils_tmp team.counts."$(i)"
$execute if score tmp.utils.cnt board < tmp.utils.min board run scoreboard players set tmp.utils.minidx board $(i)
execute if score tmp.utils.cnt board < tmp.utils.min board run scoreboard players operation tmp.utils.min board = tmp.utils.cnt board
scoreboard players add tmp.utils.i board 1
execute if score tmp.utils.i board < tmp.utils.n board store result storage minecraft:utils_tmp idx.i int 1 run scoreboard players get tmp.utils.i board
execute if score tmp.utils.i board < tmp.utils.n board run function utils:team/lib/min_i with storage minecraft:utils_tmp idx
