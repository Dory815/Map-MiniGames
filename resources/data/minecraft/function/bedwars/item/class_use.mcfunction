advancement revoke @s only minecraft:bedwars/class_select
execute unless entity @s[tag=bw.player] run return 0
execute if entity @s[gamemode=spectator] run return 0
function minecraft:bedwars/item/give_class_pick
dialog show @s minecraft:bedwars/class
