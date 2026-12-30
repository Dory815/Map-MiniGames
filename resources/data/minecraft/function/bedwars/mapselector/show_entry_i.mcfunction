scoreboard players operation tmp.map.idx board = bw.map board
scoreboard players remove tmp.map.idx board 1
execute store result storage bedwars:mapsel i int 1 run scoreboard players get tmp.map.idx board
function bedwars/mapselector/show_entry_pick with storage bedwars:mapsel
