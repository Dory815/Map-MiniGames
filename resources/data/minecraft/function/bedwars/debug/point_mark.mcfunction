execute at @s align xyz run tp @s ~ ~ ~
execute store result storage bedwars:debug point.x int 1 run data get entity @s Pos[0]
execute store result storage bedwars:debug point.y int 1 run data get entity @s Pos[1]
execute store result storage bedwars:debug point.z int 1 run data get entity @s Pos[2]
function minecraft:bedwars/debug/point_report with storage bedwars:debug point
kill @s
