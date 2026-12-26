# New profiles and legacy whole-point ratings use the same 200-point scale in memory.
scoreboard players set @s br.milli 200000
$execute if data storage bwr:db players."$(a)_$(b)_$(c)_$(d)" unless data storage bwr:db players."$(a)_$(b)_$(c)_$(d)".milli run function bwr:rating/legacy with storage bwr:tmp key
$execute if data storage bwr:db players."$(a)_$(b)_$(c)_$(d)".milli store result score @s br.milli run data get storage bwr:db players."$(a)_$(b)_$(c)_$(d)".milli
scoreboard players operation @s br.rating = @s br.milli
scoreboard players operation @s br.rating /= #thousand br.calc
