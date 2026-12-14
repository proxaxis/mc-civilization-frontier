scoreboard players set #tick cfb_days 0
tellraw @a [{"text":"[税務署] 領地維持費の徴収日です.","color":"red"}]
execute as @a run function cfb:fee/collect
scoreboard players add @a cfb_feepaid 1
