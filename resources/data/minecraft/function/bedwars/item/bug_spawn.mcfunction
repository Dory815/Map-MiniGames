summon minecraft:silverfish ~ ~ ~ {PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["bw.bug","bw.bug.born"]}
execute if entity @s[tag=bw.bug.blue] run team join bw.blue @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.red] run team join bw.red @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.yellow] run team join bw.yellow @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.orange] run team join bw.orange @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.black] run team join bw.black @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.white] run team join bw.white @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.pink] run team join bw.pink @e[tag=bw.bug.born,limit=1]
execute if entity @s[tag=bw.bug.green] run team join bw.green @e[tag=bw.bug.born,limit=1]
execute unless entity @s[tag=bw.bug.blue] unless entity @s[tag=bw.bug.red] unless entity @s[tag=bw.bug.yellow] unless entity @s[tag=bw.bug.green] unless entity @s[tag=bw.bug.orange] unless entity @s[tag=bw.bug.black] unless entity @s[tag=bw.bug.white] unless entity @s[tag=bw.bug.pink] run scoreboard players add bw.bug.fb board 1
execute unless entity @s[tag=bw.bug.blue] unless entity @s[tag=bw.bug.red] unless entity @s[tag=bw.bug.yellow] unless entity @s[tag=bw.bug.green] unless entity @s[tag=bw.bug.orange] unless entity @s[tag=bw.bug.black] unless entity @s[tag=bw.bug.white] unless entity @s[tag=bw.bug.pink] run tellraw @a[tag=bw.player] ["§8[§e起床调试§8] §7蠹虫雪球走了§e兜底检测§7：影子没有队伍标签，蠹虫会攻击所有人"]
tag @e[tag=bw.bug.born] remove bw.bug.born
kill @s
