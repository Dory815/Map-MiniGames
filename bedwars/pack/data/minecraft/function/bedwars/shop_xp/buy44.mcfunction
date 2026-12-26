execute store result score #levels br.calc run experience query @s levels
execute unless score #levels br.calc matches 60.. run playsound minecraft:entity.enderman.teleport player @s ~ ~ ~ 1 0 1
execute unless score #levels br.calc matches 60.. run return run tellraw @s ["§c你的资源不够买这个东西！"]
experience add @s -60 levels
give @s blaze_powder[item_model="fire_charge",item_name="火焰弹",consumable={consume_seconds:0,animation:"none",has_consume_particles:false,on_consume_effects:[],sound:"item.firecharge.use"},use_cooldown={seconds:1,cooldown_group:"bw:fire_charge"},custom_data={bw_fire_charge:true}] 1
tellraw @s ["§a你购买了 §f火焰弹 §7× 1"]
