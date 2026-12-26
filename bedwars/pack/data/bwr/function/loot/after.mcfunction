execute store result score #deltaD br.calc run clear @s minecraft:diamond 0
execute store result score #deltaE br.calc run clear @s minecraft:emerald 0
execute store result score #deltaX br.calc run experience query @s levels
scoreboard players operation #deltaD br.calc -= @s br.lootD0
scoreboard players operation #deltaE br.calc -= @s br.lootE0
scoreboard players operation #deltaX br.calc -= @s br.lootX0
execute if score #deltaD br.calc matches 1.. run scoreboard players operation @s br.lootD += #deltaD br.calc
execute if score #deltaE br.calc matches 1.. run scoreboard players operation @s br.lootE += #deltaE br.calc
execute if score bw.mode state matches 3 if score #deltaX br.calc matches 1.. run scoreboard players operation @s br.lootX += #deltaX br.calc
function bwr:stats/sync
