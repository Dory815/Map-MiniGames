tag @s remove bw.was_killed
tag @s remove bw.died_because_out_of_world
tp @s -302 118 1710
gamemode spectator @s
clear @s
tag @s remove bw.triggeredtrap
scoreboard players reset @s bw.track.pick
execute if score @s bw.pickaxe matches 2.. run scoreboard players remove @s bw.pickaxe 1
execute if score @s bw.axe matches 2.. run scoreboard players remove @s bw.axe 1
execute if score bd.red state matches 1.. as @s[team=bw.red] run tag @s add bw.fhing
execute if score bd.blue state matches 1.. as @s[team=bw.blue] run tag @s add bw.fhing
execute if score bd.yellow state matches 1.. as @s[team=bw.yellow] run tag @s add bw.fhing
execute if score bd.green state matches 1.. as @s[team=bw.green] run tag @s add bw.fhing
execute if score bd.orange state matches 1.. as @s[team=bw.orange] run tag @s add bw.fhing
execute if score bd.black state matches 1.. as @s[team=bw.black] run tag @s add bw.fhing
execute if score bd.white state matches 1.. as @s[team=bw.white] run tag @s add bw.fhing
execute if score bd.pink state matches 1.. as @s[team=bw.pink] run tag @s add bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.red] if score bw.lives.red board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.blue] if score bw.lives.blue board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.yellow] if score bw.lives.yellow board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.orange] if score bw.lives.orange board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.black] if score bw.lives.black board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.white] if score bw.lives.white board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.pink] if score bw.lives.pink board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.green] if score bw.lives.green board matches ..0 run tag @s remove bw.fhing
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.red] run scoreboard players remove bw.lives.red board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.blue] run scoreboard players remove bw.lives.blue board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.yellow] run scoreboard players remove bw.lives.yellow board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.orange] run scoreboard players remove bw.lives.orange board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.black] run scoreboard players remove bw.lives.black board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.white] run scoreboard players remove bw.lives.white board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.pink] run scoreboard players remove bw.lives.pink board 1
execute if score bw.mode state matches 7 as @s[tag=bw.fhing,team=bw.green] run scoreboard players remove bw.lives.green board 1
execute if score bw.mode state matches 3 as @s[tag=bw.fhing] at @s run function minecraft:bedwars/special/xp_died
scoreboard players set @s[tag=bw.fhing] player.board 6
execute as @s[tag=bw.fhing,team=bw.red] if score bw.respawn.red board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.red] if score bw.respawn.red board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.blue] if score bw.respawn.blue board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.blue] if score bw.respawn.blue board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.yellow] if score bw.respawn.yellow board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.orange] if score bw.respawn.orange board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.black] if score bw.respawn.black board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.white] if score bw.respawn.white board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.pink] if score bw.respawn.pink board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.yellow] if score bw.respawn.yellow board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.orange] if score bw.respawn.orange board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.black] if score bw.respawn.black board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.white] if score bw.respawn.white board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.pink] if score bw.respawn.pink board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=bw.fhing,team=bw.green] if score bw.respawn.green board matches 1 run scoreboard players set @s player.board 4
execute as @s[tag=bw.fhing,team=bw.green] if score bw.respawn.green board matches 2 run scoreboard players set @s player.board 2
execute as @s[tag=!bw.fhing] at @s run tag @s remove bw.play
execute as @s[tag=!bw.fhing] at @s run tellraw @s ["§c你已被淘汰！"]
execute as @s[tag=!bw.fhing] at @s run function minecraft:bedwars/during/player/out
execute as @s[tag=!bw.play] run function minecraft:bedwars/during/updateinfo/update
