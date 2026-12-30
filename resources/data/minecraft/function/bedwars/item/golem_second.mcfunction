execute if entity @s[team=bw.blue] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.blue,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.red] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.red,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.yellow] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.yellow,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.orange] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.orange,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.black] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.black,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.white] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.white,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.pink] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.pink,distance=..24,sort=nearest,limit=1] UUID
execute if entity @s[team=bw.green] run data modify entity @s angry_at set from entity @a[tag=bw.play,gamemode=adventure,team=!bw.green,distance=..24,sort=nearest,limit=1] UUID
execute if data entity @s active_effects[{id:"minecraft:night_vision"}] store result entity @s data.bw.golem.hp int 1 run data get entity @s Health 1
execute if data entity @s active_effects[{id:"minecraft:night_vision"}] store result entity @s data.bw.golem.hp_max int 1 run attribute @s minecraft:max_health base get
execute if data entity @s active_effects[{id:"minecraft:night_vision"}] store result entity @s data.bw.golem.s int 0.05 run data get entity @s active_effects[{id:"minecraft:night_vision"}].duration
execute if data entity @s active_effects[{id:"minecraft:night_vision"}] run function bedwars/item/golem_name with entity @s data.bw.golem
execute unless data entity @s active_effects[{id:"minecraft:night_vision"}] run kill @s
