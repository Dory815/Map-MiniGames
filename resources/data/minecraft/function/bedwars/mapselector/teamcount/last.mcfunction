playsound ui.button.click player @s ~ ~ ~ 1 1 1
scoreboard players set tmp.canset board 0
execute store result score tmp.canset board run function admin/setting/canset
execute if score tmp.canset board matches 0 run tellraw @s ["§c游戏仅管理员可以设定游戏选项。\n§7如果您是管理员，您可以在大厅设置中切换模式。"]
execute if score tmp.canset board matches 0 run playsound block.anvil.land player @s ~ ~ ~ 1 1 0
execute if score tmp.canset board matches 0 run return 0
scoreboard players set tmp.teamcount board 2
execute if score bw.teamcount state matches 2 run scoreboard players set tmp.teamcount board -1
execute if score bw.teamcount state matches -1 run scoreboard players set tmp.teamcount board 8
execute if score bw.teamcount state matches 8 run scoreboard players set tmp.teamcount board 4
scoreboard players operation bw.teamcount state = tmp.teamcount board
function minecraft:bedwars/message/showmode
