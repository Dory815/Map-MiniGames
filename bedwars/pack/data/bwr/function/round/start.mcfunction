execute if score #active br.calc matches 1 run function bwr:round/abort
scoreboard players add #round br.calc 1
scoreboard players set #active br.calc 1
scoreboard players set #clock br.calc 0
scoreboard players set #size br.calc 0
scoreboard players set #teams br.calc 0
data modify storage bwr:live match set value {schema:2,ratingVersion:7,players:[],teams:{},mode:0,map:0,custom:0,delayedEmerald:0,winner:0,status:'playing'}
execute store result storage bwr:live match.id int 1 run scoreboard players get #round br.calc
execute store result storage bwr:live match.mode int 1 run scoreboard players get bw.mode state
execute store result storage bwr:live match.map int 1 run scoreboard players get bw.map board
execute if data storage bedwars:maps current{id:"zhongmodi"} run data modify storage bwr:live match.mapName set value "终末地"
execute if data storage bedwars:maps current.title run data modify storage bwr:live match.mapName set from storage bedwars:maps current.title
execute store result storage bwr:live match.custom int 1 run scoreboard players get bw.custom_team board
execute store result storage bwr:live match.teamSlots int 1 run scoreboard players get bw.team.n board
execute store result storage bwr:live match.delayedEmerald int 1 run scoreboard players get #delay br.calc
scoreboard players set #n1 br.calc 0
scoreboard players set #power1 br.calc 0
scoreboard players set #end1 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.red] br.team 1
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.red] run function bwr:round/enroll
execute if score #n1 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n2 br.calc 0
scoreboard players set #power2 br.calc 0
scoreboard players set #end2 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.blue] br.team 2
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.blue] run function bwr:round/enroll
execute if score #n2 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n3 br.calc 0
scoreboard players set #power3 br.calc 0
scoreboard players set #end3 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.yellow] br.team 3
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.yellow] run function bwr:round/enroll
execute if score #n3 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n4 br.calc 0
scoreboard players set #power4 br.calc 0
scoreboard players set #end4 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.green] br.team 4
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.green] run function bwr:round/enroll
execute if score #n4 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n5 br.calc 0
scoreboard players set #power5 br.calc 0
scoreboard players set #end5 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.orange] br.team 5
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.orange] run function bwr:round/enroll
execute if score #n5 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n6 br.calc 0
scoreboard players set #power6 br.calc 0
scoreboard players set #end6 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.black] br.team 6
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.black] run function bwr:round/enroll
execute if score #n6 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n7 br.calc 0
scoreboard players set #power7 br.calc 0
scoreboard players set #end7 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.white] br.team 7
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.white] run function bwr:round/enroll
execute if score #n7 br.calc matches 1.. run scoreboard players add #teams br.calc 1
scoreboard players set #n8 br.calc 0
scoreboard players set #power8 br.calc 0
scoreboard players set #end8 br.calc 2147483647
scoreboard players set @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.pink] br.team 8
execute as @a[tag=bw.play,tag=!GLOBAL.SPEC,team=bw.pink] run function bwr:round/enroll
execute if score #n8 br.calc matches 1.. run scoreboard players add #teams br.calc 1
execute if score #size br.calc matches 0 run return run function bwr:round/abort
scoreboard players operation #typical br.calc = #size br.calc
scoreboard players operation #typical br.calc /= #teams br.calc
scoreboard players operation #power1 br.calc /= #typical br.calc
scoreboard players operation #power1 br.calc /= #thousand br.calc
scoreboard players operation #power2 br.calc /= #typical br.calc
scoreboard players operation #power2 br.calc /= #thousand br.calc
scoreboard players operation #power3 br.calc /= #typical br.calc
scoreboard players operation #power3 br.calc /= #thousand br.calc
scoreboard players operation #power4 br.calc /= #typical br.calc
scoreboard players operation #power4 br.calc /= #thousand br.calc
scoreboard players operation #power5 br.calc /= #typical br.calc
scoreboard players operation #power5 br.calc /= #thousand br.calc
scoreboard players operation #power6 br.calc /= #typical br.calc
scoreboard players operation #power6 br.calc /= #thousand br.calc
scoreboard players operation #power7 br.calc /= #typical br.calc
scoreboard players operation #power7 br.calc /= #thousand br.calc
scoreboard players operation #power8 br.calc /= #typical br.calc
scoreboard players operation #power8 br.calc /= #thousand br.calc
