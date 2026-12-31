package com.toxineren.exoframes.frame;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * L'arrivo in un'altra dimensione di chi indossa un telaio (design exoframe pesante §12.14). Da un portale il gioco
 * rimette chi viaggia all'altezza che aveva nel portale di partenza, in proporzione allo spazio libero sopra la sua
 * testa. Il pesante in piedi, alto 4,95, e' piu' alto dell'interno di un portale nuovo, alto tre: lo spazio e'
 * negativo, e chi e' partito con i piedi staccati da terra arriva fino a 1,95 sotto il pavimento, dove non sta in
 * nessuna posa e non si muove piu'. Con un teletrasporto, invece, si puo' arrivare a ridosso di un ostacolo, dove un
 * giocatore, largo 0,6, sta e la tuta, larga 0,8, no. {@link SuitTick#tick} chiama {@link #settle} al primo tick nella
 * dimensione nuova, se le coordinate non sono quelle del tick prima, e prima che nello stesso tick il gioco scelga la
 * posa.
 */
final class PortalArrival {
    private PortalArrival() {
    }

    /**
     * Se il giocatore dove sta non entra nemmeno a carponi (il riquadro della posa {@code SWIMMING}, con la grandezza
     * della tuta, urta qualcosa), lo porta nel posto libero piu' vicino per quel riquadro, fino a 0,4 di lato e a tre
     * blocchi piu' su. Lo cerca il gioco, con il metodo che usa per chi esce da un portale ed e' alto al piu' quattro
     * blocchi ({@code CollisionGetter.findFreePosition}): chi e' affondato torna sul pavimento, chi tocca di fianco un
     * muro o una colonna si scosta e non ci sale sopra. Se entra gia' dove sta, o se un posto non c'e', non lo muove; e
     * nemmeno uno spettatore, che attraversa i blocchi. I conti stanno nel design exoframe pesante §13: il posto che
     * torna non e' esatto, e chi e' gia' a posto a meno di un decimilionesimo di blocco non si tocca.
     * <p>
     * La ricerca guarda solo i blocchi: una barca rimasta nel portale d'arrivo non la vede, e chi ci arriva dentro
     * resta, o torna, sul pavimento, a carponi anche li'.
     * <p>
     * Dopo il teletrasporto la connessione prende nota del posto nuovo ({@code resetPosition}), come fa il gioco dopo
     * il suo all'arrivo da un portale: alla fine di questo tick la connessione rimette il giocatore nell'ultimo posto
     * di cui ha preso nota, e quello di prima e' dentro il pavimento, dove resterebbe fino alla conferma del client.
     * Il giocatore si mette anche subito a carponi: in piedi potrebbe avere gli occhi nella cornice del portale o in un
     * soffitto, e il gioco, che in questo tick guarda se soffoca prima di scegliergli la posa, gli toglierebbe mezzo
     * cuore. Succede se il client ha gia' confermato l'arrivo: prima il giocatore e' invulnerabile.
     */
    static void settle(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        AABB box = player.getDimensions(Pose.SWIMMING).makeBoundingBox(player.position());
        if (player.isSpectator() || level.noCollision(player, box.deflate(1.0E-7))) {
            return;
        }
        Vec3 center = box.getCenter();
        double w = box.getXsize();
        double h = box.getYsize();
        // dove puo' stare il centro del riquadro: e' lui che la ricerca torna, e i piedi stanno h / 2 piu' sotto
        AABB places = AABB.ofSize(center, w, 0.0, w).expandTowards(0.0, 3.0, 0.0).inflate(1.0E-6);
        level.findFreePosition(player, Shapes.create(places), center, w, h, w).ifPresent(free -> {
            player.teleportTo(level, free.x, free.y - h / 2.0, free.z, player.getYRot(), player.getXRot());
            player.connection.resetPosition();
            player.setPose(Pose.SWIMMING);
        });
    }
}
