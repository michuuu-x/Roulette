package me.matsubara.roulette.listener.npc;

import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.SimplePacketListenerAbstract;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import me.matsubara.roulette.RoulettePlugin;
import me.matsubara.roulette.game.Game;
import me.matsubara.roulette.gui.GameGUI;
import me.matsubara.roulette.npc.NPC;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PlayerNPCInteract extends SimplePacketListenerAbstract {

    private final RoulettePlugin plugin;

    public PlayerNPCInteract(RoulettePlugin plugin) {
        super(PacketListenerPriority.HIGHEST);
        this.plugin = plugin;
    }

    @Override
    public void onPacketPlayReceive(@NotNull PacketPlayReceiveEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        // Since 26.1, attacks have their own packet.
        if (event.getPacketType() == PacketType.Play.Client.ATTACK) {
            int attacked = new WrapperPlayClientAttack(event).getEntityId();
            plugin.getNpcPool().getNPC(attacked).ifPresent(npc -> imitateHit(npc, player));
            return;
        }

        if (event.getPacketType() != PacketType.Play.Client.INTERACT_ENTITY) return;

        WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);

        InteractionHand hand = wrapper.getHand();
        if (hand != InteractionHand.MAIN_HAND) return;

        int entityId = wrapper.getEntityId();

        NPC npc = plugin.getNpcPool().getNPC(entityId).orElse(null);
        if (npc == null) return;

        // We only want to open the game editor IF the player right-clicks the NPC.
        WrapperPlayClientInteractEntity.InteractAction action = wrapper.getAction();
        // Since 26.1, every right-click is received as INTERACT_AT.
        WrapperPlayClientInteractEntity.InteractAction rightClick = event.getServerVersion().isNewerThanOrEquals(ServerVersion.V_26_1) ?
                WrapperPlayClientInteractEntity.InteractAction.INTERACT_AT :
                WrapperPlayClientInteractEntity.InteractAction.INTERACT;
        if (action != rightClick) {
            if (action == WrapperPlayClientInteractEntity.InteractAction.ATTACK) imitateHit(npc, player);
            return;
        }

        // If, for some reason, the game is null, return.
        Game game = plugin.getGameManager().getGameByNPC(npc);
        if (game == null) return;

        // If the player is playing or not sneaking, return.
        if (game.isPlaying(player) || !player.isSneaking() || !canEdit(game, player)) return;

        // For some reason, the event gets called 4 times when right cliking an NPC.
        if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof GameGUI)) {
            plugin.getServer().getScheduler().runTask(plugin, () -> new GameGUI(game, player));
        }
    }

    private void imitateHit(@NotNull NPC npc, Player player) {
        if (npc.isInsideFOV(player)) npc.animation().queueSwing().send(player);
    }

    private boolean canEdit(Game game, @NotNull Player player) {
        if (!player.hasPermission("roulette.edit")) return false;
        return game.getOwner().equals(player.getUniqueId()) || player.hasPermission("roulette.edit.others");
    }
}