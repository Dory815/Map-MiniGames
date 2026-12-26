execute as @a[tag=bw.player] if score @s br.round = #round br.calc run function bwr:stats/sync
execute as @a[tag=bw.play,gamemode=!spectator] if score @s br.round = #round br.calc at @s run function bwr:stats/arrival
