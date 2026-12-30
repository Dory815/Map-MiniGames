execute store result score @s bw.tmp.x run data get entity @s Pos[0] 100
execute store result score @s bw.tmp.y run data get entity @s Pos[1] 100
execute store result score @s bw.tmp.z run data get entity @s Pos[2] 100
scoreboard players set @s bw.tmp.ok 0
execute if score @s bw.tmp.x matches -49200..-11600 if score @s bw.tmp.y matches -6400..12000 if score @s bw.tmp.z matches 152100..189900 run scoreboard players set @s bw.tmp.ok 1
execute if score @s bw.tmp.ok matches 1 run bwround small
tag @s remove bw.fb.attached
kill @s
