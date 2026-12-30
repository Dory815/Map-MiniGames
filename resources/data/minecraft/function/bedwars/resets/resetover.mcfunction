scoreboard players reset * bw.team
tag @a[team=bw.wait] remove bw.play
tellraw @a ["§a§l[MESSAGE] §6起床战争§b游戏已经开始！"]
tellraw @a[team=bw.blue] ["§6你加入了§9蓝队"]
tellraw @a[team=bw.green] ["§6你加入了§a绿队"]
tellraw @a[team=bw.red] ["§6你加入了§c红队"]
tellraw @a[team=bw.yellow] ["§6你加入了§e黄队"]
tellraw @a[team=bw.orange] ["§6你加入了§6橙队"]
tellraw @a[team=bw.black] ["§6你加入了§0黑队"]
tellraw @a[team=bw.white] ["§6你加入了§f白队"]
tellraw @a[team=bw.pink] ["§6你加入了§d粉队"]
tellraw @a[team=bw.wait] ["§7你现在处于旁观模式。"]
gamemode adventure @a[team=bw.yellow]
gamemode adventure @a[team=bw.blue]
gamemode adventure @a[team=bw.green]
gamemode adventure @a[team=bw.red]
gamemode adventure @a[team=bw.orange]
gamemode adventure @a[team=bw.black]
gamemode adventure @a[team=bw.white]
gamemode adventure @a[team=bw.pink]
execute as @a[tag=bw.play] run function bedwars/during/player/onlytpspawn
scoreboard players operation @a[tag=bw.play] globle.game = bw globle.game
execute if score bw.team.n board matches 1.. run scoreboard players set bd.red state 1
execute if score bw.team.n board matches 2.. run scoreboard players set bd.blue state 1
execute if score bw.team.n board matches 3.. run scoreboard players set bd.yellow state 1
execute if score bw.team.n board matches 4.. run scoreboard players set bd.green state 1
execute if score bw.team.n board matches 5.. run scoreboard players set bd.orange state 1
execute if score bw.team.n board matches 6.. run scoreboard players set bd.black state 1
execute if score bw.team.n board matches 7.. run scoreboard players set bd.white state 1
execute if score bw.team.n board matches 8.. run scoreboard players set bd.pink state 1
execute if score bw.team.n board matches 1.. run scoreboard players set bw.red state 1
execute if score bw.team.n board matches 2.. run scoreboard players set bw.blue state 1
execute if score bw.team.n board matches 3.. run scoreboard players set bw.yellow state 1
execute if score bw.team.n board matches 4.. run scoreboard players set bw.green state 1
execute if score bw.team.n board matches 5.. run scoreboard players set bw.orange state 1
execute if score bw.team.n board matches 6.. run scoreboard players set bw.black state 1
execute if score bw.team.n board matches 7.. run scoreboard players set bw.white state 1
execute if score bw.team.n board matches 8.. run scoreboard players set bw.pink state 1
function bedwars/resets/team_rows
function bedwars/resets/placebed
execute if score bw.mode state matches 1 as @e[tag=bw.bed.beds] at @s run setblock ~ ~ ~ air
execute if score bw.mode state matches 1 run scoreboard players reset bd.red state
execute if score bw.mode state matches 1 run scoreboard players reset bd.blue state
execute if score bw.mode state matches 1 run scoreboard players reset bd.yellow state
execute if score bw.mode state matches 1 run scoreboard players reset bd.green state
execute if score bw.mode state matches 1 run scoreboard players reset bd.orange state
execute if score bw.mode state matches 1 run scoreboard players reset bd.black state
execute if score bw.mode state matches 1 run scoreboard players reset bd.white state
execute if score bw.mode state matches 1 run scoreboard players reset bd.pink state
execute if score bw.mode state matches 1 run function bedwars/during/updateinfo/update
execute if score bw.mode state matches 1 run tellraw @a[tag=bw.player] ["\n   §c§l无床模式§6已启用。\n"]
execute if score bw.mode state matches 2 run tellraw @a[tag=bw.player] ["\n   §a§l全解锁模式§6已启用。\n"]
execute if score bw.mode state matches 3 run tellraw @a[tag=bw.player] ["\n   §d§l经验模式§6已启用。\n"]
execute if score bw.mode state matches 4 run tellraw @a[tag=bw.player] ["\n   §6§l双倍资源§6已启用（生成器速度翻倍，开局每人 10 铁）。\n"]
execute if score bw.mode state matches 5 run tellraw @a[tag=bw.player] ["\n   §a§l职业模式§6已启用（用快捷栏里的「职业栏」右键切换职业）。\n"]
execute if score bw.mode state matches 6 run tellraw @a[tag=bw.player] ["\n   §4§l僵尸潮§6已启用（每 2 分钟各队基地刷一波僵尸）。\n"]
execute if score bw.mode state matches 7 run tellraw @a[tag=bw.player] ["\n   §5§l永久床§6已启用（床无法破坏，重生次数用尽即淘汰）。\n"]
execute if score bw.mode state matches 0 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §d普通"]
execute if score bw.mode state matches 0 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §d普通"]
execute if score bw.mode state matches 0 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §d普通"]
execute if score bw.mode state matches 1 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §c无床"]
execute if score bw.mode state matches 1 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §c无床"]
execute if score bw.mode state matches 1 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §c无床"]
execute if score bw.mode state matches 2 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §e全解锁"]
execute if score bw.mode state matches 2 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §e全解锁"]
execute if score bw.mode state matches 2 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §e全解锁"]
execute if score bw.mode state matches 3 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §d经验模式"]
execute if score bw.mode state matches 3 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §d经验模式"]
execute if score bw.mode state matches 3 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §d经验模式"]
execute if score bw.mode state matches 4 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §6双倍资源"]
execute if score bw.mode state matches 4 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §6双倍资源"]
execute if score bw.mode state matches 4 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §6双倍资源"]
execute if score bw.mode state matches 5 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §a职业模式"]
execute if score bw.mode state matches 5 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §a职业模式"]
execute if score bw.mode state matches 5 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §a职业模式"]
execute if score bw.mode state matches 6 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §4僵尸潮"]
execute if score bw.mode state matches 6 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §4僵尸潮"]
execute if score bw.mode state matches 6 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §4僵尸潮"]
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players display name bw.info1 bw.info ["游戏模式：§a两队§r · §5永久床"]
execute if score bw.mode state matches 7 if score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§d八队§r · §5永久床"]
execute if score bw.mode state matches 7 unless score bw.team.n board matches 2 unless score bw.team.n board matches 8 run scoreboard players display name bw.info1 bw.info ["游戏模式：§b四队§r · §5永久床"]
execute if score bw.mode state matches 2 run function minecraft:bedwars/resets/unlock_all_buffs
function bwr:round/start
function bwr:round/emerald
scoreboard players set bw.state state 1
scoreboard players set bw.event state 0
scoreboard players set bw.event.countdown board 360
bossbar set minigames:bedwars max 360
bossbar set minigames:bedwars name ["\u00a7f\u00a7lBEDWARS 起床战争 \u00a77| \u00a7b钻石\u00a7e速度升级 I: ",{"score":{"name": "bw.event.countdown","objective": "board"},"color":"light_purple"},"\u00a7es"]
scoreboard players display name bw.event bw.info ["即将：\u00a7b钻石升级 I\u00a7r"]
execute store result score bw.event.time tick run bossbar get minigames:bedwars max
scoreboard players operation bw.event.time tick -= bw.event.countdown board
execute store result bossbar minigames:bedwars value run scoreboard players get bw.event.time tick
scoreboard players set bw.set.em board 1500
scoreboard players set bw.set.dm board 900
scoreboard players set bw.half board 2
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.em board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.dm board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.green board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.red board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.blue board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.yellow board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.orange board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.black board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.white board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.ir.pink board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.green board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.red board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.blue board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.yellow board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.orange board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.black board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.white board /= bw.half board
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.gd.pink board /= bw.half board
execute if score bw.mode state matches 6 run scoreboard players set bw.zombie.t board 120
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.green board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.red board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.blue board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.yellow board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.orange board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.black board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.white board 6
execute if score bw.mode state matches 7 run scoreboard players set bw.lives.pink board 6
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.green board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.red board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.blue board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.yellow board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.orange board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.black board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.white board 10
execute if score bw.mode state matches 7 if score bw.team.n board matches 2 run scoreboard players set bw.lives.pink board 10
kill @e[type=item]
execute if score bw.mode state matches 4 run give @a[tag=bw.play] iron_ingot 10
execute if score bw.mode state matches 5 run function minecraft:bedwars/resets/classmode_start
xp set @a[tag=bw.player] 0 levels
xp set @a[tag=bw.player] 0 points
execute if data storage bedwars:maps current{id:"zhongmodi"} run function bwr:end/guard
