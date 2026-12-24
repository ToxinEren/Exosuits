package com.toxineren.exoframes.frame;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

/**
 * L'arrivo da un portale di chi indossa un telaio (design exoframe pesante §12.14). Il gioco rimette chi viaggia
 * all'altezza che aveva nel portale di partenza, in proporzione allo spazio libero sopra la sua testa. Il pesante in
 * piedi, alto 4,95, e' piu' alto dell'interno di un portale nuovo, alto tre: lo spazio e' negativo, e chi e' partito
 * con i piedi staccati da terra arriva fino a 1,95 sotto il pavimento, dove non sta in nessuna posa e non si muove
 * piu'. {@link SuitTick#tick} chiama {@link #settle} al primo tick nella dimensione nuova, se le coordinate non sono
 * quelle del tick prima, e prima che nello stesso tick il gioco scelga la posa.
 */
final class PortalArrival {
    private PortalArrival() {
    }

    /**
     * Se il giocatore dove sta non entra nemmeno a carponi (il riquadro della posa {@code SWIMMING}, con la grandezza
     * della tuta, urta qualcosa), prova con i piedi alla prima altezza intera sopra di loro e alle due dopo, con la
     * stessa x e la stessa z, e lo porta alla prima in cui entra. Chi e' affondato di piu' di un blocco trova il
     * pavimento alla seconda, e la terza gli serve se accanto al portale un tappeto, una lastra o un gradino tocca il
     * suo riquadro. Se entra gia' dove sta, o in nessuna delle tre, non lo muove; e nemmeno uno spettatore, che
     * attraversa i blocchi.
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
        EntityDimensions crawling = player.getDimensions(Pose.SWIMMING);
        Vec3 feet = player.position();
        if (player.isSpectator() || level.noCollision(player, crawling.makeBoundingBox(feet))) {
            return;
        }
        double above = Math.floor(feet.y) + 1.0;
        for (double y = above; y <= above + 2.0; y++) {
            if (level.noCollision(player, crawling.makeBoundingBox(feet.x, y, feet.z))) {
                player.teleportTo(level, feet.x, y, feet.z, player.getYRot(), player.getXRot());
                player.connection.resetPosition();
                player.setPose(Pose.SWIMMING);
                return;
            }
        }
    }
}
