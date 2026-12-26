# Reset the old numeric selection once when upgrading from the previous pool.
execute if data storage bedwars:maps list[{id:"unnamed"}] run scoreboard players set bw.map board 0
execute if score bw.map board matches 18.. run scoreboard players set bw.map board 0
function bwr:cleanup_v10
data modify storage bedwars:maps list set value [{"id":"mogu","name":"§c蘑菇岛","teams":4,"title":"蘑菇岛"},{"id":"space","name":"§2奇怪的环保太空船","teams":4,"title":"奇怪的环保太空船"},{"id":"special1","name":"§d迷途岛","teams":4,"title":"迷途岛"},{"id":"shenjing","name":"§d樱花木船","teams":4,"title":"樱花木船"},{"id":"dappled_forest","name":"§a斑驳森林","teams":8,"title":"斑驳森林"}]
function bwr:end/register
function bwr:city/register
function bwr:arenas/register
function bedwars/maps/rebuild
