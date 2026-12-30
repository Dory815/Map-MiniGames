execute store result score @s br.lootD0 run clear @s minecraft:diamond 0
execute store result score @s br.lootE0 run clear @s minecraft:emerald 0
execute store result score @s br.lootX0 run experience query @s levels
execute if score @s bw.tmp.dm matches 1.. run scoreboard players operation @s br.grantedD += @s bw.tmp.dm
execute if score @s bw.tmp.em matches 1.. run scoreboard players operation @s br.grantedE += @s bw.tmp.em
