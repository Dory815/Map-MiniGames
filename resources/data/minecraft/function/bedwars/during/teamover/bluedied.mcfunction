execute if score #active br.calc matches 1 run scoreboard players operation #end2 br.calc = #clock br.calc
scoreboard players display name bw.blue bw.info "§9蓝§8 §r蓝队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §9蓝队§c已被淘汰！\n"]
scoreboard players reset bw.blue state
scoreboard players reset bd.blue state
execute if data storage bedwars:points current.beds.blue run function bedwars/resets/beds/remove with storage bedwars:points current.beds.blue
