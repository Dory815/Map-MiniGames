bwround big
playsound entity.generic.explode block @a ~ ~ ~ 6 0.7 0
particle minecraft:explosion ~ ~ ~ 1 1 1 1 10 normal
summon creeper ~ ~ ~ {DeathLootTable:"",Tags:["cmd.tnt.creeper"],Fuse:0,CustomName:["\u00a7c\u00a7lTNT SHEEP"],CustomNameVisible:0b,Invulnerable:1b,Silent:1b,PersistenceRequired:1b,ignited:true,ExplosionRadius:3b,attributes:[{base:1d,id:"max_health"},{base:1d,id:"knockback_resistance"},{base:0d,id:"movement_speed"},{base:1d,id:"follow_range"},{base:0d,id:"attack_damage"},{base:1d,id:"attack_speed"},{base:1d,id:"armor"},{base:1d,id:"armor_toughness"}]}
