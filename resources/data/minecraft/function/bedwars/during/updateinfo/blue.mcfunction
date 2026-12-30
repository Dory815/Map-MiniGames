function minecraft:bedwars/totalpeople
execute unless score bw.blue state matches 1 run return 0
execute if score bd.blue state matches 1 run return 0
execute store result storage minecraft:temp info_count int 1 run scoreboard players get bw.blue tick
data merge storage minecraft:temp {info_message:"§9蓝§8 §r蓝队: §a",info_from:bw.blue}
function minecraft:bedwars/during/updateinfo/connect_info with storage minecraft:temp
