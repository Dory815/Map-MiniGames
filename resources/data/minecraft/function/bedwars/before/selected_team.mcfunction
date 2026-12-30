execute if score bw.team.n board matches ..2 run execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=3..}] run tellraw @s ["§c您选择的队伍在本局不可用，将随机分配。"]
execute if score bw.team.n board matches ..2 run scoreboard players reset @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=3..}] bw.team
execute if score bw.team.n board matches 3 run execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=4..}] run tellraw @s ["§c您选择的队伍在本局不可用，将随机分配。"]
execute if score bw.team.n board matches 3 run scoreboard players reset @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=4..}] bw.team
execute if score bw.team.n board matches 4 run execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=5..}] run tellraw @s ["§c您选择的队伍在本局不可用，将随机分配。"]
execute if score bw.team.n board matches 4 run scoreboard players reset @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=5..}] bw.team
execute if score bw.team.n board matches 5 run execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=6..}] run tellraw @s ["§c您选择的队伍在本局不可用，将随机分配。"]
execute if score bw.team.n board matches 5 run scoreboard players reset @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=6..}] bw.team
execute if score bw.team.n board matches 6 run execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=7..}] run tellraw @s ["§c您选择的队伍在本局不可用，将随机分配。"]
execute if score bw.team.n board matches 6 run scoreboard players reset @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=7..}] bw.team
execute if score bw.team.n board matches 7 run execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=8..}] run tellraw @s ["§c您选择的队伍在本局不可用，将随机分配。"]
execute if score bw.team.n board matches 7 run scoreboard players reset @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=8..}] bw.team
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=1}] run team join bw.red @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=2}] run team join bw.blue @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=3}] run team join bw.yellow @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=4}] run team join bw.green @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=5}] run team join bw.orange @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=6}] run team join bw.black @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=7}] run team join bw.white @s
execute as @a[team=bw.wait,tag=!GLOBAL.SPEC,scores={bw.team=8}] run team join bw.pink @s
