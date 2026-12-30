function fix:bw/loot_spawnitem
execute if score @s bw.tmp.ir matches 1.. run scoreboard players remove @s bw.tmp.ir 1
execute if score @s bw.tmp.dm matches 1.. run scoreboard players remove @s bw.tmp.dm 1
execute if score @s bw.tmp.gd matches 1.. run scoreboard players remove @s bw.tmp.gd 1
execute if score @s bw.tmp.em matches 1.. run scoreboard players remove @s bw.tmp.em 1
execute if score @s bw.tmp.ir matches 1.. run function minecraft:bedwars/during/player/loot_spawn_item
execute if score @s bw.tmp.dm matches 1.. run function minecraft:bedwars/during/player/loot_spawn_item
execute if score @s bw.tmp.gd matches 1.. run function minecraft:bedwars/during/player/loot_spawn_item
execute if score @s bw.tmp.em matches 1.. run function minecraft:bedwars/during/player/loot_spawn_item
