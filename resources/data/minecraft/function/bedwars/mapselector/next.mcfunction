playsound ui.button.click player @s ~ ~ ~ 1 1 1
execute unless function minecraft:admin/setting/canset run return 0
execute if score bw.map board < bw.map.count board run scoreboard players add bw.map board 1
function bedwars/mapselector/show
