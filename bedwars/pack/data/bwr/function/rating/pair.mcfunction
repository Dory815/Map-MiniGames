$execute if score #n$(a) br.calc matches 0 run return 0
$scoreboard players operation #expected br.calc = #power$(a) br.calc
$scoreboard players operation #expected br.calc -= #power$(b) br.calc
scoreboard players operation #expected br.calc /= #eight br.calc
scoreboard players add #expected br.calc 50
execute if score #expected br.calc matches ..4 run scoreboard players set #expected br.calc 5
execute if score #expected br.calc matches 96.. run scoreboard players set #expected br.calc 95
scoreboard players set #result br.calc 50
$execute if score #end$(a) br.calc > #end$(b) br.calc run scoreboard players set #result br.calc 100
$execute if score #end$(a) br.calc < #end$(b) br.calc run scoreboard players set #result br.calc 0
scoreboard players operation #result br.calc -= #expected br.calc
scoreboard players operation #total br.calc += #result br.calc
