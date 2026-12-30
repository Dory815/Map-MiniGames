scoreboard players add @s board 1
execute if score @s board matches 2 run playsound minecraft:entity.chicken.egg block @a ~ ~ ~ 1 1
execute if score @s board matches 6 run playsound minecraft:entity.chicken.egg block @a ~ ~ ~ 1 1
execute if score @s board matches 10 run playsound minecraft:entity.chicken.egg block @a ~ ~ ~ 1 1
execute if score @s board matches 14 run playsound minecraft:entity.chicken.egg block @a ~ ~ ~ 1 1
execute if score @s board matches ..17 run function minecraft:bedwars/item/tower/paint
execute if score @s board matches 18 at @s run function minecraft:bedwars/item/tower_done
