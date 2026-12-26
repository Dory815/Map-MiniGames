execute store result score #levels br.calc run experience query @s levels
execute unless score #levels br.calc matches 80.. run return run tellraw @s "§c突进 III 木矛需要 80 XP。"
experience add @s -80 levels
function bwr:shop/spear_give
