### Finding Verdicts

- **La correzione della Decisione 15 non ha una prova permanente (nessun controllo sulle istanze sincronizzabili)** — ADDRESSED. `HeavyFrameGameTests.java`, `reachModifiersFollowTheBuild`: prima dei passi del pesante il telaio di oggi viene messo (`debug wear scrap` + `SuitTick.tick`) e tolto (`debug wear off`), con `assertNoForgeReachInstances` dopo ciascuno dei due passi. Il metodo nuovo, attivo solo con loader `forge` e versione `1.20`, legge `player.getAttributes().getSyncableAttributes()` e fallisce se compare `forge:block_reach` o `forge:entity_reach`. Scostamento dal rimedio: il controllo sta prima dei passi del pesante e non dopo, perche' dopo un pesante le due istanze restano nella mappa (senza modificatori) e il controllo fallirebbe anche con la correzione. La scelta e' motivata ed e' corretta. Il conto dei test e' invariato (nessun test nuovo). La prova puo' fallire: il rapporto mostra la mutazione (`setBonus` con `getAttribute` incondizionato) che fa uscire `run_gametests.sh 1.20.1-forge` con 1 e il messaggio "today's frame created reach attribute instances: [... forge:block_reach ... forge:entity_reach]"; il file e' stato poi ripristinato a HEAD. Il rapporto indica anche i comandi eseguiti sul codice di `cdf0615`: build `1.20.1-forge` con 480 JUnit, `check_sources`, 296 test in mondo sulle quattro varianti.

### New Breakage in the Fix Diff

None. Letto il diff: `attributeId` compila sulle due versioni (il `Holder<?>` copre 1.21.1, il cast a `Attribute` con il registro copre 1.20.1); `getSyncableAttributes()` esiste sul `AttributeMap` di entrambe; i tick passano da `t0` a `t0 + 3` senza collisioni; la pulizia resta nel `finally` con `cleanUp(player)`. Nota minore, non bloccante: su 1.21.1 il controllo e' disattivato per costruzione (`forgeReachAttributes` falso), come previsto dal rimedio.

### Out-of-Scope Observations

None.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
