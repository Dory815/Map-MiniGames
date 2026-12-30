execute if score #active br.calc matches 1 run function bwr:round/finish {winner:5}
tellraw @a ["\n\n\n\n§f§l胜利 > §6橙队 §6获得了胜利！\n"]
title @a[tag=bw.player] title ["\u00a7c\u00a7l游戏结束"]
title @a[tag=bw.player] subtitle ["§6橙队 \u00a76获胜"]
title @a[team=bw.orange] title ["\u00a76你赢了！"]
title @a[team=bw.orange] subtitle ["§6橙队 \u00a76获胜"]
function minecraft:bedwars/after/over
