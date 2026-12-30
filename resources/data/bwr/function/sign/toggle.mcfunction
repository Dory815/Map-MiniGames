execute unless entity @s[type=player] run return 0
execute unless function minecraft:admin/setting/canset run return 0
scoreboard players add #delay br.calc 1
scoreboard players operation #delay br.calc %= #two br.calc
function bwr:sign/render
