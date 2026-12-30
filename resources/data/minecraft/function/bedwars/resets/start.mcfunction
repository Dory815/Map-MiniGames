execute unless score bw.state state matches -1 run return 0
function bedwars/resets/config
scoreboard players set tmp.map.random board 0
execute if score bw.mode board matches ..0 run function bedwars/resets/pick_random
execute if score bw.mode board > bw.map.count board run function bedwars/resets/pick_random
execute if score tmp.map.random board matches 0 if score bw.mode board matches 1.. if score bw.map.count board matches 1.. run function bedwars/resets/pick_index_start
function bedwars/resets/apply_current with storage bedwars:maps current
function bedwars/resets/team_limits
scoreboard players set bw.reset board 0
title @a[tag=bw.player] title ["\u00a7eReseting..."]
title @a[tag=bw.player] subtitle ["\u00a7e等待区块加载中... Loading chunks..."]
