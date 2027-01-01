#!/usr/bin/env bash
# uso: conta.sh <variante> <nome della cartella> <volte> <gruppi...>   Una corsa nel client vero sulla copia con la patch del giocatore finto. Dietro posto.sh.
T=@BLOCCO@/m4e2/t9; v=$1; o=$2; export VOLTE=$3; shift 3
CLONE=$T/conta bash $T/strumenti/scene9.sh "$v" "$T/film/$o" "$@" > "$T/uscite/$o.txt" 2>&1; c=$?
echo "$o: uscita $c, ingressi dei finti $(grep -c ' entra si ' "$T/film/$o/guarda-server.txt"), rifiutati $(grep -c ' entra NO ' "$T/film/$o/guarda-server.txt")"
exit $c
