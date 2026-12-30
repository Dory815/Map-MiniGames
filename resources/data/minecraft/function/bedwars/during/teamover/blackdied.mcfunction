execute if score #active br.calc matches 1 run scoreboard players operation #end6 br.calc = #clock br.calc
scoreboard players display name bw.black bw.info "§0黑§8 §r黑队: §c§l✗"
tellraw @a[tag=bw.player] ["\n§r§l团灭 > §0黑队§c已被淘汰！\n"]
scoreboard players reset bw.black state
scoreboard players reset bd.black state
execute if data storage bedwars:points current.beds.black run function bedwars/resets/beds/remove with storage bedwars:points current.beds.black
