setblock -302 126 1721 oak_wall_sign[facing=north]{is_waxed:1b,allow_op_features:1b,front_text:{messages:["",{"text":"[点击开始]","bold":true,"color":"dark_green","click_event":{"action":"run_command","command":"/function bedwars/before/trystart"}},"Bed Wars",""]}}
setblock -302 126 1699 oak_wall_sign[facing=south]{is_waxed:1b,allow_op_features:1b,front_text:{messages:["",{"text":"[旁观 / 参赛]","bold":true,"color":"dark_blue","click_event":{"action":"run_command","command":"/trigger spec set 1"}},"Spectate / Play",""]}}
execute if score bw.custom_team board matches 0 run data modify block -305 126 1718 front_text.messages[2] set value "§a启用 Enabled"
execute if score bw.custom_team board matches 1 run data modify block -305 126 1718 front_text.messages[2] set value "§c禁用 Disabled"
function bwr:sign/install
function bwr:sign/ranked_render
function bedwars/mapselector/show
function bedwars/message/showmode
bossbar set minigames:bedwars visible false
