scoreboard players set tmp.map.random board 0
execute if score bw.teamcount state matches 8 if score bw.map.count8 board matches 1.. run function bedwars/resets/pick_random8
execute if score bw.teamcount state matches 8 if score bw.map.count8 board matches 1.. run scoreboard players set tmp.map.random board 1
execute if score tmp.map.random board matches 0 run function bedwars/resets/pick_random_all
