scoreboard players remove @s bw.scroll.t 1
execute if score @s hurt.1 matches 1.. run function minecraft:bedwars/item/scroll_break
execute store result score @s bw.tmp.p run data get entity @s Pos[0] 100
scoreboard players operation @s bw.tmp.p -= @s bw.scroll.x
execute if score @s bw.tmp.p matches ..-10 run function minecraft:bedwars/item/scroll_break
execute if score @s bw.tmp.p matches 10.. run function minecraft:bedwars/item/scroll_break
execute store result score @s bw.tmp.p run data get entity @s Pos[1] 100
scoreboard players operation @s bw.tmp.p -= @s bw.scroll.y
execute if score @s bw.tmp.p matches ..-10 run function minecraft:bedwars/item/scroll_break
execute if score @s bw.tmp.p matches 10.. run function minecraft:bedwars/item/scroll_break
execute store result score @s bw.tmp.p run data get entity @s Pos[2] 100
scoreboard players operation @s bw.tmp.p -= @s bw.scroll.z
execute if score @s bw.tmp.p matches ..-10 run function minecraft:bedwars/item/scroll_break
execute if score @s bw.tmp.p matches 10.. run function minecraft:bedwars/item/scroll_break
execute if score @s bw.scroll.t matches ..0 run function minecraft:bedwars/item/scroll_go
execute if entity @s[tag=bw.scrolling] run title @s actionbar ["§b正在咏唱回城卷轴… §7（请勿移动 / 受击）"]
execute if entity @s[tag=bw.scrolling] at @s run particle minecraft:end_rod ~ ~1 ~ 0.25 0.5 0.25 0 3 normal
