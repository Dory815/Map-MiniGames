##
## Datapack Upgrader v1.0.2 by wifi_left
## If you encounter a problem, make an issue on https://github.com/wifi-left/Datapack-Upgrader
## 
execute as @s at @s store result score @s bw.tmp.ir run clear @s iron_ingot 0
execute as @s at @s store result score @s bw.tmp.gd run clear @s gold_ingot 0
execute as @s at @s store result score @s bw.tmp.em run clear @s emerald 0

execute as @s at @s store result score @s bw.tmp.dm run clear @s diamond 0
## Buy.-18
tellraw @s[scores={bw.axe=2..}] ["§c你已经购买过这个东西了！"]
playsound minecraft:entity.enderman.teleport player @s[scores={bw.axe=2..}] ~ ~ ~ 1 0 1
tellraw @s[scores={bw.axe=..0}] ["§c你需要先购买上一级斧子！"]
playsound minecraft:entity.enderman.teleport player @s[scores={bw.axe=..0}] ~ ~ ~ 1 0 1
execute if score @s[scores={bw.axe=1..1}] bw.tmp.ir matches 20.. run clear @s iron_ingot 20
execute unless score @s[scores={bw.axe=1..1}] bw.tmp.ir matches 20.. run tellraw @s ["§c你的资源不够买这个东西！"]
execute unless score @s[scores={bw.axe=1..1}] bw.tmp.ir matches 20.. run playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 0 1
execute if score @s[scores={bw.axe=1..1}] bw.tmp.ir matches 20.. run tellraw @s ["§a已解锁 §f铁斧 §7（永久，死亡后降级）"]
execute if score @s[scores={bw.axe=1..1}] bw.tmp.ir matches 20.. run function bwr:tools/replace {old:'wooden_axe',new:'iron_axe[attribute_modifiers=[{type:"attack_damage",slot:"any",id:"uuid_7777842599633879",amount:2d,operation:"add_value"}],tooltip_display={hidden_components:[attribute_modifiers,enchantments,unbreakable,can_place_on,can_break]},enchantments={"minecraft:efficiency":1s},unbreakable={},custom_data={bw:1},can_place_on=[{blocks:"#minecraft:bwplace"}],can_break=[{blocks:"#minecraft:bedblocks"}]]'}
execute if score @s[scores={bw.axe=1..1}] bw.tmp.ir matches 20.. run scoreboard players set @s bw.axe 2
