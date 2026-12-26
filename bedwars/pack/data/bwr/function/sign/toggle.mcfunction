execute unless entity @s[type=player] run return 0
execute store result score #allowed br.calc run function minecraft:admin/setting/canset
execute if score #allowed br.calc matches 0 run return run tellraw @s "§c仅管理员可调整此设置。"
scoreboard players add #delay br.calc 1
scoreboard players operation #delay br.calc %= #two br.calc
function bwr:sign/render
