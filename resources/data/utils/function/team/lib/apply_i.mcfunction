scoreboard players set tmp.utils.cnt board 0
$execute if data storage minecraft:utils_tmp team.counts."$(i)" store result score tmp.utils.cnt board run data get storage minecraft:utils_tmp team.counts."$(i)"
scoreboard players operation tmp.utils.cnt board += tmp.utils.batch board
$execute store result storage minecraft:utils_tmp team.counts."$(i)" int 1 run scoreboard players get tmp.utils.cnt board
$function utils:get_arr_idx {target:"storage minecraft:utils_tmp elem.elem",from:"storage minecraft:utils_tmp team.list",idx:$(i)}
execute if data storage minecraft:utils_tmp team{mode:0} run function utils:team/lib/apply_team with storage minecraft:utils_tmp elem
execute if data storage minecraft:utils_tmp team{mode:1} run function utils:team/lib/run_cmd_on_batch with storage minecraft:utils_tmp elem
execute unless data storage minecraft:utils_tmp team{after:""} run data modify storage minecraft:utils_tmp elem.elem set from storage minecraft:utils_tmp team.after
execute unless data storage minecraft:utils_tmp team{after:""} run function utils:team/lib/run_cmd_on_batch with storage minecraft:utils_tmp elem
