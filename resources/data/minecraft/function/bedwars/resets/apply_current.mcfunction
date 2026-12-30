execute if data storage bedwars:maps current{id:"ancient_city"} run function bwr:city/register
execute if data storage bedwars:maps current{id:"zhongmodi"} run function bwr:end/register
$data modify storage bedwars:points current set from storage bedwars:points maps.$(id)
execute if data storage bedwars:maps current{id:"zhongmodi"} if score bw.mode state matches 3 run function bwr:end/xp
$data modify storage bedwars:points current.maxteams set value $(teams)
