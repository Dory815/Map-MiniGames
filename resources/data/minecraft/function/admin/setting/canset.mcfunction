execute if entity @s[tag=GLOBAL.SPEC] run return run function bwr:sign/join_tip
execute if score bw.state state matches 0 run return 1
tellraw @s "§c仅可在大厅等待期间操作。"
return 0
