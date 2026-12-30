scoreboard players set @a[tag=bw.play] bw.class 0
execute as @a[tag=bw.play] run function minecraft:bedwars/item/give_class_pick
tellraw @a[tag=bw.play] ["§a职业模式：右键「职业选择」道具选职业，§f选完才会发装备"]
