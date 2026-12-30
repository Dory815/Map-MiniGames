execute if entity @s[tag=bw.tower.noface] at @s run function minecraft:bedwars/item/tower_place_fallback
execute store result score @s bw.tmp.x run data get entity @s Pos[0] 100
execute store result score @s bw.tmp.y run data get entity @s Pos[1] 100
execute store result score @s bw.tmp.z run data get entity @s Pos[2] 100
scoreboard players set @s bw.tmp.ok 0
execute if score @s bw.tmp.x matches -48800..-12000 if score @s bw.tmp.y matches -6000..11000 if score @s bw.tmp.z matches 152500..189500 run scoreboard players set @s bw.tmp.ok 1
execute if score @s bw.tmp.ok matches 0 at @s run function minecraft:bedwars/item/tower_refuse
execute if score @s bw.tmp.ok matches 1 run function minecraft:bedwars/item/tower_begin
