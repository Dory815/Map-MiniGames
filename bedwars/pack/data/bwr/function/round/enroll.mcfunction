scoreboard players set @s br.lootD 0
scoreboard players set @s br.lootE 0
scoreboard players set @s br.lootX 0
scoreboard players set @s br.grantedD 0
scoreboard players set @s br.grantedE 0
function bwr:identity
scoreboard players operation @s br.round = #round br.calc
scoreboard players operation @s br.slot = #size br.calc
scoreboard players add #size br.calc 1
scoreboard players set @s br.beds 0
scoreboard players set @s br.kills 0
scoreboard players set @s br.deaths 0
data modify storage bwr:tmp player set value {beds:0,kills:0,deaths:0,killLootDiamonds:0,killLootEmeralds:0,killLootXp:0,killGrantDiamonds:0,killGrantEmeralds:0}
execute if data storage bwr:live match{collector:2} run data modify storage bwr:tmp player.naturalDiamonds set value 0
execute if data storage bwr:live match{collector:2} run data modify storage bwr:tmp player.naturalEmeralds set value 0
execute if data storage bwr:live match{collector:2} run data modify storage bwr:tmp player.damageBeforeArmor set value 0.0d
data modify storage bwr:tmp player.key set from storage bwr:tmp key
data modify storage bwr:tmp player.uuid set from entity @s UUID
execute store result storage bwr:tmp player.team int 1 run scoreboard players get @s br.team
execute store result storage bwr:tmp player.before double 0.001 run scoreboard players get @s br.milli
execute store result storage bwr:tmp player.beforeMilli int 1 run scoreboard players get @s br.milli
data modify storage bwr:live match.players append from storage bwr:tmp player
scoreboard players operation #strength br.calc = @s br.milli
execute if score @s br.team matches 1 run scoreboard players operation #power1 br.calc += #strength br.calc
execute if score @s br.team matches 1 run scoreboard players add #n1 br.calc 1
execute if score @s br.team matches 2 run scoreboard players operation #power2 br.calc += #strength br.calc
execute if score @s br.team matches 2 run scoreboard players add #n2 br.calc 1
execute if score @s br.team matches 3 run scoreboard players operation #power3 br.calc += #strength br.calc
execute if score @s br.team matches 3 run scoreboard players add #n3 br.calc 1
execute if score @s br.team matches 4 run scoreboard players operation #power4 br.calc += #strength br.calc
execute if score @s br.team matches 4 run scoreboard players add #n4 br.calc 1
execute if score @s br.team matches 5 run scoreboard players operation #power5 br.calc += #strength br.calc
execute if score @s br.team matches 5 run scoreboard players add #n5 br.calc 1
execute if score @s br.team matches 6 run scoreboard players operation #power6 br.calc += #strength br.calc
execute if score @s br.team matches 6 run scoreboard players add #n6 br.calc 1
execute if score @s br.team matches 7 run scoreboard players operation #power7 br.calc += #strength br.calc
execute if score @s br.team matches 7 run scoreboard players add #n7 br.calc 1
execute if score @s br.team matches 8 run scoreboard players operation #power8 br.calc += #strength br.calc
execute if score @s br.team matches 8 run scoreboard players add #n8 br.calc 1
