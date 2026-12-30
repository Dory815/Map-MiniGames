effect give @s glowing 10 0 true
title @a[tag=bw.show.target] title ["§c警报：敌人进入基地"]
title @a[tag=bw.show.target] subtitle ["§f触发者：",{"selector":"@s"}]
execute as @a[tag=bw.show.target] at @s run playsound block.bell.use player @s ~ ~ ~ 1 0.6 1
execute at @s run playsound block.bell.use player @s ~ ~ ~ 1 0.6 1
