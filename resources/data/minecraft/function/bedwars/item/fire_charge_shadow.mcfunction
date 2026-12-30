execute if entity @s[tag=!bw.fb.riding] if entity @e[type=fireball,tag=bw.fb,distance=..4] run tp @s @e[type=fireball,tag=bw.fb,sort=nearest,limit=1]
execute if entity @s[tag=bw.fb.attached] unless entity @s[tag=bw.fb.riding] unless entity @e[type=fireball,tag=bw.fb,distance=..4] run function minecraft:bedwars/item/fire_charge_boom
execute unless entity @s[tag=bw.fb.attached] unless entity @e[type=fireball,tag=bw.fb,distance=..4] run kill @s
