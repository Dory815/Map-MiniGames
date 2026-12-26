scoreboard players set #zone br.calc 0
function bwr:observe
execute store result storage bwr:live match.ticks int 1 run scoreboard players get #clock br.calc
data modify storage bwr:live match.status set value 'aborted'
data modify storage bwr:history matches append from storage bwr:live match
scoreboard players set #active br.calc 0
