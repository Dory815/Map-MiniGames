scoreboard players reset @s leave
execute as @s at @s run tellraw @a[tag=bw.player] [{"selector":"@s"},"§7 重新加入了游戏。"]
tag @s[team=bw.blue] add bw.play
tag @s[team=bw.red] add bw.play
tag @s[team=bw.green] add bw.play
tag @s[team=bw.yellow] add bw.play
tag @s[team=bw.orange] add bw.play
tag @s[team=bw.black] add bw.play
tag @s[team=bw.white] add bw.play
tag @s[team=bw.pink] add bw.play
execute if entity @s[tag=bw.play] run tellraw @s "§a已重新加入本局。"
execute as @s[tag=!bw.play] run tellraw @s ["\n§c   本次游戏仍有效，但无法确认您的队伍！您无法进入游戏\n"]
execute as @s[tag=bw.play] at @s run function bedwars/during/player/died
execute as @s[tag=bw.play] at @s run scoreboard players set @s[tag=bw.fhing] player.board 11
