# Preserve the original whole-point placement adjustment.
$scoreboard players operation #step br.calc = #delta$(team) br.calc
scoreboard players set #k br.calc 32
scoreboard players operation #step br.calc *= #k br.calc
scoreboard players operation #step br.calc /= #hundred br.calc
$execute store result storage bwr:live match.players[$(i)].resultDelta int 1 run scoreboard players get #step br.calc
