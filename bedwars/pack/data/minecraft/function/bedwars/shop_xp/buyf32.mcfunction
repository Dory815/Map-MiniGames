execute store result score #levels br.calc run experience query @s levels
execute unless score #levels br.calc matches 600.. run playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 0 1
execute unless score #levels br.calc matches 600.. run return run tellraw @s ["§c你的资源不够买这个东西！"]
experience add @s -600 levels
give @s minecraft:potion[potion_contents={custom_effects:[{id:"invisibility",duration:600,show_particles:true}]},custom_name={text:"隐身药水",italic:false}]
tellraw @s ["§a你购买了 §f隐身药水 §7× 1"]
