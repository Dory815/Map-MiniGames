execute if data storage bedwars:points tmp.item.text run function bedwars/resets/points/spawn_shop with storage bedwars:points tmp.item
execute unless data storage bedwars:points tmp.item.text if data storage bedwars:points tmp.item.team run function bedwars/resets/points/spawn_marker_team with storage bedwars:points tmp.item
execute unless data storage bedwars:points tmp.item.text unless data storage bedwars:points tmp.item.team run function bedwars/resets/points/spawn_marker with storage bedwars:points tmp.item
