scoreboard objectives modify bw.info displayname ["\u00a7e\u00a7l起床战争"]
bossbar add minigames:bedwars "起床战争"
scoreboard players set bw.max_blocks_per_copy state 20000
scoreboard players set bw.reset.interval state 1
function bedwars/resets/points/config
function bedwars/maps/config
scoreboard players add bw.map board 0
scoreboard players add bw.teamcount state 0
scoreboard objectives remove pickblue
scoreboard objectives remove pickgreen
scoreboard objectives remove pickyellow
scoreboard objectives remove pickred
scoreboard objectives add pickblue minecraft.mined:minecraft.blue_bed
scoreboard objectives add pickgreen minecraft.mined:minecraft.lime_bed
scoreboard objectives add pickyellow minecraft.mined:minecraft.yellow_bed
scoreboard objectives add pickred minecraft.mined:minecraft.red_bed
scoreboard objectives remove pickorange
scoreboard objectives remove pickblack
scoreboard objectives remove pickwhite
scoreboard objectives remove pickpink
scoreboard objectives add pickorange minecraft.mined:minecraft.orange_bed
scoreboard objectives add pickblack minecraft.mined:minecraft.black_bed
scoreboard objectives add pickwhite minecraft.mined:minecraft.white_bed
scoreboard objectives add pickpink minecraft.mined:minecraft.pink_bed
