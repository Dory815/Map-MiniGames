advancement revoke @s only minecraft:bedwars/levitation_feather
execute unless entity @s[tag=bw.player] run return 0
execute if entity @s[gamemode=spectator] run return 0
tag @s remove bw.feather.air
tag @s add bw.feather
effect give @s minecraft:levitation 1 20 true
effect give @s minecraft:slow_falling 3 0 true
playsound minecraft:entity.ender_pearl.throw player @s ~ ~ ~ 1 0.7 1
title @s actionbar ["§b漂浮羽毛：漂浮 XXI 1 秒，缓降至落地"]
