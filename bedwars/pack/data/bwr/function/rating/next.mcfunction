execute store result storage bwr:tmp arg.i int 1 run scoreboard players get #index br.calc
function bwr:rating/member with storage bwr:tmp arg
scoreboard players add #index br.calc 1
execute if score #index br.calc < #size br.calc run function bwr:rating/next
