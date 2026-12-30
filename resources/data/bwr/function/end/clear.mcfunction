kill @e[type=minecraft:shulker_bullet,tag=bwr.end.shot]
execute as @e[type=minecraft:shulker,tag=bwr.end.guard] run data merge entity @s {DeathLootTable:"minecraft:empty"}
kill @e[type=minecraft:shulker,tag=bwr.end.guard]
