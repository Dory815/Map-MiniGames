# Integer thousandths. At 300 levels per emerald, each looted level adds one thousandth.
scoreboard players set #bonus br.calc 0
execute store result score #part br.calc run data get storage bwr:tmp member.kills 500
scoreboard players operation #bonus br.calc += #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.deaths 500
scoreboard players operation #bonus br.calc -= #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.naturalDiamonds 100
scoreboard players operation #bonus br.calc += #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.killLootDiamonds 150
scoreboard players operation #bonus br.calc += #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.naturalEmeralds 200
scoreboard players operation #bonus br.calc += #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.killLootEmeralds 300
scoreboard players operation #bonus br.calc += #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.killLootXp 1
scoreboard players operation #bonus br.calc += #part br.calc
execute store result score #part br.calc run data get storage bwr:tmp member.beds 2000
scoreboard players operation #bonus br.calc += #part br.calc
