function bwr:end/clear
summon minecraft:shulker -303.5 57 1710.5 {Tags:["bwr.end.guard"],NoAI:1b,PersistenceRequired:1b,Peek:80b}
effect give @e[type=minecraft:shulker,tag=bwr.end.guard] minecraft:resistance infinite 4 true
