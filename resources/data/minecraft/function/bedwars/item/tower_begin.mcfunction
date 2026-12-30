execute unless entity @s[tag=bw.tower.f0] unless entity @s[tag=bw.tower.f1] unless entity @s[tag=bw.tower.f2] unless entity @s[tag=bw.tower.f3] run tag @s add bw.tower.f0
scoreboard players set @s board 0
tag @s remove bw.tower.spawn
tag @s add bw.tower.building
playsound minecraft:block.wool.place block @a ~ ~ ~ 1 1
