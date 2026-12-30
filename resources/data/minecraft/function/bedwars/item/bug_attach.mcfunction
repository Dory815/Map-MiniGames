tag @s add bw.bug
execute at @s run summon marker ~ ~ ~ {Tags:["bw.bug.shadow","bw.bug.shadow.new"]}
execute if entity @s[tag=bw.bug.blue] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.blue
execute if entity @s[tag=bw.bug.red] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.red
execute if entity @s[tag=bw.bug.yellow] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.yellow
execute if entity @s[tag=bw.bug.orange] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.orange
execute if entity @s[tag=bw.bug.black] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.black
execute if entity @s[tag=bw.bug.white] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.white
execute if entity @s[tag=bw.bug.pink] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.pink
execute if entity @s[tag=bw.bug.green] run tag @e[tag=bw.bug.shadow.new,limit=1] add bw.bug.green
ride @e[tag=bw.bug.shadow.new,limit=1] mount @s
execute if entity @e[tag=bw.bug.shadow.new] run tag @e[tag=bw.bug.shadow.new] add bw.bug.attached
tag @e[tag=bw.bug.shadow.new] remove bw.bug.shadow.new
