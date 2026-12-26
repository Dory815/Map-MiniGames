scoreboard players set #zone br.calc 0
execute unless score #active br.calc matches 1 run return 0
function bwr:observe
$data modify storage bwr:live match.winner set value $(winner)
data modify storage bwr:live match.status set value 'settling'
execute store result storage bwr:live match.ticks int 1 run scoreboard players get #clock br.calc
execute if score #n1 br.calc matches 1.. run function bwr:rating/team {t:1}
execute if score #n2 br.calc matches 1.. run function bwr:rating/team {t:2}
execute if score #n3 br.calc matches 1.. run function bwr:rating/team {t:3}
execute if score #n4 br.calc matches 1.. run function bwr:rating/team {t:4}
execute if score #n5 br.calc matches 1.. run function bwr:rating/team {t:5}
execute if score #n6 br.calc matches 1.. run function bwr:rating/team {t:6}
execute if score #n7 br.calc matches 1.. run function bwr:rating/team {t:7}
execute if score #n8 br.calc matches 1.. run function bwr:rating/team {t:8}
scoreboard players set #index br.calc 0
execute unless data storage bwr:live match{ratingVersion:7} if score #size br.calc matches 1.. run function bwr:rating/next
execute unless function bwr:rating/settle run return 0
data modify storage bwr:live match.status set value 'finished'
execute as @a if score @s br.round = #round br.calc run function bwr:identity
data modify storage bwr:history matches append from storage bwr:live match
scoreboard players set #active br.calc 0
