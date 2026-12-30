execute store result score @s bw.tmp.p run data get entity @s Rotation[0] 100
execute if score @s bw.tmp.p matches -4500..4499 as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.f0
execute if score @s bw.tmp.p matches 4500..13499 as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.f1
execute if score @s bw.tmp.p matches 13500..18000 as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.f2
execute if score @s bw.tmp.p matches -18000..-13500 as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.f2
execute if score @s bw.tmp.p matches -13499..-4500 as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.f3
execute as @s[team=bw.blue] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cblue
execute as @s[team=bw.red] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cred
execute as @s[team=bw.yellow] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cyellow
execute as @s[team=bw.orange] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.corange
execute as @s[team=bw.black] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cblack
execute as @s[team=bw.white] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cwhite
execute as @s[team=bw.pink] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cpink
execute as @s[team=bw.green] as @e[tag=bw.tower.noface,sort=nearest,limit=1,distance=..8] run tag @s add bw.tower.cgreen
tag @e[tag=bw.tower.f0] remove bw.tower.noface
tag @e[tag=bw.tower.f1] remove bw.tower.noface
tag @e[tag=bw.tower.f2] remove bw.tower.noface
tag @e[tag=bw.tower.f3] remove bw.tower.noface
scoreboard players add bw.tower.hit board 1
