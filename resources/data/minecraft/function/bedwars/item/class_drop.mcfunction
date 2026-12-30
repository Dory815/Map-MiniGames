execute unless entity @s[tag=bw.player] run return 0
scoreboard players reset @s bw.class.drop
scoreboard players reset @s bw.class.tmp
execute store success score @s bw.class.tmp run kill @e[type=item,distance=..4,sort=nearest,limit=1,nbt={Item:{components:{"minecraft:custom_data":{bw_class_pick:true}}}}]
execute if score @s bw.class.tmp matches 1 run function minecraft:bedwars/item/give_class_pick
execute if score @s bw.class.tmp matches 1 run tellraw @s ["§7「职业选择」道具不能丢弃。"]
scoreboard players reset @s bw.class.tmp
