execute unless data storage bedwars:maps list[{id:"zhongmodi"}] run data modify storage bedwars:maps list append value {id:"zhongmodi",name:"§5终末地",teams:4}
function bwr:end/points
data modify storage utils:reset maps.zhongmodi set value {"display":"§5终末地","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-304,30,1710]},"setup":"bwr:end/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
