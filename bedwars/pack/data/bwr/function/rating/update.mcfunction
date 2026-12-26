# Preserve the original whole-point placement adjustment.
$scoreboard players operation #step br.calc = #delta$(team) br.calc
scoreboard players set #k br.calc 32
scoreboard players operation #step br.calc *= #k br.calc
scoreboard players operation #step br.calc /= #hundred br.calc
$execute store result storage bwr:live match.players[$(i)].resultDelta int 1 run scoreboard players get #step br.calc
execute unless data storage bwr:tmp member.beforeMilli run function bwr:rating/legacy_round with storage bwr:tmp member
execute store result score #next br.calc run data get storage bwr:tmp member.beforeMilli
scoreboard players operation #step br.calc *= #thousand br.calc
scoreboard players operation #next br.calc += #step br.calc
function bwr:rating/performance
$execute store result storage bwr:live match.players[$(i)].performanceDelta double 0.001 run scoreboard players get #bonus br.calc
scoreboard players operation #next br.calc += #bonus br.calc
execute if score #next br.calc matches ..49999 run scoreboard players set #next br.calc 50000
$execute store result storage bwr:live match.players[$(i)].after double 0.001 run scoreboard players get #next br.calc
function bwr:rating/store with storage bwr:tmp member.key
