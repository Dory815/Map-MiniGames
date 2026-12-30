$execute unless data storage bwr:db players."$(a)_$(b)_$(c)_$(d)" store result score @s br.milli run bwrating median
$execute if data storage bwr:db players."$(a)_$(b)_$(c)_$(d)" unless data storage bwr:db players."$(a)_$(b)_$(c)_$(d)".milli run function bwr:rating/legacy with storage bwr:tmp key
$execute if data storage bwr:db players."$(a)_$(b)_$(c)_$(d)".milli store result score @s br.milli run data get storage bwr:db players."$(a)_$(b)_$(c)_$(d)".milli
scoreboard players operation @s br.rating = @s br.milli
scoreboard players operation @s br.rating /= #thousand br.calc
