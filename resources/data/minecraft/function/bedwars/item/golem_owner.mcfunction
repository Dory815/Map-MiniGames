execute as @s[team=bw.blue] run team join bw.blue @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.red] run team join bw.red @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.yellow] run team join bw.yellow @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.orange] run team join bw.orange @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.black] run team join bw.black @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.white] run team join bw.white @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.pink] run team join bw.pink @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
execute as @s[team=bw.green] run team join bw.green @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8]
tag @e[tag=bw.golem.noface,sort=nearest,limit=1,distance=..8] remove bw.golem.noface
scoreboard players add bw.golem.hit board 1
