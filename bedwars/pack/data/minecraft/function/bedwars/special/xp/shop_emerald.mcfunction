execute store result score #levels br.calc run experience query @s levels
execute unless score #levels br.calc matches 300.. run playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 0 1
execute unless score #levels br.calc matches 300.. run return run tellraw @s ["§c你的资源不够买这个东西！"]
experience add @s -300 levels
give @s emerald[can_place_on=[{blocks:"#minecraft:bwplace"}],tooltip_display={hidden_components:["minecraft:can_place_on","minecraft:can_break"]},can_break=[{blocks:"#minecraft:bedblocks"}],custom_data={xp:-1},lore=['\u00a77用于分享给团队成员']] 1
tellraw @s ["§a你购买了 §f绿宝石 §7× 1"]
