execute if score #active br.calc matches 1 run scoreboard players operation #end3 br.calc = #clock br.calc
scoreboard players display name bw.yellow bw.info "§e黄§8 §r黄队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §e黄队§c已被淘汰！\n"]
scoreboard players reset bw.yellow state
scoreboard players reset bd.yellow state
execute if data storage bedwars:points current.beds.yellow run function bedwars/resets/beds/remove with storage bedwars:points current.beds.yellow
