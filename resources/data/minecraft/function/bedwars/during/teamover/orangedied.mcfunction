execute if score #active br.calc matches 1 run scoreboard players operation #end5 br.calc = #clock br.calc
scoreboard players display name bw.orange bw.info "§6橙§8 §r橙队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §6橙队§c已被淘汰！\n"]
scoreboard players reset bw.orange state
scoreboard players reset bd.orange state
execute if data storage bedwars:points current.beds.orange run function bedwars/resets/beds/remove with storage bedwars:points current.beds.orange
