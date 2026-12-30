playsound ui.button.click player @s ~ ~ ~ 1 1 1
execute unless function minecraft:admin/setting/canset run return 0
scoreboard players set tmp.teamcount board 2
execute if score bw.teamcount state matches 2 run scoreboard players set tmp.teamcount board -1
execute if score bw.teamcount state matches -1 run scoreboard players set tmp.teamcount board 8
execute if score bw.teamcount state matches 8 run scoreboard players set tmp.teamcount board 4
scoreboard players operation bw.teamcount state = tmp.teamcount board
function minecraft:bedwars/message/showmode
