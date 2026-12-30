scoreboard players set #zone br.calc 0
title @a[tag=bw.player] title ["\u00a7aBedwars"]
title @a[tag=bw.player] subtitle ["\u00a7fEnjoy the game!"]
execute as @e[tag=diamond,type=marker] at @s run summon minecraft:text_display ~ ~2.8 ~ {Tags:["bedwars","diamond.title"],text:"\u00a7b\u00a7l钻石生成点",CustomNameVisible:0b,billboard:"vertical",see_through:false,view_range:0.4f}
execute as @e[tag=diamond,type=marker] at @s run summon minecraft:text_display ~ ~2.5 ~ {Tags:["bedwars","diamond.subtitle"],text:"To be edited",CustomNameVisible:0b,billboard:"vertical",see_through:false,view_range:0.4f}
execute as @e[tag=emerald,type=marker] at @s run summon minecraft:text_display ~ ~2.8 ~ {Tags:["bedwars","emerald.title"],text:"\u00a72\u00a7l绿宝石生成点",CustomNameVisible:0b,billboard:"vertical",see_through:false,view_range:0.4f}
execute as @e[tag=emerald,type=marker] at @s run summon minecraft:text_display ~ ~2.5 ~ {Tags:["bedwars","emerald.subtitle"],text:"To be edited",CustomNameVisible:0b,billboard:"vertical",see_through:false,view_range:0.4f}
execute as @e[tag=diamond,type=marker] at @s run summon minecraft:armor_stand ~ ~2.5 ~ {Tags:["bedwars","diamond.icon","bedwars.icon"],CustomNameVisible:0b,NoBasePlate:true,NoGravity:true,Invisible:true,Invulnerable:true,equipment:{head:{id:"diamond_block"}},DisabledSlots:4144896,Small:true}
execute as @e[tag=emerald,type=marker] at @s run summon minecraft:armor_stand ~ ~2.5 ~ {Tags:["bedwars","emerald.icon","bedwars.icon"],CustomNameVisible:0b,NoBasePlate:true,NoGravity:true,Invisible:true,Invulnerable:true,equipment:{head:{id:"emerald_block"}},DisabledSlots:4144896,Small:true}
tellraw @a[tag=bw.player] ["§a重置完毕！"]
scoreboard players set bw.reset board 0
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.green]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.blue]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.red]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.yellow]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.orange]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.black]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.white]
team join bw.wait @a[tag=GLOBAL.SPEC,team=bw.pink]
tag @a[tag=GLOBAL.SPEC] remove bw.play
gamemode spectator @a[tag=GLOBAL.SPEC,team=bw.wait]
tag @a[team=bw.wait,tag=!GLOBAL.SPEC] add bw.play
title @a[tag=bw.player] reset
title @a[tag=bw.player] title ["\u00a7eBedwars"]
title @a[tag=bw.player] subtitle ["\u00a7a游戏开始！"]
team modify bw.wait prefix ["",{text:"🛏 旁观",bold:true,color:gray},{text:" | ",color:dark_gray}]
execute if score bw.custom_team board matches 0 run function bedwars/before/selected_team
scoreboard players set bw.team.total board 0
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.red,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.blue,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.yellow,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.green,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.orange,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.black,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.white,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute as @a[team=bw.pink,tag=!GLOBAL.SPEC] run scoreboard players add bw.team.total board 1
execute if score bw.custom_team board matches 1 run function bwr:balance/start
execute unless score bw.custom_team board matches 1 run execute if entity @a[team=bw.wait,tag=!GLOBAL.SPEC] if score bw.team.n board matches 2.. run function minecraft:bedwars/before/distribute_remaining
