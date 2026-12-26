$execute store result storage bwr:live match.teams."$(t)".size int 1 run scoreboard players get #n$(t) br.calc
$execute if score #end$(t) br.calc matches ..2147483646 store result storage bwr:live match.teams."$(t)".eliminated int 1 run scoreboard players get #end$(t) br.calc
execute if data storage bwr:live match{ratingVersion:7} run return 1
$scoreboard players set #self br.calc $(t)
scoreboard players set #total br.calc 0
$execute unless score #self br.calc matches 1 if score #n1 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:1}
$execute unless score #self br.calc matches 2 if score #n2 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:2}
$execute unless score #self br.calc matches 3 if score #n3 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:3}
$execute unless score #self br.calc matches 4 if score #n4 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:4}
$execute unless score #self br.calc matches 5 if score #n5 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:5}
$execute unless score #self br.calc matches 6 if score #n6 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:6}
$execute unless score #self br.calc matches 7 if score #n7 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:7}
$execute unless score #self br.calc matches 8 if score #n8 br.calc matches 1.. run function bwr:rating/pair {a:$(t),b:8}
scoreboard players operation #opponents br.calc = #teams br.calc
scoreboard players remove #opponents br.calc 1
execute if score #opponents br.calc matches 1.. run scoreboard players operation #total br.calc /= #opponents br.calc
$scoreboard players operation #delta$(t) br.calc = #total br.calc
