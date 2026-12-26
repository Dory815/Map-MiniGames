execute store result score #levels br.calc run experience query @s levels
execute unless score #levels br.calc matches 240.. run playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 0 1
execute unless score #levels br.calc matches 240.. run return run tellraw @s ["§c你的资源不够买这个东西！"]
experience add @s -240 levels
give @s stick[item_name="击退棍",lore=["§c死亡后掉落"],enchantments={"minecraft:knockback":2},tooltip_display={hidden_components:["minecraft:can_place_on","minecraft:can_break"]},can_place_on=[{blocks:"#minecraft:bwplace"}],can_break=[{blocks:"#minecraft:bedblocks"}]] 1
tellraw @s ["§a你购买了 §f击退棍 §7× 1"]
