scoreboard players set #zoneSize br.calc 179
execute if data storage bedwars:maps current{id:"unnamed"} run scoreboard players set #zoneSize br.calc 347
execute if data storage bedwars:maps current{id:"dappled_forest"} run scoreboard players set #zoneSize br.calc 347
execute if data storage bedwars:maps current{id:"ancient_city"} run scoreboard players set #zoneSize br.calc 211
scoreboard players set #zone br.calc 1
tellraw @a[tag=bw.player] ["§630 秒后开始缩圈！§e每 30 秒一轮，边界移动 10 秒。§c圈外每秒损失 1 颗心，§f最终安全区 20×20。"]
