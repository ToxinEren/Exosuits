"""guasto.py <clone> <nome>...: mette nel codice nuovo un difetto per volta (o piu' d'uno insieme, se toccano test diversi), per vedere il test che cade. Da buttare."""
import sys
C=sys.argv[1]; J=C+'/src/main/java/com/toxineren/exoframes/'
G={
 # un ordine diverso dentro il pacco: prima sparisce il telaio, poi compare la tuta
 'ordine':[('frame/SuitMotion.java','''List.of(armor(player),
                new ClientboundRemoveEntitiesPacket(frame.getId()));''','''List.of(
                new ClientboundRemoveEntitiesPacket(frame.getId()), armor(player));''')],
 # la posizione del gioco arriva a chi entra prima del pacco
 'posizione':[('frame/FrameEntry.java','''        SuitMotion.announce(player, spot, record.yaw(), frame); // prima della posizione che manda il teletrasporto
        player.teleportTo(level, spot.x, spot.y, spot.z, record.yaw(), player.getXRot());
''','''        player.teleportTo(level, spot.x, spot.y, spot.z, record.yaw(), player.getXRot());
        SuitMotion.announce(player, spot, record.yaw(), frame);
''')],
 # l'annuncio da solo, e poi un pacco con gli altri due
 'annuncio-fuori':[('frame/SuitMotion.java','''                .forEach(near -> Compat.net().sendBundled(near, SuitMotionPacket.ID, announcement, change));
''','''                .forEach(near -> {
                    Compat.net().sendToPlayer(near, SuitMotionPacket.ID, announcement);
                    near.connection.send(new net.minecraft.network.protocol.game.ClientboundBundlePacket(
                            List.copyOf(change)));
                });
''')],
 # il telaio che sparisce lo manda solo il gioco, dopo il pacco
 'telaio-fuori':[('frame/SuitMotion.java','''List.of(armor(player),
                new ClientboundRemoveEntitiesPacket(frame.getId()));''','''List.of(armor(player));''')],
 # il gestore mette al posto solo chi cavalcava o non e' il giocatore locale, com'era prima
 'locale':[('frame/SuitMotion.java','''        player.stopRiding();
        player.moveTo(message.x(), message.y(), message.z(), yaw, player.getXRot());
''','''        boolean riding = player.isPassenger();
        player.stopRiding();
        if (player != local || riding) {
            player.moveTo(message.x(), message.y(), message.z(), yaw, player.getXRot());
        }
''')],
 # al posto, ma senza il posto del tick prima: disegnato fra i due scivolerebbe
 'scivola':[('frame/SuitMotion.java','''        player.moveTo(message.x(), message.y(), message.z(), yaw, player.getXRot());
''','''        player.setPos(message.x(), message.y(), message.z());
''')],
}
for name in sys.argv[2:]:
    for f,a,b in G[name]:
        s=open(J+f,encoding='utf-8').read(); assert s.count(a)==1,(name,f,s.count(a)); open(J+f,'w',encoding='utf-8').write(s.replace(a,b))
    print('guasto',name)
