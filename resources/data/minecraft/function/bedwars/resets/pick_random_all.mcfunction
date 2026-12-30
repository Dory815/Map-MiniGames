execute unless score bw.map.count board matches 1.. run return 0
scoreboard players operation tmp.map.n board = bw.map.count board
execute store result score tmp.map.r board run random value 1..1000000
scoreboard players operation tmp.map.r board %= tmp.map.n board
scoreboard players add tmp.map.r board 1
scoreboard players remove tmp.map.r board 1
execute store result storage bedwars:maps tmp.i int 1 run scoreboard players get tmp.map.r board
function bedwars/resets/pick_index with storage bedwars:maps tmp
scoreboard players set tmp.map.random board 1
