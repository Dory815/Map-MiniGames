function minecraft:bedwars/totalpeople
execute unless score bw.green state matches 1 run return 0
execute if score bd.green state matches 1 run return 0
execute store result storage minecraft:temp info_count int 1 run scoreboard players get bw.green tick
data merge storage minecraft:temp {info_message:"§a绿§8 §r绿队: §a",info_from:bw.green}
function minecraft:bedwars/during/updateinfo/connect_info with storage minecraft:temp
