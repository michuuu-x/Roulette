package me.matsubara.roulette.npc.modifier;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemSwingAnimation;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSwingAnimation;
import me.matsubara.roulette.npc.NPC;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * A modifier for various animations a npc can play.
 */
public class AnimationModifier extends NPCModifier {

    /**
     * Creates a new modifier.
     *
     * @param npc The npc this modifier is for.
     * @see NPC#animation()
     */
    @ApiStatus.Internal
    public AnimationModifier(@NotNull NPC npc) {
        super(npc);
    }

    /**
     * Queues a swing of the main hand.
     *
     * @return The same instance of this class, for chaining.
     */
    @NotNull
    public AnimationModifier queueSwing() {
        super.queueInstantly((targetNpc, target) -> createSwingPacket(targetNpc.getEntityId()));
        return this;
    }

    /**
     * Creates the packet that swings the main hand of an entity.
     * Since 26.3, swinging has its own packet instead of being one of the entity animations.
     *
     * @param entityId The id of the entity.
     * @return The packet for the version of the server.
     */
    public static @NotNull PacketWrapper<?> createSwingPacket(int entityId) {
        if (PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_26_3)) {
            // Same values as the default swing of the server.
            ItemSwingAnimation whack = new ItemSwingAnimation(ItemSwingAnimation.Type.WHACK, 6);
            return new WrapperPlayServerSwingAnimation(entityId, InteractionHand.MAIN_HAND, whack);
        }
        return new WrapperPlayServerEntityAnimation(entityId, WrapperPlayServerEntityAnimation.EntityAnimationType.SWING_MAIN_ARM);
    }
}
