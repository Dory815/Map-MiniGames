$scoreboard players set #next br.calc $(before)
$scoreboard players operation #step br.calc = #delta$(team) br.calc
scoreboard players set #k br.calc 32
scoreboard players operation #step br.calc *= #k br.calc
scoreboard players operation #step br.calc /= #hundred br.calc
scoreboard players operation #next br.calc += #step br.calc
execute if score #next br.calc matches ..849 run scoreboard players set #next br.calc 850
$execute store result storage bwr:live match.players[$(i)].after int 1 run scoreboard players get #next br.calc
function bwr:rating/store with storage bwr:tmp member.key
