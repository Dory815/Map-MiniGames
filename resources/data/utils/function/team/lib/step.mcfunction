execute unless entity @a[tag=utils.team.pool] run return 0
scoreboard players set tmp.utils.min board 2147483647
scoreboard players set tmp.utils.minidx board 0
scoreboard players set tmp.utils.i board 0
data modify storage minecraft:utils_tmp idx set value {i:0}
function utils:team/lib/min_i with storage minecraft:utils_tmp idx
scoreboard players operation team.room board = tmp.utils.cap board
scoreboard players operation team.room board -= tmp.utils.min board
tag @a remove team.batch
data modify storage minecraft:utils_tmp squad set value {sel:"@a[tag=utils.team.pool]"}
execute unless entity @a[tag=team.batch] if entity @a[tag=utils.team.pool] run tag @r[tag=utils.team.pool] add team.batch
scoreboard players set tmp.utils.batch board 0
execute as @a[tag=team.batch] run scoreboard players add tmp.utils.batch board 1
execute store result storage minecraft:utils_tmp idx.i int 1 run scoreboard players get tmp.utils.minidx board
function utils:team/lib/apply_i with storage minecraft:utils_tmp idx
tag @a[tag=team.batch] remove utils.team.pool
tag @a remove team.batch
execute if entity @a[tag=utils.team.pool] run function utils:team/lib/step
execute unless entity @a[tag=utils.team.pool] run tag @a remove utils.team.pool
execute unless entity @a[tag=utils.team.pool] run data remove storage minecraft:utils_tmp team
