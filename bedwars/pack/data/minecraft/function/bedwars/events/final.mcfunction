scoreboard players set bw.event state 8
scoreboard players set bw.event.countdown board 300
bossbar set minigames:bedwars max 300
bossbar set minigames:bedwars name ["\u00a7f\u00a7lBEDWARS 起床战争 \u00a77| \u00a7c平局: ",{"score":{"name": "bw.event.countdown","objective": "board"},"color":"light_purple"},"\u00a7es"]
scoreboard players display name bw.event bw.info ["即将：\u00a7c平局\u00a7r"]

tellraw @a[tag=bw.player] ["\n§e§lBEDWARS §c最终对决开始！\n"]


execute store result score bw.event.time tick run bossbar get minigames:bedwars max
scoreboard players operation bw.event.time tick -= bw.event.countdown board
execute store result bossbar minigames:bedwars value run scoreboard players get bw.event.time tick
