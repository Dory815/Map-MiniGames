# An in-progress v2 match enrolled its players before the 800-point shift.
execute store result score #legacy br.calc run data get storage bwr:tmp member.before
scoreboard players remove #legacy br.calc 800
$execute store result storage bwr:live match.players[$(i)].before int 1 run scoreboard players get #legacy br.calc
scoreboard players operation #legacy br.calc *= #thousand br.calc
execute store result storage bwr:tmp member.beforeMilli int 1 run scoreboard players get #legacy br.calc
