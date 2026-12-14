# 20分=24000tickを1日として維持費徴収
scoreboard players add #tick cfb_days 1
execute if score #tick cfb_days matches 24000.. run function cfb:fee/daily
# クエストメニュー trigger(非OPも /trigger cfb_qmenu で開ける). 値で関数振り分け
function cfb:quest/route
# クエストブックは死亡で失わない — リスポーン直後(1秒以内)に再配布
execute as @a[scores={cfb_died=1..,cfb_tsd=1..20}] run function cfb:quest/book
scoreboard players set @a[scores={cfb_died=1..,cfb_tsd=1..20}] cfb_died 0
