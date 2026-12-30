execute if score bw.mode state matches 0 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a7d普通"
execute if score bw.mode state matches 1 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a7c无床"
execute if score bw.mode state matches 2 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a7e全解锁"
execute if score bw.mode state matches 3 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a7d经验模式"
execute if score bw.mode state matches 4 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a76双倍资源"
execute if score bw.mode state matches 5 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a7a职业模式"
execute if score bw.mode state matches 6 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a74僵尸潮"
execute if score bw.mode state matches 7 run data modify block -305 126 1710 front_text.messages[2] set value "\u00a75永久床"
execute if score bw.mode state matches 8.. run scoreboard players set bw.mode state 0
execute if score bw.mode state matches ..-1 run scoreboard players set bw.mode state 0
execute if score bw.teamcount state matches 2 run data modify block -305 125 1710 front_text.messages[2] set value "\u00a7a两队"
execute if score bw.teamcount state matches 8 run data modify block -305 125 1710 front_text.messages[2] set value "\u00a7d八队"
execute if score bw.teamcount state matches -1 run data modify block -305 125 1710 front_text.messages[2] set value "\u00a7d满编"
execute unless score bw.teamcount state matches 2 unless score bw.teamcount state matches 8 unless score bw.teamcount state matches -1 run data modify block -305 125 1710 front_text.messages[2] set value "\u00a7b四队"
