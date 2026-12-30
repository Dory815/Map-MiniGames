function minecraft:bedwars/totalpeople
execute unless score bw.red state matches 1 run return 0
execute if score bd.red state matches 1 run return 0
execute store result storage minecraft:temp info_count int 1 run scoreboard players get bw.red tick
data merge storage minecraft:temp {info_message:"§c红§8 §r红队: §a",info_from:bw.red}
function minecraft:bedwars/during/updateinfo/connect_info with storage minecraft:temp
