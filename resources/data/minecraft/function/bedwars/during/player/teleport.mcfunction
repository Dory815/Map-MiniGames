title @s clear
tag @s remove bw.fhing
tag @s remove bw.scrolling
clear @s
execute unless function bedwars/during/player/onlytpspawn run return run tellraw @s "\n\u00a78[你已离开起床战争，已取消复活]\n"
effect give @s resistance 3 25 true
tellraw @s ["§e你已经重生！你拥有 \u00a7c3s\u00a7e 出生保护时间。"]
gamemode adventure @s
scoreboard players reset @s player.board
execute if score bw.mode state matches 5 run function minecraft:bedwars/item/give_class_pick
execute if score bw.mode state matches 5 run tellraw @s ["§7右键手里的「职业选择」道具选职业，选完才会发装备"]
