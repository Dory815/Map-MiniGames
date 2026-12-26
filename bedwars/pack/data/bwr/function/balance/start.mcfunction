tag @a remove br.pool
tag @a[team=bw.wait,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.red,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.blue,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.yellow,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.green,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.orange,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.black,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.white,tag=!GLOBAL.SPEC] add br.pool
tag @a[team=bw.pink,tag=!GLOBAL.SPEC] add br.pool
execute unless entity @a[tag=br.pool] run return 0
execute as @a[tag=br.pool] run function bwr:identity
execute store result score #size br.calc if entity @a[tag=br.pool]
scoreboard players operation #teams br.calc = bw.team.n board
scoreboard players operation #teams br.calc < #size br.calc
scoreboard players reset @a[tag=br.pool] br.best
scoreboard players set #assigned br.calc 0
execute store result storage bwr:tmp balance.teams int 1 run scoreboard players get #teams br.calc
execute store result score #assigned br.calc run function bwr:balance/solve with storage bwr:tmp balance
execute unless score #assigned br.calc = #size br.calc run function bwr:balance/fallback
team join bw.red @a[tag=br.pool,scores={br.best=1}]
team join bw.blue @a[tag=br.pool,scores={br.best=2}]
team join bw.yellow @a[tag=br.pool,scores={br.best=3}]
team join bw.green @a[tag=br.pool,scores={br.best=4}]
team join bw.orange @a[tag=br.pool,scores={br.best=5}]
team join bw.black @a[tag=br.pool,scores={br.best=6}]
team join bw.white @a[tag=br.pool,scores={br.best=7}]
team join bw.pink @a[tag=br.pool,scores={br.best=8}]
tag @a[tag=br.pool] remove br.pool
