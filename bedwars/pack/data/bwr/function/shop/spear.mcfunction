execute unless entity @s[tag=bw.play,tag=!GLOBAL.SPEC,gamemode=!spectator] run return 0
execute if score bw.mode state matches 3 run return run function bwr:shop/spear_xp
execute store result score #iron br.calc run clear @s minecraft:iron_ingot 0
execute store result score #gold br.calc run clear @s minecraft:gold_ingot 0
execute unless score #iron br.calc matches 60.. run return run tellraw @s "§c突进 III 木矛需要 1 金锭和 60 铁锭。"
execute unless score #gold br.calc matches 1.. run return run tellraw @s "§c突进 III 木矛需要 1 金锭和 60 铁锭。"
clear @s minecraft:iron_ingot 60
clear @s minecraft:gold_ingot 1
function bwr:shop/spear_give
