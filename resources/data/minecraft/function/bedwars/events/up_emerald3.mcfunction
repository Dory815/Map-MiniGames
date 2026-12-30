scoreboard players set bw.set.em board 900
execute if score bw.mode state matches 4 run scoreboard players operation bw.set.em board /= bw.half board
scoreboard players set bw.event state 6
scoreboard players set bw.event.countdown board 120
bossbar set minigames:bedwars max 120
bossbar set minigames:bedwars name ["\u00a7f\u00a7lBEDWARS 起床战争 \u00a77| \u00a7c床破坏: ",{"score":{"name": "bw.event.countdown","objective": "board"},"color":"light_purple"},"\u00a7es"]
scoreboard players display name bw.event bw.info ["即将：\u00a7c床破坏\u00a7r"]
tellraw @a[tag=bw.player] ["§a绿宝石§e生成变快。§8（升级 III）"]
execute store result score bw.event.time tick run bossbar get minigames:bedwars max
scoreboard players operation bw.event.time tick -= bw.event.countdown board
execute store result bossbar minigames:bedwars value run scoreboard players get bw.event.time tick
