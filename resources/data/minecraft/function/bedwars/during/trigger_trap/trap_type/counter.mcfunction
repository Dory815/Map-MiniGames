effect give @s slowness 4 0 true
effect give @a[tag=bw.show.target] speed 4 1 true
effect give @a[tag=bw.show.target] strength 4 0 true
title @a[tag=bw.show.target] title ["§c陷阱被触发"]
title @a[tag=bw.show.target] subtitle ["§f反击陷阱：全队获得速度与力量"]
execute as @a[tag=bw.show.target] at @s run playsound entity.polar_bear.warning player @s ~ ~ ~ 1 0 1
execute at @s run playsound entity.polar_bear.warning player @s ~ ~ ~ 1 0 1
