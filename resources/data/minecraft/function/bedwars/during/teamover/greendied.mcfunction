execute if score #active br.calc matches 1 run scoreboard players operation #end4 br.calc = #clock br.calc
scoreboard players display name bw.green bw.info "§a绿§8 §r绿队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §a绿队§c已被淘汰！\n"]
scoreboard players reset bw.green state
scoreboard players reset bd.green state
execute if data storage bedwars:points current.beds.green run function bedwars/resets/beds/remove with storage bedwars:points current.beds.green
