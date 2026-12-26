execute store result score #levels br.calc run experience query @s levels
execute unless score #levels br.calc matches 100.. run playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 0 1
execute unless score #levels br.calc matches 100.. run return run tellraw @s ["§c你的资源不够买这个东西！"]
experience add @s -100 levels
function minecraft:bedwars/item/give_tower
tellraw @s ["§a你购买了 §f速建防御塔 §7× 1"]
