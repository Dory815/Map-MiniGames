$data modify storage minecraft:utils_tmp team set value {players:"$(players)",list:$(teams),after:"$(after)",mode:0,seed:$(seed),total:$(total)}
function utils:team/lib/start with storage minecraft:utils_tmp team
