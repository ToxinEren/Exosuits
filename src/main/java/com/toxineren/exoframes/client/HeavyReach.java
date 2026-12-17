package com.toxineren.exoframes.client;

/**
 * La mira di chi indossa il pesante su Fabric 1.20.1 (design exoframe pesante §3.4): i punti d'ingresso del mixin di
 * {@code GameRenderer.pick} di quella variante, dove la portata non ha attributi. Ogni aggancio del mixin e' una sola
 * chiamata a uno di questi metodi, che decidono; sulle altre tre varianti nessuno li chiama, perche' la mira legge
 * gli attributi della portata. Per ora ciascuno da' il valore del gioco e non scarta nulla: le regole, la portata del
 * pesante e gli scarti di cio' che il server rifiuterebbe, arrivano con la portata (design exoframe pesante §3.4,
 * §10.2).
 */
public final class HeavyReach {
    private HeavyReach() {
    }

    /**
     * La portata sui blocchi con cui il gioco mira: il primo double locale di {@code GameRenderer.pick}, che viene da
     * {@code MultiPlayerGameMode.getPickRange()}.
     *
     * @param vanilla la portata del gioco
     * @return la portata con cui mirare; per ora quella del gioco
     */
    public static double onBlockRange(double vanilla) {
        return vanilla;
    }

    /**
     * Il quadrato della portata sulle entita': la costante 9,0 di {@code GameRenderer.pick}, che il gioco usa solo
     * fuori dalla creativa.
     *
     * @param vanilla il quadrato della portata del gioco
     * @return il quadrato con cui confrontare i colpi sulle entita'; per ora quello del gioco
     */
    public static double onEntityRangeSqr(double vanilla) {
        return vanilla;
    }

    /**
     * In coda a {@code GameRenderer.pick}, con il colpo della mira ({@code Minecraft.hitResult}) gia' deciso: il posto
     * degli scarti. Per ora non fa nulla.
     */
    public static void onPicked() {
    }
}
