data modify storage bwr:tmp key set value {}
data modify storage bwr:tmp key.a set from entity @s UUID[0]
data modify storage bwr:tmp key.b set from entity @s UUID[1]
data modify storage bwr:tmp key.c set from entity @s UUID[2]
data modify storage bwr:tmp key.d set from entity @s UUID[3]
function bwr:rating/read with storage bwr:tmp key
