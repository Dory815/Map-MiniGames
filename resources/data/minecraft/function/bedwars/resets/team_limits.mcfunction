scoreboard players set bw.team.n board 4
execute if score bw.teamcount state matches 2 run scoreboard players set bw.team.n board 2
execute if score bw.teamcount state matches 8 run scoreboard players set bw.team.n board 8
execute if score bw.teamcount state matches -1 if data storage bedwars:points current.maxteams store result score bw.team.n board run data get storage bedwars:points current.maxteams
execute if score bw.teamcount state matches -1 if score bw.team.n board matches ..0 run scoreboard players set bw.team.n board 4
scoreboard players set tmp.team.max board 0
execute store result score tmp.team.max board run data get storage bedwars:points current.maxteams
execute if score tmp.team.max board matches 1.. if score bw.team.n board > tmp.team.max board run scoreboard players operation bw.team.n board = tmp.team.max board
