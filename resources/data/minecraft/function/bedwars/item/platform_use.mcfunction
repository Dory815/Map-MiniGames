advancement revoke @s only minecraft:bedwars/rescue_platform
execute unless entity @s[tag=bw.player] run return 0
execute if entity @s[gamemode=spectator] run return 0
execute store result score @s bw.tmp.x run data get entity @s Pos[0] 100
execute store result score @s bw.tmp.y run data get entity @s Pos[1] 100
execute store result score @s bw.tmp.z run data get entity @s Pos[2] 100
scoreboard players set @s bw.tmp.ok 0
execute if score @s bw.tmp.x matches -48900..-11900 if score @s bw.tmp.y matches -5900..11700 if score @s bw.tmp.z matches 152400..189600 run scoreboard players set @s bw.tmp.ok 1
execute if score @s bw.tmp.ok matches 0 run function minecraft:bedwars/item/platform_refuse
execute if score @s bw.tmp.ok matches 1 unless block ~ ~-1 ~ #minecraft:air run function minecraft:bedwars/item/platform_refuse
execute if score @s bw.tmp.ok matches 1 if block ~ ~-1 ~ #minecraft:air run function minecraft:bedwars/item/platform_place
