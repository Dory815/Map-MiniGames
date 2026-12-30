scoreboard objectives add state dummy
scoreboard objectives add board dummy
scoreboard objectives add tick dummy
scoreboard objectives add temp dummy
scoreboard objectives add player.board dummy
scoreboard objectives add globle.game dummy
scoreboard objectives add use.snowball minecraft.used:minecraft.snowball
scoreboard objectives add use.egg minecraft.used:minecraft.egg
scoreboard objectives add attack.1 minecraft.custom:minecraft.damage_dealt
scoreboard objectives add hurt.1 minecraft.custom:minecraft.damage_taken
scoreboard objectives add die deathCount
scoreboard objectives add leave minecraft.custom:minecraft.leave_game
scoreboard objectives add xp level
scoreboard objectives add spec trigger
scoreboard objectives add hub trigger
scoreboard objectives add cmdtnt.age dummy
scoreboard objectives add cmdtnt.x dummy
scoreboard objectives add cmdtnt.y dummy
scoreboard objectives add cmdtnt.range dummy
scoreboard objectives add cmdtnt.go dummy
scoreboard objectives add bw.info dummy
scoreboard objectives add bw.kill playerKillCount
scoreboard objectives add bw.class.use minecraft.used:minecraft.paper
scoreboard objectives add bw.class.pick trigger
scoreboard objectives add bw.class.drop minecraft.dropped:minecraft.paper
scoreboard objectives add bw.class.tmp dummy
scoreboard objectives add bw.class dummy
scoreboard objectives add bw.track.pick trigger
scoreboard objectives add bw.bridge.place.wool minecraft.used:minecraft.white_wool
scoreboard objectives add bw.bridge.count.wool dummy
scoreboard objectives add bw.tower.use minecraft.used:minecraft.zombie_spawn_egg
scoreboard objectives add bw.golem.use minecraft.used:minecraft.iron_golem_spawn_egg
scoreboard objectives add bw.board dummy
scoreboard objectives add bw.team dummy
scoreboard objectives add bw.axe dummy
scoreboard objectives add bw.pickaxe dummy
scoreboard objectives add bw.armor dummy
scoreboard objectives add bw.tmp.p dummy
scoreboard objectives add bw.scroll.t dummy
scoreboard objectives add bw.scroll.x dummy
scoreboard objectives add bw.scroll.y dummy
scoreboard objectives add bw.scroll.z dummy
scoreboard objectives add bw.milk.t dummy
scoreboard objectives add bw.invul.t dummy
function bedwars/setup
function bwr:load
scoreboard objectives setdisplay sidebar.team.white bw.info
scoreboard players set bw.state state 0
scoreboard players set #active br.calc 0
scoreboard players set #zone br.calc 0
scoreboard players add #delay br.calc 0
scoreboard players add bw.mode state 0
execute unless score bw.custom_team board matches 0..1 run scoreboard players set bw.custom_team board 1
scoreboard players set 20 board 20
gamerule minecraft:pvp true
gamerule minecraft:keep_inventory true
gamerule minecraft:natural_health_regeneration false
gamerule minecraft:immediate_respawn true
gamerule minecraft:spawn_mobs false
gamerule minecraft:spawn_wandering_traders false
gamerule minecraft:advance_time false
gamerule minecraft:advance_weather false
gamerule minecraft:random_tick_speed 0
gamerule minecraft:mob_griefing false
gamerule minecraft:send_command_feedback false
gamerule minecraft:command_block_output false
gamerule minecraft:locator_bar false
gamerule minecraft:limited_crafting true
gamerule minecraft:water_source_conversion true
gamerule minecraft:tnt_explosion_drop_decay false
gamerule minecraft:player_movement_check false
gamerule minecraft:respawn_radius 0
gamerule minecraft:reduced_debug_info true
gamerule minecraft:show_advancement_messages false
time set noon
setworldspawn -302 125 1710 0 0
defaultgamemode adventure
