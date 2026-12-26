scoreboard players reset * br.pairs
scoreboard players set #repeats br.calc 0
scoreboard players set @a[tag=br.pool] br.work 0
execute store result score #i br.calc run random value 0..7
scoreboard players set #red br.calc 0
scoreboard players set #blue br.calc 0
scoreboard players set #yellow br.calc 0
scoreboard players set #green br.calc 0
scoreboard players set #orange br.calc 0
scoreboard players set #black br.calc 0
scoreboard players set #white br.calc 0
scoreboard players set #pink br.calc 0
execute as @a[tag=br.pool,sort=random] run function bwr:balance/assign
scoreboard players set #max br.calc -2147483647
scoreboard players set #min br.calc 2147483647
execute if score #teams br.calc matches 1.. run scoreboard players operation #min br.calc < #red br.calc
execute if score #teams br.calc matches 1.. run scoreboard players operation #max br.calc > #red br.calc
execute if score #teams br.calc matches 2.. run scoreboard players operation #min br.calc < #blue br.calc
execute if score #teams br.calc matches 2.. run scoreboard players operation #max br.calc > #blue br.calc
execute if score #teams br.calc matches 3.. run scoreboard players operation #min br.calc < #yellow br.calc
execute if score #teams br.calc matches 3.. run scoreboard players operation #max br.calc > #yellow br.calc
execute if score #teams br.calc matches 4.. run scoreboard players operation #min br.calc < #green br.calc
execute if score #teams br.calc matches 4.. run scoreboard players operation #max br.calc > #green br.calc
execute if score #teams br.calc matches 5.. run scoreboard players operation #min br.calc < #orange br.calc
execute if score #teams br.calc matches 5.. run scoreboard players operation #max br.calc > #orange br.calc
execute if score #teams br.calc matches 6.. run scoreboard players operation #min br.calc < #black br.calc
execute if score #teams br.calc matches 6.. run scoreboard players operation #max br.calc > #black br.calc
execute if score #teams br.calc matches 7.. run scoreboard players operation #min br.calc < #white br.calc
execute if score #teams br.calc matches 7.. run scoreboard players operation #max br.calc > #white br.calc
execute if score #teams br.calc matches 8.. run scoreboard players operation #min br.calc < #pink br.calc
execute if score #teams br.calc matches 8.. run scoreboard players operation #max br.calc > #pink br.calc
scoreboard players operation #max br.calc -= #min br.calc
scoreboard players operation #max br.calc /= #typical br.calc
execute store result score #noise br.calc run random value 0..24
execute if score #repeats br.calc matches 9.. run scoreboard players set #repeats br.calc 8
scoreboard players operation #noise br.calc += #repeats br.calc
scoreboard players operation #noise br.calc *= #thousand br.calc
scoreboard players operation #max br.calc += #noise br.calc
execute if score #max br.calc < #lowest br.calc as @a[tag=br.pool] run scoreboard players operation @s br.best = @s br.work
scoreboard players operation #lowest br.calc < #max br.calc
scoreboard players remove #tries br.calc 1
execute if score #tries br.calc matches 1.. run function bwr:balance/trial
