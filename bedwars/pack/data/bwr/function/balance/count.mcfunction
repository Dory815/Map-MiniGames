$scoreboard players add #$(old)_$(new) br.pairs 0
$scoreboard players operation #repeats br.calc += #$(old)_$(new) br.pairs
$scoreboard players add #$(old)_$(new) br.pairs 1
