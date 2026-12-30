execute if entity @s[tag=bw.golem.noface] run scoreboard players add bw.golem.fb board 1
execute if entity @s[tag=bw.golem.noface] run tellraw @a[tag=bw.player] ["§8[§e起床调试§8] §7铁傀儡走了§e兜底检测§7：没识别到放置者，改按最近玩家所在队归属"]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.blue] run team join bw.blue @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.red] run team join bw.red @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.yellow] run team join bw.yellow @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.orange] run team join bw.orange @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.black] run team join bw.black @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.white] run team join bw.white @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.pink] run team join bw.pink @e[tag=bw.golem.spawn,limit=1]
execute if entity @s[tag=bw.golem.noface] at @s as @a[tag=bw.play,sort=nearest,limit=1,team=bw.green] run team join bw.green @e[tag=bw.golem.spawn,limit=1]
tag @s remove bw.golem.noface
tag @s remove bw.golem.spawn
tag @s add bw.golem
effect give @s minecraft:night_vision 120 0 true
data merge entity @s {CustomNameVisible:1b,CustomName:'{"text":"铁傀儡守卫"}'}
attribute @s minecraft:max_health base set 20
data merge entity @s {Health:20f}
data modify entity @s anger_end_time set value 9223372036854775807L
