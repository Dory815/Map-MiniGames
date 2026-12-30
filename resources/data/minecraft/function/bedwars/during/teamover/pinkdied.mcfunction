execute if score #active br.calc matches 1 run scoreboard players operation #end8 br.calc = #clock br.calc
scoreboard players display name bw.pink bw.info "§d粉§8 §r粉队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §d粉队§c已被淘汰！\n"]
scoreboard players reset bw.pink state
scoreboard players reset bd.pink state
execute if data storage bedwars:points current.beds.pink run function bedwars/resets/beds/remove with storage bedwars:points current.beds.pink
