tag @e[tag=bw.track.target] remove bw.track.target
tag @e[tag=bw.track.holder] remove bw.track.holder
tag @s add bw.track.holder
$tag @a[team=bw.$(team),tag=bw.play,tag=!bw.track.holder,sort=nearest,limit=1] add bw.track.target
$execute unless entity @e[tag=bw.track.target,limit=1] run title @s actionbar ["$(label) §7- §f无人在线"]
execute if entity @e[tag=bw.track.target,limit=1] run function minecraft:bedwars/item/track/distance
$execute if entity @e[tag=bw.track.target,limit=1] run title @s actionbar ["$(label) §f",{"selector":"@e[tag=bw.track.target,limit=1]"},{"text":" §a"},{"score":{"name":"bw.track.dist","objective":"board"}},{"text":"m"}]
tag @e[tag=bw.track.target] remove bw.track.target
tag @s remove bw.track.holder
