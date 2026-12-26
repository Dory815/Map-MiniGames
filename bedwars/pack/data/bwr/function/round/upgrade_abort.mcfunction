scoreboard players set #zone br.calc 0
# Archive the last v1 snapshot without adding v2 counters to legacy observations.
data modify storage bwr:live match.reason set value "stats_schema_changed"
data modify storage bwr:live match.status set value "aborted"
execute store result storage bwr:live match.ticks int 1 run scoreboard players get #clock br.calc
data modify storage bwr:history matches append from storage bwr:live match
scoreboard players set #active br.calc 0
