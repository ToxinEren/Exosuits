plugins {
    id("dev.architectury.loom")
}

val mc: String = stonecutter.current.version            // es. "1.20.1"
val variant: String = stonecutter.current.project       // es. "1.20.1-forge"
val loader: String = variant.substringAfterLast('-')    // fabric | forge | neoforge

fun dep(name: String): String = property("deps.$name").toString()

group = property("mod.group").toString()
version = "${property("mod.version")}+mc$mc"
base.archivesName = "redstone-exoframes-$loader"

// Loom registra un repository esclusivo "MavenCentralLWJGL" che obbliga tutto org.lwjgl a venire da
// Maven Central; dal proxy della sessione cloud Central risponde 429 a intermittenza. Lo ripuntiamo al
// Maven di Mojang, che pubblica gli stessi artefatti LWJGL. Non aggiungere un altro exclusiveContent per
// org.lwjgl o com.mojang: due esclusivi sullo stesso gruppo rendono LWJGL irrisolvibile.
repositories.configureEach {
    if (name == "MavenCentralLWJGL" && this is MavenArtifactRepository) {
        setUrl("https://libraries.minecraft.net/")
    }
    // Loom registra anche mavenCentral() ("MavenRepo") prima dei nostri repository: il Maven di NeoForged
    // e' un proxy completo di Maven Central e lo usiamo al suo posto (Central vero resta in coda).
    if (name == "MavenRepo" && this is MavenArtifactRepository) {
        setUrl("https://maven.neoforged.net/releases/")
    }
}

repositories {
    exclusiveContent {
        forRepository { maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") { name = "GeckoLib" } }
        filter {
            includeGroupAndSubgroups("software.bernie")
            includeGroup("com.eliotlash.mclib") // dipendenza di GeckoLib, pubblicata sullo stesso Maven
        }
    }
    exclusiveContent {
        forRepository { maven("https://maven.architectury.dev/") { name = "Architectury" } }
        filter {
            includeGroupAndSubgroups("dev.architectury")
            includeGroupAndSubgroups("me.shedaniel")
        }
    }
    // NON esclusivi: Loom pubblica le dipendenze trasformate di Forge/NeoForge in repository locali con
    // gruppi sintetici (es. net.neoforged.fancymodloader.<sha256>); un exclusiveContent li renderebbe
    // irrisolvibili.
    maven("https://maven.neoforged.net/releases/") {
        name = "NeoForged"
        content {
            includeGroupAndSubgroups("net.neoforged")
            includeGroupAndSubgroups("cpw.mods") // modlauncher 11.x di NeoForge sta qui, non sul Maven di Forge
        }
    }
    maven("https://maven.minecraftforge.net/") {
        name = "MinecraftForge"
        content {
            includeGroupAndSubgroups("net.minecraftforge")
            includeGroupAndSubgroups("de.oceanlabs")
            includeGroupAndSubgroups("cpw.mods")
        }
    }
    maven("https://maven.fabricmc.net/") {
        name = "FabricMC"
        content { includeGroupAndSubgroups("net.fabricmc") }
    }
    // In coda: un altro proxy completo di Central e infine Maven Central vero.
    maven("https://maven.minecraftforge.net/") { name = "ForgeCentralMirror" }
    maven("https://repo.maven.apache.org/maven2/") { name = "MavenCentralFallback" }
}

// Test in gioco senza client: :<variante>:runGameTestServer avvia il server GameTest vanilla nella cartella
// versions/<variante>/run-gametest (separata da run/, il mondo di runServer). Il server esce con il numero di test
// obbligatori falliti, quindi un test fallito fa fallire il task. Un'uscita 0 da sola non prova che i test siano
// girati (Forge e NeoForge escono con 0 anche senza test): tools/run_gametests.sh controlla la riga
// "All N required tests passed" con N > 0.
val gameTestRunDir = "run-gametest"
loom {
    runs {
        create("gameTestServer") {
            server()
            name("GameTest Server")
            runDir(gameTestRunDir)
            ideConfigGenerated(false)
            val modId = project.property("mod.id").toString()
            when (loader) {
                "fabric" -> {
                    // Basta la presenza della proprieta': il modulo fabric-gametest sostituisce il server dedicato.
                    property("fabric-api.gametest")
                    property("fabric-api.gametest.report-file", project.layout.buildDirectory.file("gametest/report.xml").get().asFile.absolutePath)
                }
                "forge", "neoforge" -> {
                    // server() impone il launch target del server normale e il template non porta le sue proprieta':
                    // senza gameTestServer=true parte un server dedicato qualunque (Forge senza eula esce con 0 e zero
                    // test, NeoForge resta acceso).
                    forgeTemplate("gameTestServer")
                    property("$loader.enabledGameTestNamespaces", modId)
                    property("$loader.enableGameTest", "true")
                    property("$loader.gameTestServer", "true")
                }
            }
        }
    }
}

// Mixin (la grandezza reale, l'usura e l'acqua su tutti e due i lati, il disegno e lo scatto solo sul client: vedi
// docs/compat.md, "Mixin (mixin/ e mixin/client/)"). Fabric e NeoForge leggono la configurazione dai metadati
// (fabric.mod.json, neoforge.mods.toml); Forge 1.20.1 dall'attributo MixinConfigs del manifest, che Loom scrive nel
// jar da forge.mixinConfigs e passa anche alle esecuzioni di sviluppo. La seconda configurazione, solo di Fabric
// (redstone_exoframes.fabric.mixins.json, la portata del pesante su Fabric 1.20.1: la mira sul client e, sui due lati,
// il raggio degli oggetti che ne rifanno uno loro, design exoframe pesante §3.4 e §14.15), la elenca solo
// fabric.mod.json. Nessun refmap: con questa Loom il processore di annotazioni dei mixin e' spento
// (useLegacyMixinAp = false), e remapJar riscrive direttamente i nomi nelle annotazioni dei mixin (estensione mixin di
// tiny-remapper) verso intermediary su Fabric e SRG su Forge.
if (loader == "forge") {
    loom.forge.mixinConfig("${project.property("mod.id")}.mixins.json")
}

// Mondo nuovo a ogni esecuzione, con lo stesso terreno sulle quattro varianti: piatto, seme 0, nessuna struttura. Il
// server GameTest del gioco se lo fa cosi' da se'. Su Forge 1.20.1 invece parte sul mondo normale della cartella, che
// altrimenti resta tra un'esecuzione e l'altra e che nasce da server.properties: con i predefiniti di quel file avrebbe
// un seme a caso, il terreno vero e le strutture, e i test, a y -60, starebbero nella roccia, dove una miniera
// abbandonata lascia cadere binari e torce fra i loro blocchi. Il gioco riscrive il file con tutte le sue chiavi a ogni
// avvio, quindi si riparte ogni volta dalle quattro che servono: il tipo piatto, il seme, niente strutture e, in
// generator-settings, gli strati delle altre varianti con il bioma del vuoto al posto della pianura. Nel vuoto non
// nasce nulla e non piove. Sulle altre tre varianti la nascita delle creature e' spenta; qui resta accesa
// (spawn-monsters il server dei test non lo legge), e nella pianura un animale o uno slime vicino a un giocatore finto
// puo' far fallire un test a caso. La piattaforma di pietra del vuoto non compare, perche' "features" manca e vale
// falso. Strati e bioma si scrivono insieme: se ne manca uno il gioco torna alla pianura, con una riga ERROR nel log.
// Via anche il file di config della mod, come fa tools/run_gametests.sh: i numeri attesi dei test sono quelli dei
// predefiniti, e la mod lo riscrive con i predefiniti all'avvio.
val cleanGameTestWorld = tasks.register<Delete>("cleanGameTestWorld") {
    description = "Cancella il mondo dei test e il file di config della mod; su Forge scrive server.properties."
    delete(layout.projectDirectory.dir("$gameTestRunDir/world"))
    delete(layout.projectDirectory.file("$gameTestRunDir/config/redstone_exoframes.json"))
    if (loader == "forge") {
        val serverProperties = layout.projectDirectory.file("$gameTestRunDir/server.properties").asFile
        val flat = """{"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},""" +
                """{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:the_void"}"""
        doLast {
            serverProperties.parentFile.mkdirs()
            serverProperties.writeText("level-type=minecraft\\:flat\nlevel-seed=0\ngenerate-structures=false\n" +
                    "generator-settings=$flat\n")
        }
    }
}
tasks.matching { it.name == "runGameTestServer" }.configureEach { dependsOn(cleanGameTestWorld) }

dependencies {
    minecraft("com.mojang:minecraft:$mc")
    mappings(loom.officialMojangMappings())

    when (loader) {
        "fabric" -> {
            modImplementation("net.fabricmc:fabric-loader:${dep("fabric_loader")}")
            modImplementation("net.fabricmc.fabric-api:fabric-api:${dep("fabric_api")}")
            modImplementation("dev.architectury:architectury-fabric:${dep("architectury")}")
        }
        "forge" -> {
            "forge"("net.minecraftforge:forge:$mc-${dep("forge")}")
            modImplementation("dev.architectury:architectury-forge:${dep("architectury")}")
            // Solo per le esecuzioni di sviluppo (runClient): GeckoLib 4.8.4 per Forge porta mclib dentro il proprio
            // jar e Loom non lo mette nel classpath di sviluppo, quindi il client crolla al caricamento delle risorse
            // (NoClassDefFoundError com/eliotlash/mclib/math/IValue). Non finisce nel jar della mod; in produzione
            // mclib arriva dal jar di GeckoLib, e il server di sviluppo non carica i modelli e non ne ha bisogno.
            "forgeRuntimeLibrary"("com.eliotlash.mclib:mclib:20")
        }
        "neoforge" -> {
            "neoForge"("net.neoforged:neoforge:${dep("neoforge")}")
            modImplementation("dev.architectury:architectury-neoforge:${dep("architectury")}")
        }
        else -> error("Loader sconosciuto nella variante $variant: $loader")
    }
    modImplementation("software.bernie.geckolib:geckolib-$loader-$mc:${dep("geckolib")}")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    // I file del repository, fuori da src, che le prove leggono risalendo dalla cartella di lavoro: SuitScaleTest i
    // primi due, per le scale delle due tute e il sollevamento del pilota; SuitOpeningTest i numeri della tuta che si
    // apre; GuiMapTest la mappa dell'interfaccia; TierPaletteTest le note d'arte, per i colori del Rottame. Gradle non
    // li vede da se': con la cache accesa, un commit che cambia solo uno di loro riuserebbe il risultato di prima. Un
    // file in piu' va aggiunto qui.
    inputs.files(
        rootProject.file("tools/art/exo.py"),
        rootProject.file("tools/art/heavy_design/checks.py"),
        rootProject.file("tools/art/designs/suit_opening.json"),
        rootProject.file("tools/art/gui_map.json"),
        rootProject.file("docs/arte/README.md"),
    ).withPropertyName("repositoryFiles").withPathSensitivity(PathSensitivity.RELATIVE)
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

val javaRelease: Int = property("mod.java").toString().toInt()

tasks.withType<JavaCompile> {
    options.release = javaRelease
    options.encoding = "UTF-8"
}

java {
    sourceCompatibility = JavaVersion.toVersion(javaRelease)
    targetCompatibility = JavaVersion.toVersion(javaRelease)
    withSourcesJar()
}

// Risorse per versione di Minecraft: src/main/resources-mc<versione> (es. resources-mc1.20.1) si aggiunge alle risorse
// comuni delle varianti di quella versione. La cartella puo' mancare: Gradle ignora una srcDir inesistente. Oggi porta
// le due configurazioni dei mixin della sua versione (redstone_exoframes.mixins.json e quella solo di Fabric,
// redstone_exoframes.fabric.mixins.json), i dati della sua versione (ricette, avanzamenti di sblocco, tabella di
// bottino e tag del caricatore, scritti da tools/gen_data.py) e, solo su 1.20.1, le texture trasparenti del layer
// armatura vanilla per il materiale "frame".
sourceSets.main {
    resources.srcDir(rootProject.file("src/main/resources-mc$mc"))
    // Grandezza reale (design par. 4.8): un mixin di Player per versione del gioco, senza direttive. Si compila solo
    // quello della versione della variante: l'altro non finirebbe mai caricato (non e' nella configurazione dei mixin)
    // e farebbe stampare a remapJar un "Cannot remap" a ogni build, lo stesso messaggio di un bersaglio sbagliato vero.
    val otherSizeMixin = if (mc == "1.20.1") "PlayerSize121Mixin" else "PlayerSize120Mixin"
    java.exclude("com/toxineren/exoframes/mixin/$otherSizeMixin.java")
    // La telecamera piu' lontana (design exoframe pesante §14.8): un mixin client di Camera per versione del gioco, che
    // dalla 1.20.1 alla 1.21.1 cambia il tipo della distanza, da double a float. Si compila solo il suo, per la stessa
    // ragione.
    val otherCameraMixin = if (mc == "1.20.1") "CameraDistance121Mixin" else "CameraDistance120Mixin"
    java.exclude("com/toxineren/exoframes/mixin/client/$otherCameraMixin.java")
    // La portata del pesante su Fabric 1.20.1, dove non ha attributi (design exoframe pesante §3.4, §14.15): il mixin
    // di GameRenderer.pick, per la mira, e quello di Item.getPlayerPOVHitResult, per gli oggetti che rifanno un raggio
    // loro, si compilano solo in quella variante. Nelle altre tre non finirebbero mai caricati (su 1.21.1-fabric la
    // configurazione solo di Fabric e' vuota, Forge e NeoForge non la leggono): il controllo (e3) di
    // tools/check_jars.sh vuole le due classi solo nel jar di 1.20.1-fabric.
    if (variant != "1.20.1-fabric") {
        java.exclude("com/toxineren/exoframes/mixin/fabric/**", "com/toxineren/exoframes/mixin/client/fabric/**")
    }
    // Il raggio del pennello (design exoframe pesante §14.15): su 1.20.1 e' un numero fisso, su Fabric e su Forge, e
    // dalla 1.21.1 segue gli attributi della portata. Il suo mixin si compila solo su 1.20.1, per la stessa ragione.
    if (mc != "1.20.1") java.exclude("com/toxineren/exoframes/mixin/BrushReach120Mixin.java")
}

tasks.processResources {
    // Ogni jar porta solo i metadati del proprio loader, e la configurazione dei mixin solo di Fabric (design exoframe
    // pesante §3.4) solo i jar Fabric: la elenca fabric.mod.json, e Forge e NeoForge non la leggono.
    if (loader != "fabric") exclude("fabric.mod.json")
    if (loader != "forge") exclude("META-INF/mods.toml")
    if (loader != "neoforge") exclude("META-INF/neoforge.mods.toml")
    if (loader != "fabric") exclude("redstone_exoframes.fabric.mixins.json")

    val props = mapOf(
        "version" to project.version.toString(),
        "mc_range" to project.property("mod.mc_range").toString(),
        "loader_range" to project.property("mod.loader_range").toString(),
        "neoforge_range" to (project.findProperty("mod.neoforge_range") ?: "").toString(),
        "pack_format" to project.property("mod.pack_format").toString(),
        // Versioni minime dichiarate nei metadati: quelle con cui il mod e' compilato e provato.
        "architectury_version" to project.property("deps.architectury").toString(),
        "geckolib_version" to project.property("deps.geckolib").toString(),
        "fabric_api_version" to (project.findProperty("deps.fabric_api") ?: "").toString().substringBefore('+'),
    )
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "pack.mcmeta")) {
        expand(props)
    }
}

tasks.register<Copy>("collectJar") {
    group = "build"
    description = "Copia il jar rimappato di questa variante in build/libs/all della radice."
    from(tasks.named<AbstractArchiveTask>("remapJar").flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs/all"))
}
