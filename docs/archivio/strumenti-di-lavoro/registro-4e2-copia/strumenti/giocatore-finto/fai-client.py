"""Il client vero per la prova da buttare: una copia di client_shot.sh che lavora sul clone dato e che, dopo un comando rifiutato o un film con dei buchi, lo scrive e va avanti; ha in piu' il passo @singhiozzo. uso: fai-client.py <clone> <uscita>"""
import sys
C,out=sys.argv[1:3]
s=open(C+'/tools/client/client_shot.sh',encoding='utf-8').read()
def sub(a,b,n=1):
    global s
    assert s.count(a)==n,(s.count(a),a[:80])
    s=s.replace(a,b)
sub('here=$(cd "$(dirname "$0")" && pwd)\nroot=$(cd "$here/../.." && pwd)','here=%s/tools/client\nroot=%s'%(C,C))
sub('|| fail "film $film: persi $lost','|| log "ATTENZIONE film $film: persi $lost')
sub('|| fail "film $film: $frames fotogrammi','|| log "ATTENZIONE film $film: $frames fotogrammi')
sub('checked "${c#/}" || fail "comando rifiutato','checked "${c#/}" || log "ATTENZIONE comando rifiutato')
sub('        *) fatal "passo sconosciuto \\"$c\\" (passi:','''        @singhiozzo) [ "${#w[@]}" -eq 2 ] && is_seconds "${w[1]}" || fatal "passo \\"$c\\": si scrive @singhiozzo <secondi>" ;;
        *) fatal "passo sconosciuto \\"$c\\" (passi:''')
sub('''        @attendi) sleep "${w[1]}" ;;
    esac''','''        @attendi) sleep "${w[1]}" ;;
        @singhiozzo) # il server si ferma per quei secondi e poi recupera i suoi tick tutti insieme: a chi guarda arrivano in un colpo
            pkill -STOP -f -- "-Dexo.shot.tag=$tag-server"; sleep "${w[1]}"; pkill -CONT -f -- "-Dexo.shot.tag=$tag-server" ;;
    esac''')
open(out,'w',encoding='utf-8').write(s)
