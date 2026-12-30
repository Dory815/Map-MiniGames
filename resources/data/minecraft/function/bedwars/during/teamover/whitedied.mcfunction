execute if score #active br.calc matches 1 run scoreboard players operation #end7 br.calc = #clock br.calc
scoreboard players display name bw.white bw.info "§f白§8 §r白队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §f白队§c已被淘汰！\n"]
scoreboard players reset bw.white state
scoreboard players reset bd.white state
execute if data storage bedwars:points current.beds.white run function bedwars/resets/beds/remove with storage bedwars:points current.beds.white
