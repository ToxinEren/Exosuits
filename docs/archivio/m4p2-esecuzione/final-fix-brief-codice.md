# 4p-2, ondata di correzioni dell'area del codice: l'elenco

Viene dalla revisione finale dell'area del codice (`final-review-codice.md`, nella stessa cartella: un solo Minor, che chiude anche i rimandati 5 e 6). Un punto solo: nient'altro cambia in `src/`, e nessun jar cambia.

## A1. Il mondo dei test di Forge 1.20.1 non deve far nascere creature

Dal rapporto, "Issues → Minor → 1" (le righe con le prove).

**Che cosa non va.** `build.gradle.kts:134`: il task `cleanGameTestWorld` scrive tre chiavi in `run-gametest/server.properties`. Il mondo e' piatto, ma ha il bioma della pianura e la nascita delle creature accesa; sulle altre tre varianti e' spenta. Un animale o uno slime vicino a un test con un giocatore finto lo puo' far diventare rosso a caso solo su quella variante. Nel log c'e' anche una riga ERROR del gioco, `No key layers in MapLike[{}]`.

**Che cosa si vuole.** Una quarta chiave, `generator-settings`, con gli stessi strati di oggi (bedrock 1, dirt 2, grass_block 1) e il bioma `minecraft:the_void`. La proposta del revisore, **ricavata dal codice del gioco e mai provata**:

```kotlin
val flat = """{"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},""" +
        """{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:the_void"}"""
serverProperties.writeText("level-type=minecraft\\:flat\nlevel-seed=0\ngenerate-structures=false\n" +
        "generator-settings=$flat\n")
```

Se nella prova non regge, trova tu la forma che regge e scrivi nel rapporto perche'. `spawn-monsters=false` non e' un'alternativa: il server dei test non legge quella chiave.

**I testi.** Nel commento sopra il task (righe 118-126 della testa) "dalle tre che servono" non e' piu' vero: di' quali chiavi ci sono e perche' il bioma del vuoto (non fa nascere nulla e non ha pioggia; la sua piattaforma non compare perche' `features` manca). Cerca gli altri posti che descrivono quel mondo (`docs/compat.md`, la voce di `mockServerPlayer` e di `register`, riga 86 e seguenti; `tools/run_gametests.sh`; la `description` del task) e correggi solo le frasi che questa modifica rende false. `docs/memoria/` non si tocca: la aggiorna chi coordina.

**Le prove, tutte su 1.20.1-forge:**

1. prima della modifica, una corsa (o il log dell'ultima, se e' della testa di partenza): la riga `No key layers` c'e';
2. con la modifica, `bash tools/run_gametests.sh 1.20.1-forge` due volte: 312 test passati ogni volta, nessuna riga `No key layers` ne' `Unknown biome` nel log;
3. `level.dat` dopo ogni corsa, letto con uno script tuo fuori dal repository (`python3 -I`): seme 0, strutture 0, overworld `minecraft:flat`, gli stessi strati, bioma `minecraft:the_void`. Come l'ha letto chi ha fatto il Task 6b: `task-6b-prove/mondo-forge120.txt`;
4. la prova che le creature non nascono: una corsa sola non la da' (i test durano poco). Basta il bioma in `level.dat`, piu' il file del gioco che dice che cosa nasce in quel bioma (`data/minecraft/worldgen/biome/the_void.json` nel jar del gioco: gli elenchi degli `spawners` vuoti). Citalo nel rapporto con il percorso;
5. `./gradlew --console=plain :1.20.1-fabric:cleanGameTestWorld :1.21.1-neoforge:cleanGameTestWorld` non scrive `server.properties` nelle altre varianti.

Nessun test nuovo: e' la configurazione della prova, e la guardia sono le corse.

**Il commit.** Uno, con il messaggio in italiano, che dica che cosa cambia e perche'.
