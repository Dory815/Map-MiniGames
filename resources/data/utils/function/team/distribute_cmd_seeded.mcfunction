$data modify storage minecraft:utils_tmp team set value {players:"$(players)",list:$(cmds),after:"",mode:1,seed:$(seed),total:$(total)}
function utils:team/lib/start with storage minecraft:utils_tmp team
