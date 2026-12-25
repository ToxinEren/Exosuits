### Spec Compliance

- ❌ Issues found: un passo della checklist non si può seguire come è scritto (passo 20); la nota "il cloud non lo prova" manca nei passi 19 e 20; due righe mancano nella tabella "Da ricontrollare". Il resto di ciò che il brief chiede c'è: 21 passi, pacchetto, note in testa, README, `docs/arte`, `compat.md`, design con §15, e nel diff nessun file di `src/`, `tools/`, `graphify-out/`, `docs/memoria/`.
- ⚠️ Cannot verify from diff: da guardare dopo le corse finali e l'unione:
  - `docs/test-in-gioco/m4p3-screenshot/` non esiste ancora, e con lui i nomi citati ai passi 4, 7, 8 (tabella, riga 59);
  - il passo 24 di `m4p1` (portata di secchi e barche) è di un altro task;
  - la nota a `m4p1` sul passo 22 parla delle sole viste di fronte e di lato. Le altre tre (da dietro, di fronte, tre quarti: `m4p1-pesante-dentro-e-fuori.md:257,258,261`) hanno ora la telecamera a 6 e la grafica nuova: vanno confrontate con gli scatti rifatti;
  - l'anello arancione al posto della strisciolina grigia (nota a `m4p1`, punto 8) va confrontato con gli scatti del braccio rifatti.

### Strengths

- Pacchetto: `function/` e `functions/` identiche (`diff -r`); 20 posizioni per funzione (X -7,5..8,5 a passi di 4, Z 0,5..12,5; i pesanti a +1000); `return 1` in fondo; `pack_format` 15 con `supported_formats [15, 48]`. I log (`task-13-prove/venti-1.20.1-forge-2/`, `moto-1.21.1-neoforge/`) danno "returned 1" e "count: 20" per le due funzioni, e le scritte citate al passo 18 sono quelle del log, apici compresi.
- Scatti aperti (`task-13-prove/fogli/`: `venti-forge`, `r-14`, `r-12a`, `09-notte`, `04-07-08`): tornano con ciò che dicono i passi 4, 7, 8, 9, 12 (di fronte), 14 e 18. La cartella `corse/task13/` indicata nell'incarico è vuota: gli scatti stanno in `task-13-prove/` e `t13/viste/`.
- `exoframe debug place` usa la posizione del giocatore (`ExoframeCommand.java`, `place`: `player.position()`), quindi i `tp` dentro le funzioni valgono.
- I due fatti corretti dal coordinatore (occhi da terra; 57 contro 61) sono detti allo stesso modo in checklist, `docs/arte` e design.
- Note in testa: i passi citati esistono, nessuno è rinumerato. Lo scarto fra "testa, busto e braccia" e ciò che si vede accovacciati è stato corretto dagli scatti.
- Design: le frasi delle sei liste controllate a campione sul file di adesso sono corrette, oppure stanno fra le sezioni superate elencate a `:1024`. §15 ha fatti, scostamenti, voci chiuse e "per le parti dopo".
- `python3 -I tools/art/names.py docs/test-in-gioco`: nessuna riga sui file nuovi.

### Issues

#### Critical (Must Fix)

Nessuna.

#### Important (Should Fix)

1. `docs/test-in-gioco/m4p3-grafica-pesante.md:228`, passo 20, voce "La testa che esce dalla schiena": `/tp <secondo> 0.5 -60 26.5 0 -20` fa guardare il secondo giocatore **in su** (inclinazione negativa, punto F). Poi gli si mette il pesante, e gli occhi salgono a 4,455. La testa da vedere è dietro di te a circa 3-3,3 blocchi di altezza e 3,5 di distanza, cioè circa 20 gradi **sotto** l'orizzontale: a circa 40 gradi dal centro dello schermo. Con "Campo visivo: Normale" il mezzo campo verticale è 35: resta fuori dallo schermo [calcolo; la cella è a 3,1-3,3 in piedi, da `heavy_design`]. L'assistente guarderebbe il secondo schermo e scriverebbe che la testa non si vede. Rimedio: `... 0 20` (in giù), o dire al secondo giocatore di puntare il mirino sulla cella.

#### Minor (Nice to Have)

1. `m4p3-grafica-pesante.md:224-225`, passi 19 e 20: non dicono che il cloud non li ha provati; il brief lo vuole scritto nel passo ("un secondo giocatore ... lo dice il passo"). Oggi sta solo in "Il cloud non prova". Il rapporto dice il contrario per il passo 19 ("e il passo lo dice"), e nel testo del passo non c'è. Per il 20 conta: le attese sono calcolate.
2. Tabella "Da ricontrollare" incompleta:
   - design del pesante `:1186`: "il pesante ha 0 pixel sbagliati su 20 458, e il telaio di oggi ... 0 su 12 762 sulle quattro varianti". "Sulle quattro varianti" dipende dalle corse finali, e la riga non c'è (la tabella ha solo la gemella della checklist, `:55`, e non il 20 458);
   - design `:1150` (§14.13): "0 pixel da dietro e `50x47+455+306` di fronte; ... 288 e `42x70+459+261` ... 0 e `65x80+448+274`", gli stessi numeri di `:1190`, che è in tabella.
3. `m4p3-grafica-pesante.md:90`, "Le risposte del gioco in chat": "`/exoframe debug place …` lascia lo stesso telaio" dopo "tutti con la cella carica". `place bare` e `place heavy bare` non mettono la cella (`ExoframeCommand.place`: `insertCell` solo con `scrap`), e `m4p1` lo dice. Nessun passo nuovo ne dipende. Basta "(quello senza pezzi è anche senza cella)".
4. `README.md:43`: "circa nove minuti" per `m4p1_shots.sh`, ma il valore misurato è 498 s, 8 minuti e 18. È già in tabella: con i tempi finali va arrotondato su quelli.

### Assessment

**Task quality:** Needs fixes

**Reasoning:** documenti, pacchetto e design sono accurati e, dove li ho confrontati con scatti, log e codice, tornano. Va corretto il comando del passo 20, che porta a un esito falso; il resto è rifinitura, che può entrare con i numeri finali.
