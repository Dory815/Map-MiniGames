scoreboard objectives add bw.tmp.dm dummy
scoreboard objectives add bw.tmp.gd dummy
scoreboard objectives add bw.tmp.ir dummy
scoreboard objectives add bw.tmp.em dummy
scoreboard objectives add bw.pf.t dummy
scoreboard objectives add bw.tmp.x dummy
scoreboard objectives add bw.tmp.y dummy
scoreboard objectives add bw.tmp.z dummy
scoreboard objectives add bw.tmp.ok dummy
scoreboard objectives add br.lootD dummy
scoreboard objectives add br.lootE dummy
scoreboard objectives add br.lootX dummy
scoreboard objectives add br.grantedD dummy
scoreboard objectives add br.grantedE dummy
scoreboard objectives add br.lootD0 dummy
scoreboard objectives add br.lootE0 dummy
scoreboard objectives add br.lootX0 dummy
scoreboard objectives add br.calc dummy
scoreboard objectives add br.pairs dummy
scoreboard objectives add br.rating dummy
scoreboard objectives add br.milli dummy
scoreboard objectives add br.round dummy
scoreboard objectives add br.slot dummy
scoreboard objectives add br.team dummy
scoreboard objectives add br.best dummy
scoreboard objectives add br.work dummy
scoreboard objectives add br.beds dummy
scoreboard objectives add br.kills dummy
scoreboard objectives add br.deaths dummy
scoreboard players set #two br.calc 2
scoreboard players set #eight br.calc 8
scoreboard players set #hundred br.calc 100
scoreboard players set #thousand br.calc 1000
execute unless data storage bwr:db players run data modify storage bwr:db players set value {}
execute unless data storage bwr:history matches run data modify storage bwr:history matches set value []
execute if score #active br.calc matches 1 unless data storage bwr:live match{schema:2} run function bwr:round/upgrade_abort
bwrating migrate
execute as @a run function bwr:identity
data modify storage bwr:live packVersion set value "2.0.0"
function minecraft:bedwars/maps/config
