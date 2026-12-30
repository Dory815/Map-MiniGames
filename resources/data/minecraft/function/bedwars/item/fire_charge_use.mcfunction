advancement revoke @s only minecraft:bedwars/fire_charge
execute unless entity @s[tag=bw.player] run return 0
execute if entity @s[gamemode=spectator] run return 0
function minecraft:bedwars/item/fire_charge_launch
