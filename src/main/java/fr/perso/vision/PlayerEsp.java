package fr.perso.vision;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Boite, trait et nom avec distance pour chaque joueur charge par le client. */
final class PlayerEsp {
    private static final int COLOR = 0xFFFF4040;

    private PlayerEsp() {
    }

    static void draw(Minecraft client) {
        float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        // Point de depart des traits : un bloc devant les yeux (au centre de l'ecran).
        Vec3 start = client.player.getEyePosition(partialTick)
                .add(client.player.getViewVector(partialTick));

        for (AbstractClientPlayer other : client.level.players()) {
            if (other == client.player || other.isSpectator()) {
                continue;
            }
            // Position interpolee pour que la boite suive le joueur sans saccades.
            Vec3 position = other.getPosition(partialTick);
            AABB box = other.getBoundingBox().move(position.subtract(other.position()));

            Gizmos.cuboid(box, GizmoStyle.stroke(COLOR, 2.0f)).setAlwaysOnTop();
            Gizmos.line(start, box.getCenter(), COLOR, 1.5f).setAlwaysOnTop();

            int distance = (int) client.player.distanceTo(other);
            Gizmos.billboardText(
                    other.getName().getString() + " (" + distance + " m)",
                    position.add(0, box.getYsize() + 0.6, 0),
                    TextGizmo.Style.forColorAndCentered(0xFFFFFFFF).withScale(0.6f)
            ).setAlwaysOnTop();
        }
    }
}
