#!/usr/bin/env bash
# prova usa-e-getta: i passi 1-14 della pagina, nell'ordine e con i suoi comandi. uso: prova1.sh <variante> <cartella>
# Fuori restano la pausa e l'uscita dal mondo del passo 5 (qui il server e' dedicato): le fa solo.sh.
T=@BLOCCO@/m4e2/t8
v=${1:?variante} out=${2:?cartella}
F5="@tieni F5 0.2"; F3="@tieni F3 0.2"; F1="@tieni F1 0.2"
V=("@tieni v 1.6" "@attendi 0.6")
clic=("@attendi 0.7" "@click destro" "@attendi 2.5")
play=("@attendi 0.3" "@chat /exoframe debug opening play" "@attendi 2.4")
corri=("@attendi 1" "@giu Control_L" "@giu w" "@attendi 1.6" "@muovi 12 0" "@click destro" "@muovi 12 0" "@attendi 0.15" "@su w" "@su Control_L")
s=(
 "@attendi 6"
 # 1
 "@chat /difficulty peaceful" "@chat /gamerule doMobSpawning false" "@chat /gamerule doDaylightCycle false" "@chat /gamerule doWeatherCycle false" "@chat /time set noon" "@chat /weather clear"
 "@chat /exoframe debug wear scrap" "@chat /exoframe debug opening off" "@attendi 0.5" "@scatto 01-jar"
 "@chat /playsound minecraft:block.piston.contract master @s" "@chat /playsound minecraft:block.piston.extend master @s" "@chat /playsound minecraft:block.netherite_block.place player @s ~ ~ ~ 0.6 1.2" "@scatto 01-suoni"
 # 2
 "@chat /tp @s 0.5 -60 0.5 180 0" "${V[@]}" "@chat /tp @s 0.5 -60 -1.5 0 10" "$F5" "@attendi 1" "@scatto 02-prima"
 "@filma 02-ingresso 3" "${clic[@]}" "@scatto 02-dentro" "$F3" "@attendi 0.4" "@scatto 02-f3" "$F3"
 "@filma 02-play-dietro 4" "${play[@]}" "$F5" "@attendi 1.2" "@filma 02-play-davanti 4" "${play[@]}"
 "@filma 02-uscita 4" "@attendi 0.3" "@tieni v 1.6" "@attendi 2.3" "@scatto 02-uscito" "$F5"
 # 3
 "@chat /tp @s 3.5 -60 0.5 90 10" "$F5" "@attendi 1" "@scatto 03-lato-prima" "@filma 03-lato 3" "${clic[@]}" "${V[@]}"
 "@chat /tp @s 0.5 -60 -12.5 0 0" "@filma 03-corsa 5" "${corri[@]}" "@attendi 2.4" "@scatto 03-corsa-dentro"
 "${V[@]}" "$F5" "@chat /tp @s 0.5 -60 -1.5 0 10" "@attendi 1" "@scatto 03-intorno-prima"
 "@filma 03-intorno 3" "@attendi 0.7" "@click destro" "@attendi 0.1" "@muovi 150 0" "@attendi 0.03" "@muovi 150 0" "@attendi 0.03" "@muovi 150 0" "@attendi 0.03" "@muovi 150 0" "@attendi 2.2" "@scatto 03-intorno-dopo" "$F5" "$F5"
 # 4
 "@chat /tp @s 20.5 -60 0.5 180 0" "@chat /exoframe debug wear heavy scrap" "@attendi 1" "${V[@]}"
 "@chat /tp @s 20.5 -60 -1.5 0 0" "@attendi 1" "@filma 04-fronte 3" "${clic[@]}" "${V[@]}"
 "@chat /item replace entity @s weapon.offhand with minecraft:shield" "@chat /tp @s 23.5 -60 0.5 90 0" "@attendi 1" "@filma 04-scudo 3" "${clic[@]}" "@scatto 04-scudo-dentro" "${V[@]}"
 "@chat /tp @s 20.5 -60 -12.5 0 0" "@filma 04-corsa 5" "${corri[@]}" "@attendi 2.4" "$F5" "@attendi 1.2" "@filma 04-play-davanti 4" "${play[@]}"
 "@filma 04-uscita 4" "@attendi 0.3" "@tieni v 1.6" "@attendi 2.3"
 "@chat /item replace entity @s weapon.offhand with minecraft:air" "@chat /playsound minecraft:block.netherite_block.place player @s ~ ~ ~ 0.6 1.2" "@chat /playsound minecraft:block.chain.place player @s ~ ~ ~ 0.6 1.2" "@scatto 04-suoni"
 # 5
 "@chat /tp @s 30.5 -60 0.5 180 0" "@chat /exoframe debug wear scrap" "@attendi 1.2" "@chat /exoframe debug opening 100" "@attendi 0.7" "@scatto 05-aperta"
 "@filma 05-morte 5" "@chat /kill @s" "@attendi 0.5" "@scatto 05-morto" "@attendi 3.5" "@clic 480 298" "@attendi 2"
)
case "$v" in 1.21.1-*) s+=(
 "@chat /tp @s 34.5 -60 0.5 180 0" "@chat /exoframe debug wear scrap" "@attendi 1" "@chat /tick rate 2" "@attendi 1" "@filma 05-piano 16" "@attendi 0.3" "@chatl /exoframe debug opening play" "@attendi 0.6" "@chatl /kill @s" "@attendi 1.5" "@scatto 05-piano-morto" "@attendi 10.5" "@clic 480 298" "@attendi 2" "@chatl /tick rate 20" "@attendi 1" "@scatto 05-piano-rinato"
) ;; esac
s+=(
 "$F5"
 # 6
 "@chat /tp @s 40.5 -60 0.5 180 0" "@chat /exoframe debug place scrap" "@chat /summon minecraft:boat 40.5 -60 -2.5" "@chat /tp @s 40.5 -60 -4.5 0 0" "@chat /ride @s mount @e[type=minecraft:boat,limit=1,sort=nearest]" "$F5" "@attendi 1.2" "@scatto 06-in-barca"
 "@filma 06-barca 4" "@attendi 0.7" "@muovi 10 0" "@muovi 10 0" "@click destro" "@muovi 10 0" "@muovi 10 0" "@muovi 10 0" "@attendi 3.2" "$F3" "@attendi 0.4" "@scatto 06-f3" "$F3" "$F5" "$F5" "@attendi 1" "@muovi 0 230" "@attendi 0.5" "@scatto 06-barca-vuota"
 # 7
 "${V[@]}" "@chat /kill @e[type=minecraft:boat]" "@chat /item replace entity @s weapon.offhand with minecraft:torch" "@chat /tp @s 40.5 -60 -2.5 0 15" "@attendi 1" "@scatto 07-torcia-prima" "@filma 07-torcia 3" "@attendi 0.8" "@click destro" "@attendi 2.4" "@scatto 07-torcia-dopo"
 "${V[@]}" "@chat /item replace entity @s weapon.offhand with minecraft:shield" "@chat /tp @s 40.5 -60 -2.5 0 15" "@attendi 1" "@filma 07-scudo 3" "@attendi 0.8" "@click destro" "@attendi 2.4" "@scatto 07-scudo-dopo"
 "${V[@]}" "@chat /tp @s 40.5 -60 -2.5 0 15" "@attendi 1" "@filma 07-inventario 4" "@attendi 0.7" "@click destro" "@attendi 0.12" "@tieni e 0.1" "@attendi 2.4" "@scatto 07-inventario-aperto" "@tieni e 0.1"
 # 8
 "@filma 08-intero 6" "@attendi 0.3" "@tieni r 4" "@attendi 1.8" "@filma 08-lasciato 3" "@attendi 0.3" "@tieni r 1" "@attendi 1.8"
 "@filma 08-schermata 5" "@attendi 0.3" "@giu r" "@attendi 1" "@tieni e 0.1" "@attendi 1" "@tieni e 0.1" "@attendi 0.6" "@su r" "@attendi 2"
 # 9
 "@chat /gamemode survival" "@chat /gamerule naturalRegeneration false" "@chat /effect give @s minecraft:wither 30 2" "@attendi 6.6"
 "@filma 09-morte 6" "@attendi 0.3" "@giu r" "@attendi 3.5" "@su r" "@scatto 09-morto" "@attendi 2" "@clic 480 298" "@attendi 2" "@scatto 09-rinato"
 "@chat /gamemode creative" "@chat /gamerule naturalRegeneration true"
 # 10
 "@chat /tp @s 50.5 -60 0.5 180 0" "@chat /exoframe debug wear scrap" "@attendi 1" "${V[@]}" "@chat /tp @s 50.5 -60 -1.5 0 -35" "@attendi 0.5"
 "@giu Shift_L" "@attendi 0.5" "@click destro" "@attendi 0.5" "@su Shift_L" "@attendi 0.4" "@scatto 10-senza-elmo"
 "@chat /tp @s 50.5 -60 -1.5 0 0" "@attendi 0.5" "@giu Shift_L" "@attendi 0.5" "@click destro" "@attendi 0.6" "@click destro" "@attendi 0.5" "@su Shift_L" "@attendi 0.5" "@scatto 10-smontato" "@click destro" "@attendi 1" "$F5" "$F5" "@attendi 1"
 "@filma 10-play-un-braccio 4" "${play[@]}"
 "$F1" "@chat /tp @s 50.5 -60 0.5 180 10" "@attendi 1.5" "@scatto 10-braccia" "$F1"
 "@chat /exoframe debug wear bare" "@attendi 0.7" "@filma 10-nudo-oggi 4" "${play[@]}"
 "@chat /exoframe debug wear heavy bare" "@attendi 0.7" "@filma 10-nudo-pesante 4" "${play[@]}" "$F5"
 # 11
 "@chat /exoframe debug wear off" "@chat /fill 60 -61 -12 68 -54 14 minecraft:glass hollow" "@chat /fill 61 -60 -11 67 -55 13 minecraft:water" "@chat /tp @s 64.5 -60 -2.5 0 0" "@chat /exoframe debug place scrap" "@chat /tp @s 64.5 -58.5 6.5 180 0" "$F5" "@attendi 0.6" "@scatto 11-prima"
 "@filma 11-nuoto 5" "@giu Control_L" "@giu w" "@attendi 1.3" "@scatto 11-nuota" "@click destro" "@su w" "@su Control_L" "@attendi 3.2" "@scatto 11-dentro" "$F5" "$F5"
 # 12
 "@chat /tp @s 80.5 -60 0.5 180 0" "@chat /exoframe debug wear scrap" "@attendi 1" "${V[@]}" "@chat /gamemode survival" "@chat /clear @s" "@chat /give @s minecraft:cobblestone 2304" "@chat /item replace entity @s weapon.mainhand with minecraft:air" "@chat /tp @s 80.5 -60 0.5 180 0" "@attendi 0.5" "@scatto 12-dentro"
 "@giu Shift_L" "@attendi 0.5"
)
for n in 1 2 3 4 5 6 7 8; do s+=("@click destro" "@attendi 0.4"); done
s+=(
 "@su Shift_L" "@scatto 12-clic-8" "@chat /clear @s minecraft:cobblestone" "@attendi 10" "@scatto 12-raccolti"
 "@chat /clear @s" "@chat /exoframe debug wear scrap" "@attendi 1" "${V[@]}" "@chat /give @s minecraft:cobblestone 2304" "@chat /item replace entity @s weapon.mainhand with minecraft:air" "@chat /tp @s 80.5 -60 0.5 180 0" "@attendi 0.5" "@giu Shift_L" "@attendi 0.5" "@premi destro" "@attendi 2.2" "@lascia destro" "@su Shift_L" "@attendi 0.5" "@scatto 12-tenuto"
 "@chat /clear @s" "@chat /kill @e[type=minecraft:item]" "@chat /gamemode creative"
 # 13
 "@chat /fill 90 -60 0 90 -59 0 minecraft:stone" "@chat /execute in minecraft:the_nether run tp @s 0.5 128 0.5" "@attendi 8" "@scatto 13-nether" "@chat /exoframe debug wear scrap" "@attendi 1" "@chat /execute in minecraft:overworld run tp @s 91.3 -60 0.5 90 0" "@attendi 4" "$F3" "@attendi 0.4" "@scatto 13-f3" "$F3"
 "@chat /execute in minecraft:the_nether run tp @s 0.5 128 0.5" "@attendi 5" "@chat /exoframe debug wear heavy scrap" "@attendi 1" "@chat /execute in minecraft:overworld run tp @s 91.3 -60 0.5 90 0" "@attendi 4" "$F3" "@attendi 0.4" "@scatto 13-f3-pesante" "$F3"
 # 14
 "@chat /exoframe debug wear off" "@chat /clear @s" "@chat /give @s redstone_exoframes:station" "@tieni 1 0.1" "@chat /tp @s 120.5 -60 0.5 0 55" "@attendi 1.5" "@click destro" "@attendi 0.7" "@chat /tp @s 120.5 -59 1.5 0 0" "@chat /exoframe debug place scrap" "@chat /clear @s" "@chat /tp @s 120.5 -60 0.5 0 60" "@attendi 1" "@click destro" "@attendi 1.5" "@scatto 14-aperta"
 "@clic 222 260" "@punta 480 20" "@attendi 0.7" "@scatto 14-cella" "@clic 244 100" "@punta 480 20" "@attendi 0.7" "@scatto 14-elmo" "@tieni Escape 0.1"
 "@chat /tp @s 0.5 -60 -20.5 0 15" "@attendi 3"
)
mkdir -p "$out"
export EXO_ACCEPT_EULA=true EXO_SHOT_USER=Comparsa EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=true
bash "$T/strumenti/client_shot.sh" "$v" "$out" "${s[@]}"
