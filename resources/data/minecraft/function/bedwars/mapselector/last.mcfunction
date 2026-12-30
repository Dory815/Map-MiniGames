playsound ui.button.click player @s ~ ~ ~ 1 1 1
execute unless function minecraft:admin/setting/canset run return 0
execute if score bw.map board matches 1.. run scoreboard players remove bw.map board 1
function bedwars/mapselector/show
