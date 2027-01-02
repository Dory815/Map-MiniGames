scoreboard players set #zoneSize br.calc 179
execute if data storage bedwars:maps current{id:"dappled_forest"} run scoreboard players set #zoneSize br.calc 347
execute if data storage bedwars:maps current{id:"ancient_city"} run scoreboard players set #zoneSize br.calc 211
execute if data storage bedwars:maps current{id:"arena_aquarium"} run scoreboard players set #zoneSize br.calc 187
execute if data storage bedwars:maps current{id:"arena_boletum"} run scoreboard players set #zoneSize br.calc 175
execute if data storage bedwars:maps current{id:"arena_chained"} run scoreboard players set #zoneSize br.calc 179
execute if data storage bedwars:maps current{id:"arena_dreamgrove_v2"} run scoreboard players set #zoneSize br.calc 145
execute if data storage bedwars:maps current{id:"arena_frost"} run scoreboard players set #zoneSize br.calc 163
execute if data storage bedwars:maps current{id:"arena_holmgang"} run scoreboard players set #zoneSize br.calc 169
execute if data storage bedwars:maps current{id:"arena_katsu"} run scoreboard players set #zoneSize br.calc 197
execute if data storage bedwars:maps current{id:"arena_lectus"} run scoreboard players set #zoneSize br.calc 129
execute if data storage bedwars:maps current{id:"arena_picnic"} run scoreboard players set #zoneSize br.calc 165
execute if data storage bedwars:maps current{id:"arena_swashbuckle"} run scoreboard players set #zoneSize br.calc 191
scoreboard players set #zone br.calc 1
tellraw @a[tag=bw.player] ["§630 秒后开始缩圈！§e每 30 秒一轮，通常持续 10 秒。§c圈外每秒损失 1 颗心。\n§6最后一轮持续 20 秒，移向随机地表并上下收缩至 20×20×10。§6橙色为下界，§b蓝色为上界。"]
