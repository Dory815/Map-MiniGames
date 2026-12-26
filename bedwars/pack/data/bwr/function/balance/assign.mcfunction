scoreboard players operation #i br.calc %= #teams br.calc
scoreboard players add #i br.calc 1
scoreboard players operation @s br.work = #i br.calc
scoreboard players operation #strength br.calc = @s br.rating
scoreboard players remove #strength br.calc 800
execute if score #i br.calc matches 1 run scoreboard players operation #red br.calc += #strength br.calc
execute if score #i br.calc matches 2 run scoreboard players operation #blue br.calc += #strength br.calc
execute if score #i br.calc matches 3 run scoreboard players operation #yellow br.calc += #strength br.calc
execute if score #i br.calc matches 4 run scoreboard players operation #green br.calc += #strength br.calc
execute if score #i br.calc matches 5 run scoreboard players operation #orange br.calc += #strength br.calc
execute if score #i br.calc matches 6 run scoreboard players operation #black br.calc += #strength br.calc
execute if score #i br.calc matches 7 run scoreboard players operation #white br.calc += #strength br.calc
execute if score #i br.calc matches 8 run scoreboard players operation #pink br.calc += #strength br.calc

execute if score @s br.round = #round br.calc run function bwr:balance/previous
