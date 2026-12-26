execute store result score #iron br.calc run clear @s iron_ingot 0
execute unless score #iron br.calc matches 24.. run return run tellraw @s ["§c需要 24 个铁锭。"]
clear @s iron_ingot 24
give @s snowball[item_name="蠹虫雪球",lore=["§7投出后落地召唤一只蠹虫，主动冲向最近的敌人","§7归属你的队伍：不会攻击队友，30 秒后消失"],custom_data={bw_bug:1}] 2
tellraw @s ["§a你购买了 §f蠹虫雪球 §7× 2"]
