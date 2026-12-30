execute unless entity @s[type=player,team=bw.wait] run return 0
execute unless function minecraft:admin/setting/canset run return run tellraw @s "§c仅在等待房间参赛时可切换计分。"
scoreboard players add #unranked br.calc 1
execute if score #unranked br.calc matches 2.. run scoreboard players set #unranked br.calc 0
function bwr:sign/ranked_render
execute if score #unranked br.calc matches 1 run tellraw @a ["",{"selector":"@s"},"§e 关闭了计分。仍按评分分队，本局不会影响评分或连胜连败。"]
execute unless score #unranked br.calc matches 1 run tellraw @a ["",{"selector":"@s"},"§a 开启了计分。"]
