scoreboard players operation #victim br.calc = @s br.team
execute as @a[tag=bw.killed_player,limit=1] if score @s br.round = #round br.calc unless score @s br.team = #victim br.calc run function bwr:stats/kill
