execute unless data storage bedwars:maps list[{id:"arena_aquarium"}] run data modify storage bedwars:maps list append value {"id":"arena_aquarium","name":"§5水族馆","teams":4,"title":"水族馆"}
data modify storage utils:reset maps.arena_aquarium set value {"display":"§5水族馆","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-345,28,1671]},"setup":"bwr:arenas/arena_aquarium/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_aquarium/points
execute unless data storage bedwars:maps list[{id:"arena_boletum"}] run data modify storage bedwars:maps list append value {"id":"arena_boletum","name":"§5蘑菇林","teams":4,"title":"蘑菇林"}
data modify storage utils:reset maps.arena_boletum set value {"display":"§5蘑菇林","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-347,34,1667]},"setup":"bwr:arenas/arena_boletum/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_boletum/points
execute unless data storage bedwars:maps list[{id:"arena_chained"}] run data modify storage bedwars:maps list append value {"id":"arena_chained","name":"§5锁链","teams":4,"title":"锁链"}
data modify storage utils:reset maps.arena_chained set value {"display":"§5锁链","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-340,35,1676]},"setup":"bwr:arenas/arena_chained/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_chained/points
execute unless data storage bedwars:maps list[{id:"arena_dreamgrove_v2"}] run data modify storage bedwars:maps list append value {"id":"arena_dreamgrove_v2","name":"§5梦境林地Ⅱ","teams":4,"title":"梦境林地Ⅱ"}
data modify storage utils:reset maps.arena_dreamgrove_v2 set value {"display":"§5梦境林地Ⅱ","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-363,26,1717]},"setup":"bwr:arenas/arena_dreamgrove_v2/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_dreamgrove_v2/points
execute unless data storage bedwars:maps list[{id:"arena_frost"}] run data modify storage bedwars:maps list append value {"id":"arena_frost","name":"§5冰霜","teams":2,"title":"冰霜"}
data modify storage utils:reset maps.arena_frost set value {"display":"§5冰霜","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-342,37,1720]},"setup":"bwr:arenas/arena_frost/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_frost/points
execute unless data storage bedwars:maps list[{id:"arena_holmgang"}] run data modify storage bedwars:maps list append value {"id":"arena_holmgang","name":"§5决斗岛","teams":4,"title":"决斗岛"}
data modify storage utils:reset maps.arena_holmgang set value {"display":"§5决斗岛","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-304,29,1698]},"setup":"bwr:arenas/arena_holmgang/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_holmgang/points
execute unless data storage bedwars:maps list[{id:"arena_katsu"}] run data modify storage bedwars:maps list append value {"id":"arena_katsu","name":"§5胜之城","teams":4,"title":"胜之城"}
data modify storage utils:reset maps.arena_katsu set value {"display":"§5胜之城","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-349,26,1665]},"setup":"bwr:arenas/arena_katsu/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_katsu/points
execute unless data storage bedwars:maps list[{id:"arena_lectus"}] run data modify storage bedwars:maps list append value {"id":"arena_lectus","name":"§5讲坛","teams":4,"title":"讲坛"}
data modify storage utils:reset maps.arena_lectus set value {"display":"§5讲坛","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-358,32,1710]},"setup":"bwr:arenas/arena_lectus/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_lectus/points
execute unless data storage bedwars:maps list[{id:"arena_picnic"}] run data modify storage bedwars:maps list append value {"id":"arena_picnic","name":"§5野餐","teams":2,"title":"野餐"}
data modify storage utils:reset maps.arena_picnic set value {"display":"§5野餐","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-352,33,1700]},"setup":"bwr:arenas/arena_picnic/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_picnic/points
execute unless data storage bedwars:maps list[{id:"arena_swashbuckle"}] run data modify storage bedwars:maps list append value {"id":"arena_swashbuckle","name":"§5海盗湾","teams":4,"title":"海盗湾"}
data modify storage utils:reset maps.arena_swashbuckle set value {"display":"§5海盗湾","copy":{"source_dimension":"minecraft:airworld","source_min":[-573,77,121],"source_max":[-573,77,121],"dest_dimension":"minecraft:overworld","dest_min":[-339,33,1675]},"setup":"bwr:arenas/arena_swashbuckle/build","on_step":"bedwars/resets/on_step","on_finish":"bedwars/resets/resetover"}
function bwr:arenas/arena_swashbuckle/points
