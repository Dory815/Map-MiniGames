execute if score bw.map board > bw.map.count board run scoreboard players set bw.map board 0
execute if score bw.map board matches ..0 run data modify block -299 126 1710 front_text.messages[2] set value "\u00a74[随机地图]"
execute if score bw.map board matches 1.. run function bedwars/mapselector/show_entry_i
