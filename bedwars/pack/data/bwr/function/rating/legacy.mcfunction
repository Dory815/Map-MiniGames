$execute store result score @s br.milli run data get storage bwr:db players."$(a)_$(b)_$(c)_$(d)"
scoreboard players remove @s br.milli 800
scoreboard players operation @s br.milli *= #thousand br.calc
