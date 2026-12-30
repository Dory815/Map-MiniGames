function minecraft:bedwars/before/build_team_seed
data modify storage bedwars:temp dist set value {players:"@a[team=bw.wait,tag=!GLOBAL.SPEC]"}
data modify storage bedwars:temp dist.seed set from storage bedwars:temp team_seed
execute store result storage bedwars:temp dist.total int 1 run scoreboard players get bw.team.total board
function minecraft:bedwars/before/distribute_seeded with storage bedwars:temp dist
