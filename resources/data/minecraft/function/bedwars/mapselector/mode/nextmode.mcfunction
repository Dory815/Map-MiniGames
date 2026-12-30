playsound ui.button.click player @s ~ ~ ~ 1 1 1
execute unless function minecraft:admin/setting/canset run return 0
scoreboard players add bw.mode state 1
execute if score bw.mode state matches 8.. run scoreboard players set bw.mode state 0
function minecraft:bedwars/message/showmode
