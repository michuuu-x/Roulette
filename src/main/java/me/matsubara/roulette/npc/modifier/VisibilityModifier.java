package me.matsubara.roulette.npc.modifier;

import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.matsubara.roulette.npc.NPC;

import java.util.Collections;
import java.util.EnumSet;

public class VisibilityModifier extends NPCModifier {

    // Static actions we need to send out for all player updates.
    private static final EnumSet<WrapperPlayServerPlayerInfoUpdate.Action> ADD_ACTIONS = EnumSet.of(
            WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER,
            WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_LISTED,
            WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_LATENCY,
            WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_GAME_MODE,
            WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_DISPLAY_NAME);

    public VisibilityModifier(NPC npc) {
        super(npc);
    }

    public VisibilityModifier queuePlayerListChange(boolean remove) {
        if (remove) {
            queueInstantly(((npc, player) -> new WrapperPlayServerPlayerInfoRemove(Collections.singletonList(npc.getProfile().getUUID()))));
            return this;
        }

        queuePacket((npc, player) -> {
            UserProfile profile = npc.getProfile();
            WrapperPlayServerPlayerInfoUpdate.PlayerInfo info = new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(profile, false, 20, GameMode.CREATIVE, null, null);
            return new WrapperPlayServerPlayerInfoUpdate(ADD_ACTIONS, info);
        });

        return this;
    }

    public VisibilityModifier queueSpawn() {
        queueInstantly((npc, player) -> {
            com.github.retrooper.packetevents.protocol.world.Location at = SpigotConversionUtil.fromBukkitLocation(npc.getLocation());
            return new WrapperPlayServerSpawnEntity(npc.getEntityId(),
                    npc.getProfile().getUUID(),
                    EntityTypes.PLAYER,
                    at,
                    at.getYaw(),
                    0,
                    null);
        });

        return this;
    }

    public VisibilityModifier queueDestroy() {
        queueInstantly((npc, player) -> new WrapperPlayServerDestroyEntities(npc.getEntityId()));
        return this;
    }
}