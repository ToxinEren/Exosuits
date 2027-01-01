# Incarico: provare a smentire il piano della 4e-2

Sei un verificatore. Il piano `docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md` sta per essere eseguito da agenti che vedranno solo il loro task. Il tuo lavoro è trovare, prima di loro, ciò che nel piano è falso, impossibile, ambiguo o mancante. Non scrivi codice della mod e non correggi il piano: scrivi rilievi.

Repository: `/home/user/exosuits`, ramo `m4e-primo-istante` (in sola lettura per te: niente commit, niente file nuovi o cambiati lì dentro, nessun `graphify update`). Blocco appunti per i tuoi file: `<scratchpad>/m4e2/verifica-piano/`.

## Che cosa leggere

1. Il piano, per intero.
2. Il progetto da cui viene: `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §23.1 e §23.4-§23.9 (in fondo al file). È vincolante, salvo dove il piano, in "Decisioni del piano", dice perché cambia strada.
3. I numeri approvati: `docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md`, righe "Oggi, A" e "Pesante, A"; gli script che hanno disegnato le anteprime: `.superpowers/sdd/m4e-preparazione/script/` (`curve.py` ha la formula, `scena.py` l'ordine delle mosse).
4. Lo sfondo, solo i fatti che ti servono: `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/` (`proposta.md` §2-§5 e §9, `disegno.md`, `libreria.md`, `verifica-disegno.md`, `pilota.md` §5).
5. Il codice che il piano cita. Regola del progetto: prima il grafo (`graphify def NOME`, `callers`, `outline FILE`, `tests NOME`), poi si leggono solo le righe che servono.

I jar del gioco, con i nomi veri, per `javap` (prima `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`): `<scratchpad>/m4p2/onda/jar/<variante>.jar`. I sorgenti di GeckoLib nelle due versioni: cercali in `<scratchpad>/m4e/lib-src/` e in `~/.gradle`.

## Che cosa controllare

- **Ogni nome, firma, percorso e riga citati** esistono e sono come dice il piano; i tipi si possono usare dove il piano li mette (`core/` è Java puro; il codice comune non può nominare classi del client; `tools/check_sources.sh` ha le regole: leggilo).
- **I numeri**: la tabella JSON è quella approvata, in ogni estremo; la formula è quella di `curve.py`; al tick 5 tutto è al massimo nelle due corporature; le 39 ossa; il conto dei test task per task.
- **I segni e l'ordine delle trasformazioni** di GeckoLib, nelle due versioni (spostamento, perno, rotazione; la x invertita), e se l'asse dell'elmo del pesante si può fare con spostamento e rotazione come dice il piano.
- **Task 2, step 3**: scrivere le ossa in coda ad `applyBaseTransformations` basta davvero, nelle due versioni e nelle due passate; il test senza costruttore può raggiungere le ossa figlie (come?).
- **Task 4**: `closesAt` e il passaggio reggono in pausa, con un tick saltato, per chi non ha l'annuncio (infinito), con `play`; il riquadro di scarto; l'oggetto nell'altra mano; il nuoto (che cosa fa davvero il gioco con `swimAmount` in `setupRotations`, `prepareMobModel`, `setupAnim`; se azzerarlo all'annuncio basta, per il giocatore locale e per gli altri); un metodo di un'interfaccia comune realizzato da un mixin solo del client non rompe il server dedicato.
- **Task 1, 3 e 5**: le misure chieste si possono fare con gli strumenti che ci sono (`tools/client/suit_reference.py`, `film.py`, `m4e_shots.sh`, `m4p3_shots.sh`, `client_shot.sh`); le soglie hanno senso; ogni difetto messo apposta fa davvero cadere la prova che il piano dice.
- **Task 6**: il giocatore finto dei test può stare nel mondo del client vero? Che cosa manca.
- **Ciò che manca**: un posto del codice che disegna la tuta e che il piano non nomina; un caso di §23.4 (la tabella dell'orologio) senza una prova; un documento che diventa falso.

Una cosa che puoi provare in pochi minuti, provala (un conto in Python, un `javap`, un piccolo programma Java contro i jar): un rilievo provato vale più di uno dedotto. Niente build di Gradle, niente client vero e niente server: la macchina serve ad altri. Script corti, al più un minuto.

## Regole

- Repository pubblico: nei tuoi file nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale.
- Nessun sotto-agente. Nessuna richiesta a servizi esterni.
- Ferma solo ciò che hai avviato tu.

## Che cosa consegni

Il rapporto in `/home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/verifica-piano.md` (questa cartella è ignorata da git: qui puoi scrivere), in italiano semplice. Una tabella o un elenco di rilievi, dal più grave:

- **gravità**: *ferma* (chi esegue si blocca o costruisce la cosa sbagliata), *importante* (una prova che non prova, un caso che manca), *minore*;
- dove nel piano; che cosa non va; la prova (file e riga, comando, numero); che cosa scriveresti al suo posto, in una riga o due.

In fondo: che cosa hai controllato e torna, in poche righe. Non gonfiare l'elenco: se una parte è giusta, dillo e basta.

Nel messaggio finale: quanti rilievi per gravità, i tre che contano di più in una riga l'uno, e il percorso del rapporto.
