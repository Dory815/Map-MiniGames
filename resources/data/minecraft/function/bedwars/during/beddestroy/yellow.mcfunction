execute if score #active br.calc matches 1 unless entity @a[team=bw.yellow,scores={pickyellow=1..}] as @a[tag=bw.play,team=!bw.yellow,scores={pickyellow=1..}] if score @s br.round = #round br.calc run bwrating bed 3
scoreboard players set bd.yellow state 0
execute as @a[scores={pickyellow=1..},team=bw.yellow] run tellraw @s ["§c你不能破坏自己的床！"]
execute as @a[scores={pickyellow=1..},team=bw.yellow] run function minecraft:bedwars/resets/beds/yellow
execute as @a[scores={pickyellow=1..},team=bw.yellow] run scoreboard players set bd.yellow state 1
execute unless entity @a[scores={pickyellow=1..},team=bw.yellow] run tellraw @a[tag=bw.player] ["\n§f§l床被破坏了 > §e黄队的床§7被",{"selector":"@a[scores={pickyellow=1..}]"},"§7破坏了！\n"]
execute unless entity @a[scores={pickyellow=1..},team=bw.yellow] as @a[tag=bw.player] at @s run playsound entity.ender_dragon.growl player @s
execute unless entity @a[scores={pickyellow=1..},team=bw.yellow] run title @a[team=bw.yellow] title ["\u00a7c床已被破坏"]
execute unless entity @a[scores={pickyellow=1..},team=bw.yellow] run title @a[team=bw.yellow] subtitle ["\u00a7r你将无法重生！"]
execute unless entity @a[scores={pickyellow=1..},team=bw.yellow] run function minecraft:bedwars/during/updateinfo/yellow
scoreboard players reset * pickyellow
