scoreboard players set bw.map.count board 0
execute if data storage bedwars:maps list[0] store result score bw.map.count board run data get storage bedwars:maps list
data modify storage bedwars:maps list8 set value []
scoreboard players set tmp.map.i board 0
function bedwars/maps/filter8
scoreboard players set bw.map.count8 board 0
execute if data storage bedwars:maps list8[0] store result score bw.map.count8 board run data get storage bedwars:maps list8
