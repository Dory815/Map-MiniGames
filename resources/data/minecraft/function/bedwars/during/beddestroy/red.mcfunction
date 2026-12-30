execute if score #active br.calc matches 1 unless entity @a[team=bw.red,scores={pickred=1..}] as @a[tag=bw.play,team=!bw.red,scores={pickred=1..}] if score @s br.round = #round br.calc run bwrating bed 1
scoreboard players set bd.red state 0
execute as @a[scores={pickred=1..},team=bw.red] run tellraw @s ["§c你不能破坏自己的床！"]
execute as @a[scores={pickred=1..},team=bw.red] run function minecraft:bedwars/resets/beds/red
execute as @a[scores={pickred=1..},team=bw.red] run scoreboard players set bd.red state 1
execute unless entity @a[scores={pickred=1..},team=bw.red] run tellraw @a[tag=bw.player] ["\n§f§l床被破坏了 > §c红队的床§7被",{"selector":"@a[scores={pickred=1..}]"},"§7破坏了！\n"]
execute unless entity @a[scores={pickred=1..},team=bw.red] as @a[tag=bw.player] at @s run playsound entity.ender_dragon.growl player @s
execute unless entity @a[scores={pickred=1..},team=bw.red] run title @a[team=bw.red] title ["\u00a7c床已被破坏"]
execute unless entity @a[scores={pickred=1..},team=bw.red] run title @a[team=bw.red] subtitle ["\u00a7r你将无法重生！"]
execute unless entity @a[scores={pickred=1..},team=bw.red] run function minecraft:bedwars/during/updateinfo/red
scoreboard players reset * pickred
