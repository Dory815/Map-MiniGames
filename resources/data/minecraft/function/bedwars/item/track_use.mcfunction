advancement revoke @s only minecraft:bedwars/track_select
execute unless entity @s[tag=bw.player] run return 0
execute if entity @s[gamemode=spectator] run return 0
function minecraft:bedwars/item/give_track_select
dialog show @s minecraft:bedwars/track
