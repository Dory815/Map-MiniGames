fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 minecraft:slime_block keep
bwrating brake
summon marker ~ ~-1 ~ {Tags:["bw.pf","bw.pf.new"]}
scoreboard players set @e[tag=bw.pf.new] bw.pf.t 15
tag @e[tag=bw.pf.new] remove bw.pf.new
playsound minecraft:block.slime_block.place player @s ~ ~ ~ 1 1
title @s actionbar ["§a救援平台已展开 §7（15 秒后自动收回）"]
