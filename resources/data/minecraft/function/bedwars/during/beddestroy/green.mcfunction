execute if score #active br.calc matches 1 unless entity @a[team=bw.green,scores={pickgreen=1..}] as @a[tag=bw.play,team=!bw.green,scores={pickgreen=1..}] if score @s br.round = #round br.calc run bwrating bed 4
scoreboard players set bd.green state 0
execute as @a[scores={pickgreen=1..},team=bw.green] run tellraw @s ["§c你不能破坏自己的床！"]
execute as @a[scores={pickgreen=1..},team=bw.green] run function minecraft:bedwars/resets/beds/green
execute as @a[scores={pickgreen=1..},team=bw.green] run scoreboard players set bd.green state 1
execute unless entity @a[scores={pickgreen=1..},team=bw.green] run tellraw @a[tag=bw.player] ["\n§f§l床被破坏了 > §a绿队的床§7被",{"selector":"@a[scores={pickgreen=1..}]"},"§7破坏了！\n"]
execute unless entity @a[scores={pickgreen=1..},team=bw.green] as @a[tag=bw.player] at @s run playsound entity.ender_dragon.growl player @s
execute unless entity @a[scores={pickgreen=1..},team=bw.green] run title @a[team=bw.green] title ["\u00a7c床已被破坏"]
execute unless entity @a[scores={pickgreen=1..},team=bw.green] run title @a[team=bw.green] subtitle ["\u00a7r你将无法重生！"]
execute unless entity @a[scores={pickgreen=1..},team=bw.green] run function minecraft:bedwars/during/updateinfo/green
scoreboard players reset * pickgreen
