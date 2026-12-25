export const meta = {
  name: 'verifica-progetto-4e',
  description: 'Tre verificatori in sola lettura provano a smentire il progetto della 4e contro codice, jar e documenti',
  phases: [{ title: 'Verifica', detail: 'server e pacchetti; client, mani e prove; coerenza dei documenti' }],
}

const COMUNE = [
  "Sei un verificatore in sola lettura. Repo: /home/user/exosuits (ramo m4b2-verniciare, commit 1a04e45). Il progetto da smentire e' la sezione 23 di docs/superpowers/specs/2026-11-19-m4-stazione-design.md (la trovi con: grep -n '^## 23' sul file, poi leggi da li' alla fine, circa 200 righe). Leggila per intero prima di tutto.",
  "Le sigle fra parentesi (G7, T17, A29, L15, D45...) sono fatti numerati degli studi in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ (gioco.md, prove.md, disegno.md, libreria.md, pilota.md; verifica-disegno.md e verifica-gioco.md li correggono; proposta.md e' la proposta). Aprine solo le righe che ti servono.",
  "REGOLE. Non scrivere, non committare e non cambiare niente nel repo. Niente Gradle, niente client, niente server del gioco. Se ti serve un file di appoggio, sotto @BLOCCO@/m4e/verifica/. Sempre 'cd /home/user/exosuits &&' davanti ai comandi.",
  "GRAFO PRIMA DI GREP. Per ogni domanda sul codice usa prima, da /home/user/exosuits: graphify def NOME, graphify callers NOME, graphify callees NOME, graphify outline FILE, graphify tests NOME. Leggi i sorgenti solo nelle righe che ti indicano. grep resta per testi, numeri, script e nomi ambigui.",
  "I jar del gioco con i nomi leggibili, per javap: @BLOCCO@/m4p2/onda/jar/{1.20.1-forge,1.20.1-fabric,1.21.1-fabric,1.21.1-neoforge}.jar. Prima: unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS. Poi: javap -c -p -cp JAR nome.della.Classe. Basta guardare una variante per versione (1.20.1-forge e 1.21.1-neoforge), salvo che sospetti una differenza fra loader.",
  "Il codice sta in src/main/java/com/toxineren/exoframes/ (comune) e in versions/ per cio' che cambia fra varianti.",
  "Sii economico: al piu' una quarantina di comandi, raggruppati; niente letture di file interi se bastano dieci righe. Non riscrivere cio' che e' gia' giusto.",
  "Che cosa voglio: per ogni affermazione che ti assegno, vero, falso o dubbio, con la prova (file:riga, o classe e metodo nel bytecode). Poi i difetti del PROGETTO, cioe' cio' che seguendolo alla lettera porterebbe a un errore, a un comportamento sbagliato per chi gioca, a un test impossibile o che non prova niente. Prova davvero a smentire: un difetto vero vale piu' di dieci conferme. Non segnalare lo stile, ne' cose che il progetto dichiara gia' come rischio o come fuori parte. Se non sei sicuro scrivi dubbio e di' che cosa servirebbe per saperlo.",
  "Scrivi in italiano semplice. Non nominare modelli o fornitori di IA. Il tuo risultato e' solo la struttura richiesta.",
].join("\n\n")

const SCHEMA = {
  type: 'object',
  properties: {
    affermazioni: {
      type: 'array',
      items: {
        type: 'object',
        properties: {
          numero: { type: 'string' },
          verdetto: { type: 'string', enum: ['vero', 'falso', 'dubbio'] },
          prova: { type: 'string' },
        },
        required: ['numero', 'verdetto', 'prova'],
      },
    },
    difetti: {
      type: 'array',
      items: {
        type: 'object',
        properties: {
          titolo: { type: 'string' },
          dove: { type: 'string', description: 'paragrafo della sezione 23 e file:riga del codice o del documento' },
          problema: { type: 'string', description: 'situazione concreta e che cosa andrebbe storto' },
          prova: { type: 'string' },
          correzione: { type: 'string', description: 'la frase o la scelta da cambiare nel progetto' },
          peso: { type: 'string', enum: ['blocca', 'corregge', 'minore'] },
        },
        required: ['titolo', 'dove', 'problema', 'prova', 'correzione', 'peso'],
      },
    },
    manca: { type: 'array', items: { type: 'string' }, description: 'casi che la sezione non tratta e che chi costruisce incontrera' },
  },
  required: ['affermazioni', 'difetti', 'manca'],
}

const SERVER = [
  COMUNE,
  "IL TUO PEZZO: il server, i pacchetti e il gestore sul client della 4e-1 (§23.3), piu' il punto 5 del §23.2.",
  "Affermazioni da provare o smentire:",
  "S1. ServerChunkCache.broadcastAndSend(giocatore, pacchetto) manda subito, nello stesso tick, a chi segue quell'entita' e al giocatore stesso; e frame.discard() manda la rimozione del telaio nello stesso tick. Quindi l'ordine annuncio, slot, rimozione e' quello con cui i pacchetti arrivano sul client.",
  "S2. In FrameEntry.exit e onDeath, mandare i quattro slot prima di leaveFrame fa arrivare gli slot prima della comparsa del telaio. Guarda anche che cosa contengono gli slot in quel punto (dopo removeAll e returnStowed all'uscita, dopo removeAll alla morte) e se alla morte ha senso mandarli (il giocatore morto e' ancora seguito dagli altri client?).",
  "S3. Al tick dopo il gioco rimanda gli slot da se' e non succede nulla (nessun suono, nessun evento, nessun lampo), sul client di chi entra e su quello degli altri, nelle due versioni.",
  "S4. Il gestore: stopRiding, setYBodyRot, yBodyRotO, setYHeadRot, yHeadRotO; per chi non e' il giocatore locale anche moveTo e lerpTo in un passo solo. Porta davvero l'altro giocatore al posto, dritto e fermo, senza scivolare e senza gambe che corrono? Che cosa fanno dopo il pacchetto di posizione del gioco (relativo o assoluto) e quello della testa, che arrivano nei tick seguenti? Guarda LivingEntity.lerpTo, lerpHeadTo, aiStep, tickHeadTurn, RemotePlayer, l'animazione della camminata (WalkAnimationState, calculateEntityAnimation) e la base delle posizioni (VecDeltaCodec) nelle due versioni.",
  "S5. Chi entra mentre cavalca (barca, cavallo, carrello, un altro giocatore): il server lo fa scendere con player.stopRiding e poi teleportTo; che cosa vede il suo client e quello degli altri se il gestore chiama stopRiding sul client; il pacchetto dei passeggeri del tick dopo rovina qualcosa? Le altre persone sulla stessa barca? E il caso contrario: un'entita' che cavalca il giocatore (pappagallo no, ma un passeggero si').",
  "S6. L'ordine dei pacchetti: il pacchetto della mod (vedi compat/impl/NetImpl.java, Net.registerS2C e il modello frame/ClientRules.java) e quelli del gioco vengono trattati sul client nello stesso ordine in cui partono, sulle quattro varianti? Cerca un caso in cui il gestore della mod gira prima o dopo dei pacchetti vicini.",
  "S7. annuncio a tutti i giocatori del mondo entro 160 blocchi: c'e' in Net, o nel codice, un modo gia' pronto per mandare a chi sta vicino? Il giocatore che entra puo' non essere ancora conosciuto da un client entro 160 blocchi (raggio di tracciamento dei giocatori, vista ridotta del server)? Che cosa succede allora?",
  "S8. PortalArrival con CollisionGetter.findFreePosition e Handouts da dentro il riquadro, come scritti nel design exoframe pesante (docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, righe 996 e 998): i chiamanti di Handouts.give che agiscono da dentro il riquadro sono solo FrameFitting.unmountPiece e removeCell, o anche altri (armatura stivata, telaio raccolto, stazione, scambio di cella)? La regola 'solo da dentro' si puo' scrivere senza cambiare gli altri chiamanti?",
].join("\n\n")

const CLIENT = [
  COMUNE,
  "IL TUO PEZZO: il clic, le mani, le prove e gli strumenti della 4e-1 (§23.3, §23.7), e i conti del §23.4 che toccano il codice del disegno.",
  "Affermazioni da provare o smentire:",
  "C1. Con CONSUME invece di SUCCESS sul client (FrameInteractions.clientResult) e sul server (FrameInteractions.enter), nessun braccio si muove, per chi entra e per chi guarda, nelle due versioni; il client non prova la mano secondaria; nessun evento dei loader cambia comportamento. Guarda Minecraft.startUseItem, MultiPlayerGameMode.interactAt e interact, ServerGamePacketListenerImpl (handleInteract), e i punti della mod che chiamano clientResult ed enter. Il client sa quale azione e' ENTER? Se un clic d'ingresso porta in mano qualcosa, che cosa succede?",
  "C2. Quali test in mondo di oggi chiedono SUCCESS o shouldSwing all'ingresso e quindi cambiano? Elencali con file:riga. Quali sequenze in tools/client/*.sh fanno un clic d'ingresso o usano R?",
  "C3. Le mani: ItemInHandRenderer.itemUsed chiamato a fine tick, ogni tick, tiene giu' le due mani; quando si smette risalgono in tre tick. Vale per l'oggetto in mano e per il braccio della tuta in prima persona (client/FirstPersonArm.java, mixin/client/ItemInHandRendererMixin o simile)? Il braccio della tuta segue davvero l'altezza della mano (equip progress), quindi scende e sale? E con un oggetto in mano, con la mappa, con la mano secondaria vuota (che di solito non si disegna)?",
  "C4. CellSwapKey: il punto in cui R conta sul client, la fine del conto, il rilascio prima della fine, la cella che non c'e'. 'A ogni tick in cui R conta le mani stanno giu'' si puo' scrivere li' senza stati nuovi? Che cosa succede in pausa e con una schermata aperta?",
  "C5. Le prove: @filma con ffmpeg x11grab sullo schermo virtuale di tools/client/client_shot.sh (guarda come nasce lo schermo, che numero ha, come si catturano gli scatti, dove si convalidano i passi e il loro --selftest); misurare fotogramma per fotogramma 'la finestra della cella al centro' e 'nessun fotogramma senza telaio ne' tuta' e' fattibile con le viste di oggi (terza persona da davanti: F5 due volte) e con chi entra che si teletrasporta e gira? Che cosa si vede quando la telecamera si gira insieme al giocatore? La finestra della cella si vede da davanti o solo da dietro?",
  "C6. In mondo: i test elencati nel §23.7 si possono scrivere con gli strumenti che ci sono (compat/GameTests.java, i giocatori finti, messagesTo, syncCount)? In particolare vedere l'ORDINE fra il pacchetto della mod, quello dell'equipaggiamento e la rimozione del telaio, sulle quattro varianti, e il gestore del client chiamato su un giocatore finto del server.",
  "C7. Nel §23.4: SuitDraw.draw ha tre chiamanti (SuitLayer, ExoframeEntityRenderer, SuitPreview) e SuitRenderer.render uno; le ossa da muovere sono 39 nei due file geo contando pieceHelmet_*, pieceRightArm_*, pieceLeftArm_* e, nel pesante, frameRightArm e frameLeftArm (conta le ossa nei file geo, corporatura per corporatura); PilotPose.hiddenParts e SuitSize.cullingBox sono i punti giusti.",
].join("\n\n")

const CARTE = [
  COMUNE,
  "IL TUO PEZZO: la coerenza della sezione 23 con se stessa e con gli altri documenti, e la sua completezza per chi deve scriverne il piano. Qui il codice conta poco: leggi carte.",
  "Da provare o smentire:",
  "D1. I numeri e le citazioni della sezione 23 sono quelli delle fonti: ogni sigla (G6, G7, G8, G9, G13, G14, G18, G21, D45, L15, L21, A7, A8, A10, A12, A31, T2, T13, T16, T17, T24, N3, N14, N15) dice nella fonte quello che la sezione le fa dire, tenendo conto delle correzioni in verifica-disegno.md e verifica-gioco.md. Controlla anche i numeri: 3 425-6 487 su 53 357; 0,51-1,01 e 0,69-1,35; 23 pixel; 84 gradi; 50 gradi; 210-320, 203 e 168 pixel; 0,60 e 0,40, 0,95 e 0,50 blocchi; 2 e 2,25 pixel; 914 pixel; 4,4 pixel; 39 ossa; 18 tick; 0,60 e 0,90 secondi; le ore delle anteprime.",
  "D2. Le contraddizioni interne: fra §23.1, §23.3, §23.4, §23.5, §23.7 e §23.9. Per esempio che cosa aspetta il si' del proprietario e che cosa no; che cosa si rifa' con quale pezzo; che cosa e' di 4e-1 e che cosa di 4e-2.",
  "D3. Le contraddizioni con le scelte del proprietario in docs/memoria/regole.md e docs/memoria/mappa.md, con il design M3 (docs/superpowers/specs/2026-11-13-m3-telaio-design.md), con il design del pesante (docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md) e con il resto del design M4 (§6 riga 4e, §9, §10, §11, §18, §22): righe di questi documenti che dopo la sezione 23 dicono il falso e che ne' la sezione ne' la proposta §9 elencano. Cita file:riga.",
  "D4. Il riassunto della proposta: la sezione 23 lascia fuori qualcosa della proposta (docs/superpowers/specs/ricognizioni/2026-12-25-m4e/proposta.md, §3-§8 e §9) che chi scrive il piano della 4e-1 deve sapere e che non trovera'?",
  "D5. Il piano: per ciascuno dei sei task della 4e-1 elencati nel §23.1, il progetto dice abbastanza da scrivere test, file e valori senza dover decidere altro? Elenca le decisioni che mancano, una per riga, in 'manca'.",
].join("\n\n")

phase('Verifica')
const esiti = await parallel([
  () => agent(SERVER, { label: 'verifica:server e pacchetti', phase: 'Verifica', schema: SCHEMA, effort: 'high' }),
  () => agent(CLIENT, { label: 'verifica:client, mani e prove', phase: 'Verifica', schema: SCHEMA, effort: 'high' }),
  () => agent(CARTE, { label: 'verifica:coerenza delle carte', phase: 'Verifica', schema: SCHEMA, effort: 'medium' }),
])
return { server: esiti[0], client: esiti[1], carte: esiti[2] }
