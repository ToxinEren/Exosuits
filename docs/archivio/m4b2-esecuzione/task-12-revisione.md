# Revisione del Task 12 e ultima lettura dei documenti della 4b-2

Letto il clone `lettura-documenti` a `822649f` (tre commit sopra `9ac0b2c`). Sola lettura: nessuna build, nessun client, nessun server. `C` = `docs/test-in-gioco/m4b-riparare-verniciare.md`.

## 1. Richiesta

**Rispettata.** C'è la checklist con i passi 1-52 (1-25 con il loro numero), il rimando `m4b1-riparare.md`, le note di RP§5.3 (`m4a`, `m4p2`, `m4p3`, `m4d`, `m4c`, `m3b` con la domanda 11 chiusa), la nota in testa sui due clic e sul server lontano (`C`, inizio), il di più dei passi 45, 48 e 51, le voci di RP§6 (`README.md`, `docs/compat.md` con i limiti, `docs/arte/README.md` con "Le sedici tinte", `tools/art/README.md`, i riporti nei due design). Il passo 46 segue RP§5.2 (punto B e `prova-4b-prima`). Nulla di troppo. Di capito male o mancante restano solo i due rilievi minori qui sotto.

## 2. Rilievi

1. **minore** — `README.md:43`. Scritto, per `m4b_shots.sh`: "ventidue controlli sugli scatti e su quel file, **da quattro a cinque minuti**". Vero: con lo script finale le corse misurate durano 200 s (1.20.1-forge) e 201 s (1.21.1-neoforge) (`finali/diario.txt`), e 212 e 237 s nelle prove anticipate su Fabric (`progress.md:111`): da 3 minuti e 20 a 4. Prima di `822649f` la riga diceva "da tre a quattro minuti". Chi lancia la sequenza si aspetta un tempo più lungo del vero. Correzione: "da tre a quattro minuti".

2. **minore** — `tools/client/README.md:181` e `:212`. `:181` dice che i riferimenti di `m4a-screenshot/` sono "rifatti nella parte 4b-1, con la riga della riparazione sotto la barra della durata, design M4 §19.1, punto 7", e che `risposta` e `risposta-lucchetto` sono "fra i riferimenti della parte 4b-1". `:212` elenca come riferimenti "della checklist della parte 4b-1" solo `rotto`, `riparato`, `tutto`, `kit-telaio`, `tuta-kit`, `risposta`, `risposta-lucchetto`. Vero: `modelli/scatti-riferimento.sh` rifà con la 4b-2 i cinque di `m4a-screenshot/` e le due risposte, e aggiunge `tinta-prova`, `dipinto`, `preset-salvato`, `dipinto-nel-mondo`; la checklist è quella della 4b intera (`C`, "Gli scatti di riferimento"). Chi mantiene le sequenze non sa che quei quattro sono riferimenti da rifare. Correzione (da mettere insieme al commit degli scatti):
   - `:181`: "rifatti nella parte 4b-2, con la tavolozza, le righe dei preset e la riga dei costi, design M4 §21.9"; e "fra i riferimenti della parte 4b";
   - `:212`: "Gli scatti `rotto`, `riparato`, `tutto`, `kit-telaio`, `tuta-kit`, `tinta-prova`, `dipinto`, `preset-salvato` e `dipinto-nel-mondo` di `1.20.1-forge` e `1.21.1-neoforge`, più `risposta` e `risposta-lucchetto` di `m4a_shots.sh`, sono i riferimenti della checklist della parte 4b, in `docs/test-in-gioco/m4b-screenshot/`".

Nessun rilievo critico o importante.

## 3. Tabella dello stato, passi 26-52

| Passo | Colori del telaio | Tinte | Preset | Modo | Config e schermata |
|---|---|---|---|---|---|
| 26 | - | - | - | gioco chiuso | file 4b-1 con `reachBlocks` 4.0 |
| 27 | - | - | - | creativa, `prova-4b` | file 4p-3, poi predefinito |
| 28 | telaio di oggi nuovo, livello | 0 | vuoti | sopravvivenza | chiusa |
| 29 | invariati | 0 | vuoti | sopravvivenza | solo suoni |
| 30 | invariati | 0 | vuoti | creativa | nessuna vernice |
| 31 | invariati | 1 rossa, 1 blu, 1 gialla | vuoti | sopravvivenza | aperta, elmo |
| 32 | elmo primario rosso | 1 blu, 1 gialla | vuoti | sopravvivenza | aperta |
| 33 | invariati | 2 rosse in più, restano 2 | vuoti | sopravvivenza | aperta |
| 34 | elmo al livello | 2 rosse | vuoti | sopravvivenza | aperta |
| 35 | sei primari lime | 6 lime (1+1+4), spese | vuoti | sopravvivenza | - |
| 36 | invariati | 5 blu | vuoti | sopravvivenza | - |
| 37 | secondario blu su elmo, torso, braccia | 1 blu | vuoti | sopravvivenza | - |
| 38 | primari bianchi | 6 bianche, restano | vuoti | creativa | - |
| 39 | elmo e torso verdi | 2 verdi, spese | vuoti | sopravvivenza | aperta |
| 40 | invariati | 0 | vuoti | sopravvivenza | elmo tolto e rimesso |
| 41 | verde elmo e torso, bianco braccia e gambe, secondari blu | 0 | vuoti | sopravvivenza | telaio di nuovo sulla stazione |
| 42 | pesante lime e blu, sei pezzi | 0 | vuoti | sopravvivenza | - |
| 43 | telaio di oggi lime e blu (gambe senza blu) | 10, spese | 1 = pesante; 2 = come 1 senza elmo; 3 vuoto | sopravvivenza | chiusa |
| 44 | telaio nuovo, non dipinto | 6 lime, 3 blu | 2 = 3A6EA5/D9D9D9; 3 = quattro colori e lime | creativa (alla fine) | chiusa |
| 45 | lime e blu | (creativa) | invariati | creativa | resta dopo il riavvio |
| 46 | mondo `prova-4b-prima`, poi ritorno | - | là vuoti | - | facoltativo |
| 47 | primario rosso, secondario blu | - | i tuoi invariati | creativa | telaio bloccato |
| 48 | invariati | 6 verdi, restano | invariati | sopravvivenza | chiusa con la finestra |
| 49 | viola | 0 | invariati | sopravvivenza | 0 e 2; 65; 0.5 (restano i predefiniti) |
| 50 | viola | 0 | invariati | sopravvivenza | predefiniti; scale e lingua rimesse |
| 51 | - | - | blu/rosso, poi vuoti | creativa | predefiniti |
| 52 | - | - | - | gioco chiuso | file rimessi |

Ogni passo trova lo stato che presume. I conti delle tinte tornano.

## 4. Seguito fino in fondo e giusto

- 26-27: un file senza le due chiavi non dà righe e non viene riscritto (`configfile/ConfigFile.java:66-95`); il `-replace` di `C:274` trova il testo nei due file di `tools/server/`.
- 28-40: conti delle tinte, ordine del pagamento, creativa, testi contro `en_us.json` e `client/StationPaintRules.java`.
- 41-42: il blu su spallacci, fascia sul ventre, ginocchia, stinchi e piedi del pesante corrisponde allo scatto `task-10-prove/scatti/occhiata-pesante/nel-mondo-davanti.png`.
- 44: sei righe nell'ordine della tavolozza (`StationPaintRules.java:277`), "Dyes: 10, you lack 10" e "you lack 1" giusti; nei quattro casi la riga dei costi è quella scritta (`:268`, `:358`).
- 49: righe del log e valori dopo ognuno dei tre avvii (`core/config/ConfigValidation.java:219-222`, `ConfigFile.java:91`).
- 51: i quattro passaggi trovano su disco ciò che il passo dice (`compat/impl/PresetSavedData.java:163-183`, `RegistryFile.java:188-219`); a rischio solo i preset del mondo di prova.
- Sezione 13: le righe attese sono quelle e sono complete (`C:449`).
- Conti del cloud: 589 JUnit (i 73 per classe tornano), 353 test in mondo (20, 15, 14, 10), ventidue controlli con i loro nomi (`tools/client/m4b_shots.sh`).
- Posto di ogni tinta nella tavolozza: giusto rispetto a `core/station/DyePalette.java`.
- Checklist vecchie, passi che aprono la stazione: coperti dalle note; nessuna nota trovata sbagliata (`risposta` di `m4a` mostra davvero tre righe "empty").
- Design §21 e §22 contro codice e strumenti: nessuna frase trovata resa falsa; `docs/compat.md` dice tutti i limiti di §21.10.

## 5. Non verificato

- I dodici scatti di riferimento **già esistenti** a `822649f` sono ancora quelli vecchi (per esempio `m4b-screenshot/1.21.1-neoforge-risposta.png` mostra "All: 0" e nessuna tavolozza). Le note di `m4a` e `m4p2`, i passi "come in ..." e `C` ("Gli scatti di riferimento") diventano veri solo con il commit degli scatti. `modelli/scatti-riferimento.sh` li comprende tutti (32 file): basta controllare, prima di `main`, che `git log` mostri cambiati anche i 24 vecchi e non solo gli 8 nuovi.
- Che al passo 49 il messaggio di Gson per `0.5` stia su una riga, con "using the defaults" in fondo: visto nel codice, non in un avvio. Lo dice la ricerca del passo stesso.
- Jar di produzione, suoni, gioco in italiano, scale 3 e 4, secondo giocatore, Alt+F4 del passo 48: solo sul PC.

## 6. Verdetto

**Da correggere**: due righe minori (rilievi 1 e 2). Nessuna rilettura necessaria.
