execute if score #active br.calc matches 1 run function bwr:round/finish {winner:0}
tellraw @a ["\n\n\n\n§f§l平局 > §b此轮游戏是平局\n"]
title @a[tag=bw.player] title ["\u00a7c\u00a7l游戏结束"]
title @a[tag=bw.player] subtitle ["\u00a7e平局"]
function minecraft:bedwars/after/over
