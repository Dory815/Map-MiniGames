$data modify storage bwr:tmp member set from storage bwr:live match.players[$(i)]
data modify storage bwr:tmp member.i set from storage bwr:tmp arg.i
function bwr:rating/update with storage bwr:tmp member
