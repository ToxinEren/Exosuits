# Task 13: checklist, documenti, design. Rapporto

Checkout `<scratchpad>/m4p3/carte`. Primo giro: ramo `m4p3-carte`, BASE `cb60010186ec35de3c6dd24a24b318bb99f078d3`. Giro di correzioni 1: ramo `m4p3-carte-b`, FIX_BASE `54165cd7ce592e74522b221bec90aaf9858b7885`, in fondo a questo file.
Prove citate qui: `task-13-prove/`, accanto a questo file (`misure.txt` ha tutti i conti presi dagli scatti, `misure.sh` li rifà; `fogli/` gli scatti affiancati). File temporanei, scatti interi e log: `<scratchpad>/m4p3/t13/` (qui `t13/`).

**Stato: finito il giro di correzioni 1; manca solo la voce 3 della ripresa, i numeri delle corse finali.** Commit, firmati, non spinti. Quelli del primo giro sono qui come stanno ora sul ramo della parte, con accanto il nome che avevano (stesso `git patch-id`); non toccano `src/` né `tools/`:

| Commit | Che cosa |
|---|---|
| `44cb7fa` (era `0c0f473`) | la checklist `m4p3-grafica-pesante.md`, prima stesura |
| `97fe644` (era `7158bf2`) | `README.md`, `docs/arte/README.md`, `docs/compat.md`, le note in testa alle tre checklist vecchie |
| `44bdd86` (era `897ddc4`) | il pacchetto dei venti telai |
| `a4f30ec` (era `5142944`) | i design: le frasi vecchie, ciò che l'esecuzione ha cambiato in §14, la §15 nuova |
| `fa9c8bf` (era `ae45002`) | la checklist corretta con gli scatti dei suoi passi; il punto 7 della nota alla 4p-1; quattro fatti nella §15 |
| `641537b` (era `946bcb0`) | il punto 10 della nota alla 4p-1 (la cima dell'elmo); l'inventario su 1.20.1 e i passi riguardati lì |
| `6bbf314` | giro 1: le tre checklist (voci 2, 6-10) |
| `5218267` | giro 1: il design, §14.6 e §15 (voci 1, 4, 5) |
| `334f7a1` | giro 1: nella §15, i rimedi della rilettura uno per uno (voce 4) |

## Per riprendere

- Resta la voce 3 della ripresa: con i numeri delle corse finali si passa la tabella "Da ricontrollare", più sotto, una riga alla volta. È rifatta dopo il giro di correzioni 1.
- **La checklist nasce da `t13/bozza/*.md`**: si corregge lì, poi `python3 -I t13/unisci.py`, che la riscrive nel checkout e ne controlla i passi.
- **Il design no**: si corregge nel file. `t13/correggi_design1.py`, `correggi_design2.py` e `correggi_design3.py` sono già applicati, come i `correggi_bozza*.py` e tutti i `t13/giro1/correggi_*.py`: non rilanciarli.
- La tabella "Da ricontrollare" la fa `python3 -I t13/tabella_finale.py`: cerca le frasi per le parole e ne scrive la riga di adesso. Se una frase non c'è più, lo dice.

## Che cosa c'è

- **`docs/test-in-gioco/m4p3-grafica-pesante.md`**: i ventuno passi di RP§4.1 nella forma e con i titoli di quella della 4p-2, e in fondo le quattro domande aperte. Le differenze da RP§4.1 sono qui sotto.
- **`docs/test-in-gioco/m4p3-venti-telai/`**: `pack.mcmeta` e le due funzioni, in `functions/` per 1.20.1 e in `function/` per 1.21.1, uguali fra loro; ognuna finisce con `return 1`.
- **`README.md`** (stato, design, conti dei test, sequenze e strumenti, checklist, piani), **`docs/arte/README.md`** (la sezione "Telaio pesante"; una riga in "Dove sta cosa"; una frase sotto i colori del Rottame, senza toccare la riga che legge `TierPaletteTest`), **`docs/compat.md`** (una frase sola: la misura dei fotogrammi dice ora quale checklist).
- **Le note** in testa a `m4p1` (12 punti, con quello sul secchio del giro 1), `m4p2` (7) e `m4d` (una riga), ognuna riletta sul passo che corregge, senza rinumerare niente.
- **I design**: nel pesante le frasi sbagliate delle sei liste e le quattro dell'incarico, §14 dove l'esecuzione l'ha cambiata, la §15 "Riporti della 4p-3", e in §11 e §13 il segno delle voci chiuse; in quello della M4 una riga (:732). Quello della M3 non aveva niente da correggere.

**Dove la checklist si stacca da RP§4.1**, oltre a ciò che chiede il brief:

| Passo | RP§4.1 | Checklist | Perché |
|---|---|---|---|
| 2 | di fronte, nessuna vista | `180 -20` | con `180 -15` le punte dei piedi escono dallo schermo (`02-pesante-fronte`) |
| 3 | un salto solo | anche "il personaggio fa un passo avanti, e il pesante riempie lo schermo" | si vede uscendo, e sembra un difetto se nessuno lo dice |
| 8 | di notte e nella scatola | le luci sono elencate una per una, da davanti e da dietro | quella sul fianco della gamba è piccola: senza l'elenco sembra di troppo |
| 9 | accese e spente | anche chi porta la tuta guardando in giù, e l'elmo rotto con la cella carica | la correzione del coordinatore sugli occhi, e il caso senza scatti dell'incarico |
| 12 | davanti, di lato, da dietro | guardando in su lo sguardo è girato di 15 gradi; il torso si toglie da due blocchi con l'inclinazione −45 | con lo sguardo dritto non si vede nulla (0 pixel); con −13 il clic toglie una gamba |
| 15 | soffitto di 1,5; dormire | soffitto di 2; il letto **si rifiuta** | a 2 il gioco mette già a carponi; con un telaio addosso non si dorme (design M3 §12.3) |
| 16 | con la cecità "quasi nero" | **tutto nero** | ogni pixel della zona è (0,0,0) |
| 18 | contare le celle | contare le tute, e il conto lo dà un comando | dall'alto la cella del pesante è un filo, e due sono coperte |

## Passo per passo: che cosa rende vera ogni attesa

"Mio" vuol dire visto in una corsa usa e getta di questo task, nel client di sviluppo di 1.21.1-neoforge, con lo stesso `/tp` e lo stesso comando della checklist; i nomi sono gli scatti in `t13/viste/`. Le righe di codice sono del checkout. Il codice sta in `src/main/java/com/toxineren/exoframes/`.

| Passo | Che cosa la rende vera | Dove si è visto o misurato |
|---|---|---|
| 1. Avvio | l'aggancio della telecamera deve trovare il suo punto o il gioco si chiude (`defaultRequire: 1`, `redstone_exoframes.mixins.json:19` delle due versioni); le due righe cercate le scrivono `client/SuitDraw.java:98` e `compat/impl/client/SuitRendererImpl.java:158` | nessuna riga nei log delle mie corse; `log-check.txt` vuoto in quelle finite |
| 2. All'aperto | `BuildLook.HEAVY`, fattore 1,5 (`client/BuildLook.java:57`); `client/SuitCamera.java:62`; i due `CameraDistance12*Mixin` | controllo `telecamera` di `m4p1_shots.sh`; mio: `02-pesante`, `02-oggi`, `02-oggi-fronte`; `02-pesante-fronte-20` e `02-oggi-fronte-20`: interi, piedi compresi. Lo stesso su 1.20.1-forge (`02c-*`) |
| 3. Sotto un tetto | l'aggancio cambia la distanza **prima** di `getMaxZoom`, che la accorcia contro i blocchi (`CameraDistance120Mixin:24`, `…121Mixin:25`); la distanza segue il torso indossato (`SuitCamera.java:42`), quindi salta insieme alla tuta | mio: `03-tetto`, `03-tetto-35`, `03-tetto-fronte`, mai dentro la pietra; `03-uscita`, `03-rientro`; nel log `Camera dist=` 6, 4, 6, 4, una riga per cambio. Che il movimento non tremi lo vede solo il PC |
| 4. Piazzati | la geometria e l'atlante generati, provati da `HeavyGeometryTest` | controlli `fronte` e `retro` di `m4p3_shots.sh`; mio: `04-fronte`, `04-retro`, `04-trequarti` |
| 5. Usura e colori | la copia dello stato la sceglie `SuitBoneRules.visible` (`compat/client/SuitBoneRules.java:89`) con `SuitView.visualState` (`compat/client/SuitView.java:72`), i colori `SuitBoneRules.rgb` (`SuitBoneRules.java:147`); che ogni stato sia più scuro lo controlla il generatore (`check_art.sh`) | mio: `05-retro-0…3`, `05-fronte-0…3`, `05-colori-*` |
| 6. Strisce | nessuna coppia di facce esposte sullo stesso piano: il controllo del generatore e `HeavyGeometryTest` | mio: le sei viste contro `suit_reference.py compare`, 2, 7, 0, 0, 4 e 3 pixel diversi su 51 119-278 360. I puntini di una scheda vera li vede solo il PC |
| 7. Occhi | la fessura dell'elmo, che da sotto li copre; `GlowMaskTest`, `HeavyGeometryTest` | controllo `occhi`; mio: dal pilastro 184 pixel in 56x14; da terra 0 a 3, 5, 8 e 12 blocchi. "Da lontano qualche puntino" è calcolato (RP§5.1: 10 pixel a 16) |
| 8. Notte e scatola | la passata delle luci a luce piena (`SuitRendererImpl.java:259`), solo sui texel della maschera | controlli `luci-fronte` e `luci-retro`; mio: `08-*`, di spalle 190 pixel la cella dell'armato e 227 il nudo, di fronte da terra 0 l'armato, gli occhi 184 |
| 9. Accese e spente | accesa o spenta: `SuitRendererImpl.java:258-260`, spenta con `UNLIT_COLOR` 0x383838 (`:239`); la testa al più 20 gradi in giù (`:177`, `BuildLook.headDownLimitDeg`); gli occhi rotti sono nell'atlante (`GlowMaskTest`) | mio, di notte: occhi 90 pixel in 36x9, spenti 0; nudo 88 e 0; di spalle 154 e 0; guardando in giù 43 a 25 gradi e 20 a 30; guardando in giù di 28 gradi, come nel passo, 37 di notte in 36x7 e 40 di giorno; elmo rotto 54, solo i quattro trattini di fuori |
| 10. Stazione | 22 pixel per blocco (`BuildLook.previewPxPerBlock`); la vista dell'anteprima viene dal telaio, cella compresa (`client/StationLayout.java:421`); maiuscole e clic sul posto della cella la smontano (`StationLayout.placeButton`, `:623`) | controlli `anteprima` e `bordi` di `m4p2_shots.sh`; mio: `10-fronte-accesa` 38 pixel, `10-fronte-spenta` 0; di spalle la cella 165 pixel in 27x11; tolta con maiuscole e clic 0; rimessa, 38 e 165 di nuovo (`10c-*`, 1.20.1-forge) |
| 11. Inventario | niente della mod: la scala è quella del gioco (passo 17 della 4p-1) | mio: `11-inventario`, 1.21.1-neoforge, la tuta tagliata al riquadro; `11c-inventario`, 1.20.1-forge, la tuta esce dal riquadro, copre in parte gli slot e spunta sopra la finestra |
| 12. Pilota | il pilota segue il busto: `PilotPose.crouchShiftPx` (`client/PilotPose.java:128`), da `onScale` (`:273`), e `SuitLayer.render` lo toglie alla tuta; i numeri in `BuildLook.HEAVY`; `PilotPoseTest` | controlli `finestra`, `torso`, `accovacciato`; mio: guardando in su, girato di 15 gradi, 108 pixel accovacciato e 124 in piedi, dritto 0; con i comandi della checklist (`12-*`, contro lo stesso scatto con il pilota invisibile): in piedi 2382 pixel in 58x65, accovacciato 1492 in 50x47; da dietro, guardando in giù di 30 gradi, 0; di lato nulla sopra il collo; il clic a −45 toglie il torso e gli spallacci, il clic dopo entra; con le gambe montate 2440 in piedi e 1268 accovacciato, in 42x47; con il torso, su 1.20.1-forge (`12c-*`), nulla da dietro, di lato e di fronte, in piedi e accovacciato |
| 13. Braccio | `client/FirstPersonArm` con i valori di `BuildLook.HEAVY`; `FirstPersonArmTest`, e `HudLayoutTest.groupAvoidsTheHeavyArm` per la barra degli oggetti | controlli `criteri`, `nudo`, `mancino`, `mappa` di `m4p1_shots.sh`, sulle quattro varianti; niente di mio |
| 14. Pugni | `PilotPose.handShiftPx` (`:151`) e `onBeforeHand` (`:303`); `PilotPoseTest` | scatti `pugno-spada`, `pugno-piccone`, `china-pugno` del Task 10; mio: le quattro viste della checklist (`14-*`): gli oggetti nei pugni anche accovacciato |
| 15. In movimento | il letto: `frame/SuitRestrictions.java:35`; barche e cavalli: `frame/SuitTick.java:161` | mio: `15-*`, nessun pezzo staccato; a carponi la tuta è distesa; `15-dorme`, il rifiuto. Il movimento vero lo vede solo il PC |
| 16. Effetti | la nebbia della cecità chiude a 5 blocchi (design §14.8); la tuta è uno strato, e `SuitLayer.render` non chiede se il giocatore è invisibile (`client/SuitLayer.java:45`); con il contorno il lotto delle luci segue il gioco (`SuitRendererImpl.java:269`) | mio: `16-*`, tutti e cinque gli effetti |
| 17. Opzioni | nessuna riga della mod dipende dalla grafica | mio: con "Semplice" e "Favolosa!" 0 pixel diversi da "Sofisticata", tute e braccio. Le scale 3 e 4 non le ha provate nessuno: lo dice "Il cloud non prova" |
| 18. Venti | le due funzioni | mio, su 1.20.1-forge e 1.21.1-neoforge: "returned 1", conto 20 e 20, i venti tutti nello schermo; `venti-pesanti-f3` ha la riga `fps`. I fotogrammi li misura solo il PC |
| 19. Mod di grafica | i nomi degli agganci esistono; il resto è un'incognita | nel cloud non si prova, e il passo lo dice |
| 20. Secondo giocatore | gli occhi: RP§5.1, calcolato (testa in giù: 0 pixel a 4 blocchi, 18 a 5, 44 a 8); la testa dalla schiena da 35 gradi: RV§3.5, e rifatto nel giro 1 con la vista del passo (`giro1/passo20.txt`), calcolato; lo spettatore: `SuitCamera.onDistance` guarda l'entità che la telecamera segue, non chi guarda (`SuitCamera.java:42`), e il controllo `telecamera` lo prova con un'altra entità | nel cloud non c'è un secondo giocatore, e la checklist lo dice |
| 21. Fine | le cinque righe note del log sono quelle della checklist della 4p-2 | i log delle mie corse |

**Le scritte.** Quelle del gioco base, in italiano, cercate nei file di lingua delle due versioni: ci sono tutte (`t13/lingua.py`). Quelle della mod, e i file nominati, li cerca `t13/controlla_checklist.py`: mancano solo gli scatti di riferimento che arrivano con le corse finali.

## Che cosa ha detto il client vero

- **Dormire con il pesante addosso non si può**, e non è una novità: il letto si rifiuta con ogni telaio, "Leave the exoframe first" (design M3 §12.3). La voce del registro "nessuno ha guardato il dormire" si chiude così; la checklist controlla il rifiuto.
- **Cecità**: a 6 blocchi la tuta non è "quasi nera", è nera del tutto. A 4 blocchi il telaio di oggi si intravede.
- **Uscendo con V in terza persona** il giocatore fa un passo avanti: si vede fra le gambe del pesante, che riempie lo schermo.
- **La testa del pilota che esce dalla schiena** si vede da sé solo con lo sguardo girato di una quindicina di gradi: 108 pixel accovacciato (`195 -50`), 124 in piedi (`195 -80`), a sinistra della cella; con lo sguardo dritto 0.
- **I venti pesanti dall'alto**: la cella è un filo rosso, e due sono coperte dalle teste davanti.
- **Accovacciato, di fronte, gli occhi del personaggio non si vedono**: stanno dietro la traversa in alto della finestra. Si vedono la bocca e il mento, il petto, le mani e la cintura. La prima stesura diceva "la testa, il busto e le braccia": corretta nella checklist e nella nota alla 4p-1.
- **Con il torso vanno via anche gli spallacci**: sono dello stesso pezzo. Ora lo dicono il passo 12 e la nota alla 4p-1.
- **Il passo 23 della 4p-1** (la testa si ferma a 20 gradi) con la grafica vera: della cresta marrone, a 0 e a 20 gradi si vede solo il dietro; a 45 compare la cima, 8 pixel sopra 24; a 70 la cima è 17 e il dietro 21 (`testa-1.21.1-neoforge/cresta.txt`). La frase vecchia "la faccia di sopra è ora più grande del dietro" non vale più: il punto 10 della nota lo dice.
- **La cella rimessa in creativa** resta anche sul puntatore (è la regola della creativa, `m4a-stazione.md`): il passo 10 lo dice, se no sembra un difetto.

## Corse, rosse e verdi

Tutte con `EXO_ACCEPT_EULA=true bash …/modelli/posto.sh bash t13/viste.sh <variante> <cartella> <gruppo>`; prima, a vuoto, `PROVA=1`, che controlla solo i passi ("OK passi" per ogni gruppo). In `task-13-prove/<corsa>/` ci sono i passi e l'uscita.

| Corsa | Che cosa | Uscita |
|---|---|---|
| `venti`, 1.20.1-forge, prima | il pacchetto | **1**: il passo `difficulty peaceful` è rifiutato, perché il server dell'arnese è già così. Errore mio, non del pacchetto. Tolto |
| `venti`, 1.20.1-forge, seconda | il pacchetto | 0: "returned 1" due volte, 20 e 20 |
| `viste`, 1.21.1-neoforge | passi 2-9 e parte del 12 | **1** in fondo, dopo gli scatti buoni: il pesante di `debug place heavy bare` non ha la cella, quindi da fuori non si entra. Errore mio; ciò che mancava è passato a `resto` |
| `moto`, 1.21.1-neoforge | passi 15, 16, 18, e il 3 nel log | 0: 20 e 20 |
| `stazione`, 1.21.1-neoforge | passo 10 | 0; i due scatti "retro" erano a 90 gradi, non a 180: rifatti in `testa` |
| `semplice`, `favolosa`, 1.21.1-neoforge | passo 17 | 0 e 0 |
| `resto`, 1.21.1-neoforge | passi 2, 9, 11, 12, 14 con i comandi della checklist | 0 |
| `testa`, 1.21.1-neoforge | passo 23 della 4p-1; passo 10, di spalle e senza cella | 0; per rimettere la cella il clic era sulla casella sbagliata (errore mio): rifatto in `rimessa` |
| `rimessa`, 1.20.1-forge | passo 10, la cella tolta e rimessa; passo 2; la cecità | **1** sullo scatto della cecità: l'arnese rifiuta uno scatto di un colore solo, e qui i 518 400 pixel sono tutti (0,0,0), con l'interfaccia nascosta. È ciò che il passo 16 dice. Il resto è passato a `rimessa2` |
| `rimessa2`, 1.20.1-forge | passo 12 con il torso; gli occhi del piazzato (nota della 4p-2, punto 6); passo 11 | 0 |

## Da ricontrollare dopo le corse finali

Valori misurati finora, o frasi che diventano vere con le corse finali e gli scatti di riferimento del Task 12. Le righe sono quelle di adesso.

| File | Riga | Frase o numero | Dove guardare |
|---|---|---|---|
| `README.md` | 35 | 318 test in mondo | le quattro righe di `run_gametests.sh` sul ramo unito |
| `README.md` | 43 | `m4p1_shots.sh`: diciannove controlli, "circa nove minuti" | i tempi delle quattro corse finali di `m4p1`, da arrotondare (qui 498 s, cioè 8 minuti e 18, su 1.21.1-neoforge) |
| `README.md` | 43 | `m4p3_shots.sh`: cinque controlli, "circa due minuti e mezzo" | i tempi delle quattro corse finali di `m4p3` (qui 144 e 149 s) |
| `README.md` | 43 | `m4p2_shots.sh` "circa quattro minuti" e `m4d_shots.sh` "da sei a sette minuti" | i tempi delle quattro corse finali di `m4p2` e di `m4d` (qui 238 s la prima) |
| `m4p3-grafica-pesante.md` | 5 | il peso dei jar, 1,5 e 1,2 MB | `ls -l` dei quattro jar finali |
| `m4p3-grafica-pesante.md` | 37 | la data, 25 dicembre 2026 | il giorno delle corse finali |
| `m4p3-grafica-pesante.md` | 39 | 516 JUnit, e quanti per classe | il conto della CI sul ramo unito; l'ondata finale può aggiungerne |
| `m4p3-grafica-pesante.md` | 41 | 318 test in mondo | come sopra |
| `m4p3-grafica-pesante.md` | 49 | 15 pixel su 99 980, ammessi 30 | riga `fronte` delle quattro corse di `m4p3` (qui 15 e 16) |
| `m4p3-grafica-pesante.md` | 50 | 23 pixel su 96 592 | riga `retro` delle quattro corse (qui 23 e 24) |
| `m4p3-grafica-pesante.md` | 55 | sedici corse passate; `oggi` 0 su 12 762; il server dedicato e i due telai riletti | il rapporto del Task 12, e i suoi log dei server |
| `m4p3-grafica-pesante.md` | 59 | i sei nomi degli scatti nuovi, due varianti | i file che il Task 12 mette nel repository |
| `m4p3-grafica-pesante.md` | 65 | gli scatti delle due cartelle vecchie rifatti | come sopra |
| `m4p3-grafica-pesante.md` | 171 | `pugno-spada` e, la riga dopo, `pugno-piccone`, che oggi non ci sono ancora | come sopra |
| `m4p1-pesante-dentro-e-fuori.md` | 35 | gli scatti rifatti | come sopra |
| `m4p1-pesante-dentro-e-fuori.md` | 43 | i due scatti del pugno | come sopra |
| `m4p1-pesante-dentro-e-fuori.md` | 46 | diciannove controlli | `tools/client/m4p1_shots.sh` sul ramo unito |
| `m4p2-pesante-banco-e-stazione.md` | 14 | gli scatti rifatti | i file del Task 12 |
| design del pesante | 1074 | 310 KB per jar | i quattro jar finali contro quelli di `main` prima della 4p-3 |
| design del pesante | 1116 | 20 e 30 pixel ammessi | `REF_MAX` nei due script, se una variante Fabric ne chiede di più |
| design del pesante | 1117 | il tempo di `m4p3_shots.sh` | le corse finali |
| design del pesante | 1121 | 588 pixel della cella | riga `cella` delle corse finali |
| design del pesante | 1127 | un'ora e mezza per le sedici corse | il diario delle corse finali |
| design del pesante | 1151 | 0 pixel da dietro e `50x47+455+306` di fronte, una variante; senza il rimedio 288, `42x70` e `65x80` | riga `accovacciato` delle quattro corse di `m4p1`, gli stessi numeri della voce di §15; i tre valori senza il rimedio vengono da prove fatte apposta, e le corse finali non li rifanno |
| design del pesante | 1176 | la barca posata sulle quattro varianti | riga `mira` (`barca`) e fine dell'esecuzione C delle quattro corse di `m4p1` |
| design del pesante | 1185 | 15 e 23, 16 e 24 pixel sbagliati; le luci; due varianti sole | le quattro corse di `m4p3` |
| design del pesante | 1187 | 0 su 20 458 il pesante, una variante; 0 su 12 762 il telaio di oggi, `oggi`, "sulle quattro varianti" | riga `oggi` delle quattro corse di `m4p1`; per il pesante nessun controllo, si fa a mano: `python3 -I tools/client/suit_reference.py compare <m4p1>/piazzato-pesante.png <m4p1>/vuoto.png --camera 0.5,-60,-8.5,0,0 --suit heavy:0.5,-60,0.5:180:armed:0:on`. Fatto sulle tre varianti finite (le due Fabric e 1.20.1-forge): 0 su 20 458 ogni volta (`giro1/piazzato-pesante.txt`) |
| design del pesante | 1188 | i valori misurati, solo su 1.21.1-neoforge | le quattro corse di `m4p1`: scrivere l'intervallo |
| design del pesante | 1189 | i valori misurati, solo su 1.21.1-neoforge | le quattro corse di `m4p2` |
| design del pesante | 1190 | `6.0000 4.0000 6.0000 4.0000`, due varianti | riga `telecamera` delle quattro corse |
| design del pesante | 1191 | 0 e 1499 pixel, una variante | riga `accovacciato` delle quattro corse |
| design del pesante | 1195 | 144 e 149 s; 498 s (A 244, B 85, C 152); 238 s; 33 scatti | le corse finali, e i tempi di `m4d`. La C ora dura qualche secondo in più: la barca, e un secondo per ogni blocco rimesso |
| design del pesante | 1199 | 310 KB, 1,50-1,51 MB | i jar finali |
| design del pesante | 1200 | 516 e 318 | la CI sul ramo unito |
| design del pesante | 1207 | `braci`, e la voce di `docs/compat.md` su cartelli e menu in alto | vere quando le correzioni di chi fa l'ondata sono unite: `arm_measure.sh`, "Limiti noti e rinvii" |
| design del pesante | 1213 | 231x170 e 4,61 %, una variante | riga `criteri` delle quattro corse di `m4p1` |
| design del pesante | 1215 | la cima alla riga 77, nessun pixel sui bordi, una variante | righe `anteprima` e `bordi` delle quattro corse di `m4p2` |
| `docs/compat.md` | 325 | la barca su 1.20.1-fabric e 1.21.1-neoforge; `telecamera` su 1.21.1-neoforge e 1.20.1-forge (stessa riga) | righe `mira` e `telecamera` delle quattro corse di `m4p1`: diventano quattro varianti |
| `tools/client/README.md` | 263 | la barca su due varianti (tabella dei controlli, `mira`) | come sopra; il file è di chi fa l'ondata |
| `tools/client/README.md` | 266 | `visuale` con lo spettatore su due varianti | riga `visuale` delle quattro corse; come sopra |
| `tools/client/README.md` | 267 | `telecamera` su due varianti | riga `telecamera` delle quattro corse; come sopra |
| `tools/client/README.md` | 384 | i tempi di `m4p1` (498 s, una variante), `m4p2`, `m4p3` e `m4d` | il diario delle corse finali; come sopra (:385 dopo l'unione con `m4p3-corregge-resto`) |

Della barca nel client la §15 dice il rosso (senza l'aggancio di Fabric `m4p1_shots.sh` si ferma al suo passo, prova 09 del Task 14). Le corse verdi sono quelle finali di `m4p1`.

## Comandi di fine task

Primo giro, su `946bcb0` (ora `641537b`), albero pulito (`task-13-prove/fine-task.txt`): `check_sources.sh` `OK sources`; `check_data.sh` `OK data`; `check_art.sh` `OK art` (97 s, a priorità bassa); `arm_measure.sh --selftest` `OK arm_measure`; `client_shot.sh --selftest` `OK passi`; `measure_lib.sh --selftest` `OK measure_lib`; `suit_reference.py --selftest` `OK suit_reference: 49 casi`.

`git diff --stat cb60010 -- src tools` è vuoto, quindi build, `check_jars.sh` e test in mondo si saltano (vincoli del piano). **I JUnit li ho rifatti lo stesso**, perché `TierPaletteTest` legge `docs/arte/README.md`, che questo task cambia: 514 per variante, 0 falliti, sulle quattro (`task-13-prove/junit.txt`; nei testi c'è 516, con il Task 14).

Il passo 5 del brief: le righe con "segnaposto" rimaste parlano del segnaposto del torso, dell'icona o di cose passate; `grep -c 'arriva con la parte 4p-3' README.md` 0; `grep -c 'm4p3_shots\|m4p3-grafica-pesante' README.md` 2. `git diff --check` pulito. `tools/art/names.py` sui file cambiati: le stesse righe della BASE (3 nel `README.md`, una in altri tre), nessuna nuova.

## File cambiati

`README.md`; `docs/arte/README.md`; `docs/compat.md`; `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`; `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`; `docs/test-in-gioco/m4d-grafica.md`, `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md` (solo le note in testa); nuovi `docs/test-in-gioco/m4p3-grafica-pesante.md` e `docs/test-in-gioco/m4p3-venti-telai/` (cinque file). `graphify-out/` non toccato.

## Correzioni del coordinatore all'incarico (arrivate a lavoro in corso)

Valgono al posto delle frasi dell'incarico, nella checklist, in `docs/arte` e nel design:

1. **Gli occhi da terra** (RJ §3.3, RP §5.1, calcolati a 960x540). Testa della tuta dritta: nulla fino a 5 blocchi, più lontano al più dieci pixel. Quando chi la porta guarda in giù, per esempio verso chi è a terra: 18 pixel a 5 blocchi, circa quaranta fra 6 e 8, circa venti a 10-12 (la testa scende al più di 20 gradi). Non è un caso raro: succede ogni volta che chi porta il pesante ti guarda.
2. **Un po' più scuro del telaio di oggi**: con i colori del Rottame e con i pezzi non rotti, non "con gli stessi colori". Misurato, pezzi interi: 57 contro 61 di luce media su 255, un quindicesimo in meno.
3. `china-oggi` e `china-pugno` di `m4p1_shots.sh` sono presi **di fronte**, con la telecamera di `pugno-piccone` (`90 -20`), non da dietro.

## Riletto da me

Riletto il diff intero, e la checklist un passo alla volta contro gli scatti. Corretto rileggendo, oltre a ciò che sta in "Che cosa ha detto il client vero":

- passo 1: nominava solo l'aggancio della telecamera; sulle due 1.20.1 ci sono anche quelli della portata;
- passo 10: il posto della cella è a sinistra, sotto i sei pezzi, non "in basso a sinistra";
- passo 14: la spada è nel pugno a sinistra, con la punta in giù a destra (erano scambiati);
- passo 17: la stazione si riapre senza la tuta addosso, con il suo `/tp`.

**Che cosa resta senza prova nel client**, e la checklist lo dice: i jar di produzione, una scheda vera, un secondo giocatore, le mod di grafica, le scale 3 e 4, quanto è fluido il movimento. Una cosa che lei non dice: le risposte in italiano vengono dai file di lingua del gioco, non da uno scatto, perché l'arnese gira in inglese.

## Per chi coordina, fuori dai miei file

- **`docs/memoria/`** ha righe rimaste indietro con la telecamera: `trappole.md:76` e `:78`, `come-si-fa.md:103`, `LEGGIMI.md:34`.
- **`tools/client/README.md`** dà le altezze degli occhi senza quella del pesante, e a :312 dice "i quattro … sui log", che sono cinque (è già il minore 26). Il commento di `tools/client/client_shot.sh`, riga 439, dice "Rapida": la voce del gioco è "Semplice".
- **Il grafo** è indietro rispetto ai documenti (i titoli nuovi): nel mio checkout non l'ho aggiornato.
- **`TierPaletteTest` può non girare** quando cambia solo `docs/arte/README.md`: `build.gradle.kts` non lo dichiara fra gli ingressi di `test`, e la cache di Gradle, accesa anche in CI, rende il risultato vecchio. Qui `:1.20.1-fabric:test` e `:1.21.1-fabric:test` venivano da lì, e li ho rifatti con `--no-build-cache`. Basta una riga, `inputs.file` di quel documento. C'era già prima di questa parte.
- **La gara di `m4p1_shots.sh`** (`@attendi 1` fra un `setblock` e il clic) è ora nella §15 del design, con la rilettura e l'ultima revisione (giro 1). `tools/client/README.md` non la dice, nemmeno su `m4p3-corregge-resto` a `8848d4a`: una riga starebbe bene fra le "Regole degli scatti misurati", o accanto ad `@attendi`.
- **Righe del design lasciate com'erano** di proposito, perché stanno fra le "Sezioni superate da questa" di §14: 187, 190, 246, 262, 267, 268, 276, 347, 419, 498, 501, 588, 656, 659-660; la 522 è coperta dall'elenco di §12.
- `docs/compat.md` e la checklist della 4p-1 li cambiano anche altri: di miei ci sono, nel primo, la sola frase sui fotogrammi (:217) e, nella seconda, la sola nota in testa.

## Giro di correzioni 1

25/12, ramo `m4p3-carte-b`, FIX_BASE `54165cd7ce592e74522b221bec90aaf9858b7885`. Fatte le voci 1, 2, 4-7 e 9-11 di `task-13-ripresa.md`, e la 8, che era facoltativa. **La 3 no**, come chiesto: i suoi numeri sono nella tabella "Da ricontrollare", qui sopra, rifatta. Solo testo: niente Gradle, client o server. Commit `6bbf314` (le checklist), `5218267` e `334f7a1` (il design), firmati, non spinti. Prove in `task-13-prove/giro1/` (qui `giro1/`).

| Voce | Che cosa è cambiato | Dove |
|---|---|---|
| 1. Le regole del generatore | la regola sulle parole di un cubo (`checks.known_words()`, la prima di `check()`); nella voce sulle facce, il cubo e la copia contano come gli altri, e una faccia coperta cade solo se lo è da tutti e due i lati | design §14.6, :1081 e :1084 |
| 2. I passi della C | la terza esecuzione posa una barca a 5,34 blocchi, e aspetta un secondo fra un blocco rimesso e il clic. Fuori da `tools/` è il solo testo che racconta la sequenza | nota della 4p-1, punto 12 |
| 4. §15 | tre voci, nella forma di quelle della §13: la rilettura a fondo, l'ultima revisione, la gara fra un `setblock` e il clic | design :1206-1208 |
| 5. I tempi | 42 prove (invariate); `check_art.sh` da 62 a 80 s; "circa un secondo di CPU" al posto di 1,07 | design :1198 |
| 6. **Passo 20** | `0 20` al posto di `0 -20`; prima si riallinea chi ha il pesante; il passo dice che cosa vede il secondo giocatore, e dove | `m4p3-grafica-pesante.md` :228 |
| 7. Minori | i passi 19 e 20 dicono che il cloud non li ha provati, e la riga 57 non li comprende più; `place` senza pezzi non mette la cella (:90); nella tabella ci sono il telaio piazzato, `accovacciato` di §14.13 e i "circa nove minuti" | stessa checklist; tabella |
| 8. L'anello arancione | "con i pezzi se ne vede solo un tratto, dal lato della barra degli oggetti" | nota della 4p-1, punto 8 |
| 9. Il secchio | la nota della 4p-1 dice che la parte sul secchio del passo 24 è nuova e si fa con questi jar anche a passo già fatto, da dove si comincia, perché non in creativa, come si finisce e dove va l'esito (punto 11); la 4p-3 ci rimanda e dice che cosa è provato nel cloud e che cosa no | nota della 4p-1, :33 e :45; `m4p3-grafica-pesante.md` :21 |
| 10. "Piedi compresi" | tolto dalle tre frasi che servono a riconoscere i jar; "quasi intero (guardando dritto i piedi restano tagliati dal bordo, come nel telaio di oggi)" | `m4p3-grafica-pesante.md` :5 e :17, nota della 4p-1 :33, nota della 4p-2 :11 |
| 11. Cartelli e menu in alto | **niente nella checklist**: nessun passo lo incontra (sotto) | — |

### Come l'ho controllato

**Voce 1.** Nel codice: `known_words` salta le copie, e delle decalcomanie non guarda il materiale; `surfaces.cull` tiene una faccia se uno dei due lati la vede; i cubi ruotati e le decalcomanie tengono le loro. Coincide con i messaggi di `d7f34e5` e `5556516`. Il "63 volte" che stava accanto non valeva più, perché da `d7f34e5` i rilevatori guardano anche le copie: l'ho ricontato, e ho scritto "più di sessanta volte" (63 le coppie dello studio, 67 le righe di oggi):

```
$ python3 -I -B alla-lettera.py <checkout>                      # surfaces.py di oggi
con la regola: 0
alla lettera, per rilevatore: {'straight_overlaps': 51, 'end_overlaps': 16, 'parallel_overlaps': 0} somma 67 | righe 67
$ python3 -I -B alla-lettera.py <checkout> surfaces_prima.py    # quello di d7f34e5^
alla lettera, per rilevatore: {'straight_overlaps': 51, 'end_overlaps': 8, 'parallel_overlaps': 0} somma 59 | righe 59
```

**Voce 2.** `m4p1_shots.sh` in questo checkout: 19 `verdict` e `judge`, uno per nome; 42 immagini in una corsa finale, meno le nove di `client_shot.sh` (tre per esecuzione), fanno 33; `"@attendi 1" "@click destro"` in `hit_floor` (:632). La barca è già in `README.md`, `docs/compat.md` e `tools/client/README.md:245`; quest'ultimo racconta anche i passi della C, e il secondo in più non lo dice (è di `tools/`, non mio).

**Voce 4.** Le fonti: i verdetti in `onda/` (la rilettura: nessun rilievo sul gioco, uno sul testo, quattro sul generatore; le tre letture finali: quattro rilievi minori), i commit che li chiudono, e per la gara la prova 11 del Task 14: "A: 60 clic, 57 posati, 3 persi", "B (con @attendi 1): 30 clic, 30 posati, 0 persi". Dei quattro sul generatore tre hanno cambiato le regole (`d7f34e5`, `5556516`), il quarto il suo README e una prova (`5c66f9c`): il terzo commit lo dice. Che i tre file si rifacciano identici l'ho riprovato (`generatore.txt`):

```
$ time nice -n 19 python3 -I tools/art/heavy.py --out …/giro1/gen      # real 5,8 s, user 5,4 s, uscita 0
atlante 3f9fa27f174102e5   maschera 6de9c9050a11c682   ossa 084f9a230016c2fd
$ cmp dei tre file con quelli in src/main/resources                    # uguali, tutti e tre
```

**Voce 5.** `heavy.py` con un cubo in meno ("cockpit floor"), tre volte: 1,087, 0,835 e 0,919 s di CPU, uscita 1, 0 file scritti (`forma-sbagliata-dopo.txt`). `check_art.sh` a priorità bassa, mentre girava una corsa finale: 62 s; con gli 80 di chi coordina fa l'intervallo che ho scritto. I 97 s del primo giro non li ho usati: erano su `946bcb0`, che le correzioni al generatore non le aveva.

**Voce 6.** Rifatto il conto con la geometria che sta nel gioco, con la vista esatta del passo (`passo20.py`, `passo20.txt`): lui nel pesante a quattro blocchi, io accovacciato, 960x540, mirino in (480; 270).

| Io guardo in su di | testa, lui a `0 20` | testa, lui a `0 -20` |
|---|---|---|
| −30, 0 e 30 gradi | niente | niente |
| 35 | 100 pixel, `50x2+455+299` | niente |
| 40 | 180 | niente |
| da 45 a 90 | 238, `52x5+454+298` | niente |

La cella, a `0 20`: `66x26+447+255` in piedi, cioè sul mirino; `70x30+445+303` accovacciato, cioè poco sotto. A `0 -20` non si vede nemmeno la cella: il rilievo della revisione è giusto. Con una skin a due strati la striscia comincia a 30 gradi. Senza la tuta addosso a lui (occhi a 1,62, sguardo dritto) con la skin semplice non si vede niente fino a 75 gradi, e con quella a due strati solo a certi angoli (90 pixel a 45, niente a 60): il `wear` su di lui serve. Il resto del passo torna: "ti vede intero" con `-10`, gli occhi, lo spettatore.

**Voce 7.** `place`: `ExoframeCommand.place` mette pezzi e cella carica solo con `scrap`; `DebugWear.wear` mette la cella sempre.

**Voce 8.** Gli scatti delle corse finali di 1.21.1-fabric (`bracci.png`, `mancino.png`): nudo l'anello è intero, con i pezzi ne resta un tratto dal lato della barra, a destra e a sinistra.

**Voce 9.** Riletto il passo 24, com'è adesso: il bersaglio è a 5,37 dagli occhi. In creativa `SuitReach.blockRange(heavy, creative, vanilla)` lascia il numero del gioco, 5,0 su 1.20.1-fabric: che lì non si versi **viene dal codice, non da un client**. I test in mondo: `itemsWithTheirOwnRayReachAsFarAsTheAim` (secchio e barca), `brushReachesAsFarAsTheAim`; di ninfee e bottiglie nessuno, e la checklist dice perché valgono lo stesso (stesso aggancio). Un aggancio che non trova il suo punto ferma l'avvio: prova 05 del Task 14.

**Voce 10.** `guardando-dritto.png`: i piedi tagliati dal bordo; `guardando-20-in-giu.png`: intero, ed è la vista del passo 2. "Piedi compresi" non c'è più nelle tre checklist; in `README.md:11` lo toglie già l'altro ramo.

**Voce 11.** Il limite vuole un cartello dal quinto blocco in su o un menu dall'ottavo (`docs/compat.md` di `8848d4a`). Nelle tre checklist non c'è nessun cartello, e i soli menu sono la stazione e il banco da lavoro, posati a terra, e l'inventario. Nel minuto a mano libera del passo 24 si ha solo terra.

### Controlli

`giro1/controlli.txt`, su `334f7a1`, albero pulito:

```
$ python3 -I t13/unisci.py                    ok 54969 caratteri 255 righe   (e git status resta pulito)
$ python3 -I t13/controlla_checklist.py …     mancano solo i dodici scatti delle corse finali e i nomi nudi degli script
$ python3 -I t13/tabella_finale.py            uscita 0, 42 voci
$ git diff --check 54165cd HEAD               uscita 0
$ git diff --stat 54165cd HEAD -- README.md docs/compat.md tools src graphify-out docs/memoria     vuoto
$ diff della §13 fra 54165cd e HEAD           uscita 0
$ python3 -I tools/art/names.py <i quattro file>     uscita 0
OK sources | OK data | OK art | OK arm_measure | OK passi | OK measure_lib | OK suit_reference: 49 casi | OK names: 47 casi
```

**Unione di prova**, in un repository usa e getta, con `m4p3-corregge-resto` a `8848d4a`: nessun conflitto, e la tabella "Da ricontrollare" dà le stesse righe, tranne `tools/client/README.md:384` che diventa `:385`.

### Dove mi sono staccato dalla ripresa

- **"Dita" non c'è fra i segni dei jar nuovi**: le aveva già il segnaposto (`segnaposto.png`; i dodici cubi della mano in `heavy_placeholder.py` a `465d185`; "le mani con le dita" nella 4p-1). Restano pistoni e spallacci inclinati contro scatole lisce.
- **`check_art.sh` "da 62 a 80 secondi"** e non solo 80, e **"più di sessanta volte"** al posto di 63: vedi le voci 5 e 1.
- **Voci chiuse nella tabella**: "gli agganci della portata nei soli jar 1.20.1" (sono nelle sole configurazioni di 1.20.1, e lo vuole `check_jars.sh`), "il rosso della barca" (prova 09 del Task 14), "42 prove negative" e "un'unione sola" (confermata). Aggiunte, oltre alle tre chieste: i tempi di `m4p2` e `m4d` nel `README.md`, l'ora e mezza di §14.10, la barca sulle quattro varianti, `ARM_RECT`, l'anteprima, `braci`; e, in `docs/compat.md` e `tools/client/README.md`, le frasi che oggi dicono due varianti.

### Da sapere

- **Due frasi della §15 diventano vere con l'altro ramo**: la misura `braci` e la voce di `docs/compat.md` su cartelli e menu. Nell'unione di prova ci sono tutte e due.
- **Il passo 20 resta calcolato**: nessuno l'ha visto con due giocatori, e ora lo dice.
- **La §15 non parla della rilettura dei documenti**, che deve ancora venire: se trova qualcosa che conta, ci va una riga.
