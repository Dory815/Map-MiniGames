$execute unless data storage bwr:db players."$(a)_$(b)_$(c)_$(d)" run data modify storage bwr:db players."$(a)_$(b)_$(c)_$(d)" set value 1000
$execute store result score @s br.rating run data get storage bwr:db players."$(a)_$(b)_$(c)_$(d)"
