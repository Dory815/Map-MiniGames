execute if entity @s[tag=!bw.bug.riding] if entity @e[type=snowball,tag=bw.bug,distance=..4] run tp @s @e[type=snowball,tag=bw.bug,sort=nearest,limit=1]
execute if entity @s[tag=bw.bug.attached] unless entity @s[tag=bw.bug.riding] unless entity @e[type=snowball,tag=bw.bug,distance=..4] run function minecraft:bedwars/item/bug_spawn
execute unless entity @s[tag=bw.bug.attached] unless entity @e[type=snowball,tag=bw.bug,distance=..4] run kill @s
