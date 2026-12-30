execute if score #delay br.calc matches 1 run data modify block -305 126 1719 front_text.messages[2] set value "§c延迟 60 秒"
execute unless score #delay br.calc matches 1 run data modify block -305 126 1719 front_text.messages[2] set value "§a立即生成"
