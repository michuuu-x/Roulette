package me.matsubara.roulette.model.stand;

import com.google.common.base.Strings;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import lombok.Getter;
import lombok.Setter;
import me.matsubara.roulette.RoulettePlugin;
import me.matsubara.roulette.model.stand.data.ItemSlot;
import me.matsubara.roulette.model.stand.data.Pose;
import me.matsubara.roulette.util.Reflection;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

@Getter
public final class PacketStand {

    private final RoulettePlugin plugin;
    private final int id;
    private final UUID uniqueId;
    private final StandSettings settings;
    private final boolean isStand;
    private @Setter Location location;
    private World world;
    private boolean destroyed;

    private Object spawn;
    private Object metadata;
    private Object teleport;
    private Object destroyEntities;
    private List<Object> equipments;

    // Classes.
    private static final Class<?> CRAFT_CHAT_MESSAGE;
    private static final Class<?> CRAFT_ITEM_STACK;
    private static final Class<?> CRAFT_ENTITY_TYPE;
    private static final Class<?> ENTITY;
    private static final Class<?> ENTITY_ARMOR_STAND;
    private static final Class<?> ENTITY_DISPLAY;
    private static final Class<?> ENTITY_TEXT_DISPLAY;
    private static final Class<?> PACKET_SPAWN_ENTITY;
    private static final Class<?> PACKET_ENTITY_TELEPORT;
    private static final Class<?> PACKET_ENTITY_METADATA;
    private static final Class<?> PACKET_ENTITY_EQUIPMENT;
    private static final Class<?> ITEM_STACK;
    private static final Class<?> PACKET_ENTITY_DESTROY;
    private static final Class<?> PAIR;
    private static final Class<?> VECTOR3F;
    private static final Class<?> I_CHAT_BASE_COMPONENT;
    private static final Class<?> DATA_WATCHER_OBJECT;
    private static final Class<?> DATA_WATCHER_ITEM;
    private static final Class<?> ENTITY_TYPES;
    private static final Class<?> VEC_3D;
    private static final Class<?> POSITION_MOVE_ROTATION;
    private static final Class<?> ENTITY_PLAYER;
    private static final Class<?> CRAFT_PLAYER;
    private static final Class<?> SERVER_PLAYER_CONNECTION;
    private static final Class<?> GAME_PACKET_LISTENER;
    private static final Class<?> PACKET;

    // Methods.
    private static final MethodHandle asNMSCopy;
    private static final MethodHandle of;
    private static final MethodHandle fromStringOrNull;
    private static final MethodHandle dataValue;
    private static final MethodHandle getHandle;
    private static final MethodHandle sendPacket;

    // Constructors.
    private static final MethodHandle packetSpawnEntity;
    private static final MethodHandle packetEntityTeleport;
    private static final MethodHandle packetEntityEquipment;
    private static final MethodHandle packetEntityDestroy;
    private static final MethodHandle vector3f;
    private static final MethodHandle packetEntityMetadata;
    private static final MethodHandle dataWatcherItem;
    private static final MethodHandle positionMoveRotation;
    private static final MethodHandle vec3d;

    // Fields.
    private static final MethodHandle CONNECTION;
    private static final Object DWO_ENTITY_DATA;
    private static final Object DWO_ARMOR_STAND_DATA;
    private static final Object DWO_CUSTOM_NAME;
    private static final Object DWO_CUSTOM_NAME_VISIBLE;
    private static final Object DWO_SCALE_ID;
    private static final Object DWO_TEXT_ID;
    private static final Object DWO_BACKGROUND_COLOR_ID;

    public static final Object DWO_HEAD_POSE;
    public static final Object DWO_BODY_POSE;
    public static final Object DWO_LEFT_ARM_POSE;
    public static final Object DWO_RIGHT_ARM_POSE;
    public static final Object DWO_LEFT_LEG_POSE;
    public static final Object DWO_RIGHT_LEG_POSE;

    private static final Object ZERO;
    private static final Object ARMOR_STAND;
    private static final Object TEXT_DISPLAY;

    static {
        // Initialize classes.
        CRAFT_CHAT_MESSAGE = Reflection.getCraftClass("util", "CraftChatMessage");
        CRAFT_ITEM_STACK = Reflection.getCraftClass("inventory", "CraftItemStack");
        CRAFT_ENTITY_TYPE = Reflection.getCraftClass("entity", "CraftEntityType");
        ENTITY = Reflection.getNMSClass("world.entity", "Entity");
        ENTITY_ARMOR_STAND = Reflection.getNMSClass("world.entity.decoration", "ArmorStand", "EntityArmorStand");
        ENTITY_DISPLAY = Reflection.getNMSClass("world.entity", "Display");
        ENTITY_TEXT_DISPLAY = Reflection.getNMSClass("world.entity", "Display$TextDisplay");
        PACKET_SPAWN_ENTITY = Reflection.getNMSClass("network.protocol.game", "ClientboundAddEntityPacket", "PacketPlayOutSpawnEntity");
        PACKET_ENTITY_TELEPORT = Reflection.getNMSClass("network.protocol.game", "ClientboundTeleportEntityPacket", "PacketPlayOutEntityTeleport");
        PACKET_ENTITY_METADATA = Reflection.getNMSClass("network.protocol.game", "ClientboundSetEntityDataPacket", "PacketPlayOutEntityMetadata");
        PACKET_ENTITY_EQUIPMENT = Reflection.getNMSClass("network.protocol.game", "ClientboundSetEquipmentPacket", "PacketPlayOutEntityEquipment");
        ITEM_STACK = Reflection.getNMSClass("world.item", "ItemStack");
        PACKET_ENTITY_DESTROY = Reflection.getNMSClass("network.protocol.game", "ClientboundRemoveEntitiesPacket", "PacketPlayOutEntityDestroy");
        PAIR = Reflection.getUnversionedClass("com.mojang.datafixers.util.Pair");
        VECTOR3F = Reflection.getNMSClass("core", "Rotations", "Vector3f");
        I_CHAT_BASE_COMPONENT = Reflection.getNMSClass("network.chat", "Component", "IChatBaseComponent");
        DATA_WATCHER_OBJECT = Reflection.getNMSClass("network.syncher", "EntityDataAccessor", "DataWatcherObject");
        DATA_WATCHER_ITEM = Reflection.getNMSClass("network.syncher", "SynchedEntityData$DataItem", "DataWatcher$Item");
        ENTITY_TYPES = Reflection.getNMSClass("world.entity", "EntityType", "EntityTypes");
        VEC_3D = Reflection.getNMSClass("world.phys", "Vec3", "Vec3D");
        POSITION_MOVE_ROTATION = Reflection.getNMSClass("world.entity", "PositionMoveRotation", "PositionMoveRotation");
        ENTITY_PLAYER = Reflection.getNMSClass("server.level", "ServerPlayer", "EntityPlayer");
        CRAFT_PLAYER = Reflection.getCraftClass("entity", "CraftPlayer");
        SERVER_PLAYER_CONNECTION = Reflection.getNMSClass("server.network", "ServerPlayerConnection", "PlayerConnection");
        GAME_PACKET_LISTENER = Reflection.getNMSClass("server.network", "ServerGamePacketListenerImpl", "PlayerConnection");
        PACKET = Reflection.getNMSClass("network.protocol", "Packet");

        // Initialize methods.
        asNMSCopy = Reflection.getMethod(CRAFT_ITEM_STACK, "asNMSCopy", MethodType.methodType(ITEM_STACK, ItemStack.class), true, true);
        of = Reflection.getMethod(PAIR, "of", MethodType.methodType(PAIR, Object.class, Object.class), true, true);
        fromStringOrNull = Reflection.getMethod(CRAFT_CHAT_MESSAGE, "fromStringOrNull", MethodType.methodType(I_CHAT_BASE_COMPONENT, String.class), true, true);
        dataValue = getDataValueMethod();
        getHandle = Reflection.getMethod(CRAFT_PLAYER, "getHandle");
        sendPacket = Reflection.getMethod(SERVER_PLAYER_CONNECTION, "send", MethodType.methodType(void.class, PACKET), "b", "a", "sendPacket");

        // Initialize constructors.
        packetSpawnEntity = Reflection.getConstructor(
                PACKET_SPAWN_ENTITY,
                int.class,
                UUID.class,
                double.class,
                double.class,
                double.class,
                float.class,
                float.class,
                ENTITY_TYPES,
                int.class,
                VEC_3D,
                double.class);
        packetEntityTeleport = Reflection.getConstructor(PACKET_ENTITY_TELEPORT, int.class, POSITION_MOVE_ROTATION, Set.class, boolean.class);
        packetEntityEquipment = Reflection.getConstructor(PACKET_ENTITY_EQUIPMENT, int.class, List.class);
        packetEntityDestroy = Reflection.getConstructor(PACKET_ENTITY_DESTROY, int[].class);
        vector3f = Reflection.getConstructor(VECTOR3F, float.class, float.class, float.class);
        packetEntityMetadata = Reflection.getConstructor(PACKET_ENTITY_METADATA, int.class, List.class);
        dataWatcherItem = Reflection.getConstructor(DATA_WATCHER_ITEM, DATA_WATCHER_OBJECT, Object.class);
        positionMoveRotation = Reflection.getConstructor(POSITION_MOVE_ROTATION, VEC_3D, VEC_3D, float.class, float.class);
        vec3d = Reflection.getConstructor(VEC_3D, double.class, double.class, double.class);

        // Initialize fields.
        CONNECTION = Reflection.getField(ENTITY_PLAYER, GAME_PACKET_LISTENER, "connection", true, "f", "c", "b", "g", "playerConnection");

        // The data accessors are taken by their order, since their names depend on the mappings and the version.
        List<Object> entityData = getDataAccessors(ENTITY);
        DWO_ENTITY_DATA = entityData.get(0);
        DWO_CUSTOM_NAME = entityData.get(2);
        DWO_CUSTOM_NAME_VISIBLE = entityData.get(3);

        List<Object> armorStandData = getDataAccessors(ENTITY_ARMOR_STAND);
        DWO_ARMOR_STAND_DATA = armorStandData.get(0);
        DWO_HEAD_POSE = armorStandData.get(1);
        DWO_BODY_POSE = armorStandData.get(2);
        DWO_LEFT_ARM_POSE = armorStandData.get(3);
        DWO_RIGHT_ARM_POSE = armorStandData.get(4);
        DWO_LEFT_LEG_POSE = armorStandData.get(5);
        DWO_RIGHT_LEG_POSE = armorStandData.get(6);

        DWO_SCALE_ID = getDataAccessors(ENTITY_DISPLAY).get(4);

        List<Object> textDisplayData = getDataAccessors(ENTITY_TEXT_DISPLAY);
        DWO_TEXT_ID = textDisplayData.get(0);
        DWO_BACKGROUND_COLOR_ID = textDisplayData.get(2);

        try {
            ZERO = vec3d.invoke(0.0d, 0.0d, 0.0d);
        } catch (Throwable throwable) {
            throw new IllegalStateException(throwable);
        }

        ARMOR_STAND = getType(EntityType.ARMOR_STAND);
        TEXT_DISPLAY = getType(EntityType.TEXT_DISPLAY);
    }

    /**
     * Get the data accessors declared by an entity class, sorted by their ID.
     */
    private static @NotNull List<Object> getDataAccessors(@NotNull Class<?> clazz) {
        // The ID getter is the only method of the accessor returning an int, besides hashCode.
        Method getId = Arrays.stream(DATA_WATCHER_OBJECT.getDeclaredMethods())
                .filter(method -> method.getParameterCount() == 0
                        && method.getReturnType() == int.class
                        && !method.getName().equals("hashCode"))
                .findFirst()
                .orElseThrow();

        try {
            SortedMap<Integer, Object> accessors = new TreeMap<>();
            for (Field field : clazz.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || field.getType() != DATA_WATCHER_OBJECT) continue;

                field.setAccessible(true);
                Object accessor = field.get(null);
                accessors.put((int) getId.invoke(accessor), accessor);
            }
            return new ArrayList<>(accessors.values());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Can't get the data accessors of " + clazz.getName() + "!", exception);
        }
    }

    /**
     * Get the method which converts a data item into the value sent in the metadata packet.
     */
    private static @NotNull MethodHandle getDataValueMethod() {
        // Every other getter of the item returns a primitive, the accessor or the value itself.
        Method value = Arrays.stream(DATA_WATCHER_ITEM.getDeclaredMethods())
                .filter(method -> method.getParameterCount() == 0
                        && !Modifier.isStatic(method.getModifiers())
                        && !method.getReturnType().isPrimitive()
                        && method.getReturnType() != Object.class
                        && method.getReturnType() != DATA_WATCHER_OBJECT)
                .findFirst()
                .orElseThrow();

        try {
            value.setAccessible(true);
            return MethodHandles.lookup().unreflect(value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public PacketStand(RoulettePlugin plugin, @NotNull Location location, StandSettings settings) {
        this(plugin, location, settings, true);
    }

    public PacketStand(RoulettePlugin plugin, @NotNull Location location, StandSettings settings, boolean isStand) {
        this.plugin = plugin;
        this.id = SpigotReflectionUtil.generateEntityId();
        this.uniqueId = UUID.randomUUID();
        this.settings = settings;
        this.isStand = isStand;
        invalidTeleport(location);
    }

    public void spawn(@NotNull Player player) {
        if (destroyed) return;

        // There's no need to send a teleport packet when spawning.
        Object connection = getPlayerConnection(player);
        sendPacket(connection, createSpawnPacket(), createMetadata());
        sendPacket(connection, createEquipment().toArray());
    }

    private Object createSpawnPacket() {
        if (spawn != null) return spawn;

        float yaw = location.getYaw() % 360.0f;
        float pitch = clampPitch(location.getPitch()) % 360.0f;

        try {
            return (spawn = packetSpawnEntity.invoke(
                    id,
                    uniqueId,
                    clampXZ(location.getX()),
                    location.getY(),
                    clampXZ(location.getZ()),
                    !Float.isFinite(pitch) ? 0.0f : pitch,
                    !Float.isFinite(yaw) ? 0.0f : yaw,
                    isStand ? ARMOR_STAND : TEXT_DISPLAY,
                    0,
                    ZERO,
                    location.getYaw()));
        } catch (Throwable throwable) {
            throw new RuntimeException("Failed to create a packet!", throwable);
        }
    }

    private static double clampXZ(double value) {
        return value < -3.0e7 ? -3.0e7 : Math.min(value, 3.0e7);
    }

    private static float clampPitch(float value) {
        return value < -90.0f ? -90.0f : Math.min(value, 90.0f);
    }

    private Object createTeleport() {
        if (teleport != null) return teleport;

        try {
            Object position = vec3d.invoke(location.getX(), location.getY(), location.getZ());
            Object movement = positionMoveRotation.invoke(position, ZERO, location.getYaw(), location.getPitch());
            return (teleport = packetEntityTeleport.invoke(id, movement, Collections.emptySet(), false));
        } catch (Throwable throwable) {
            throw new RuntimeException("Failed to create a packet!", throwable);
        }
    }

    private void sendLocation(Player player) {
        // No need to send a head rotation packet (RotateHeadPacket/EntityHeadRotation).
        sendPacket(player, createTeleport());
    }

    public void teleport(Collection<Player> players, Location location) {
        if (invalidTeleport(location)) return;
        if (players.isEmpty()) return;

        // No need to send a head rotation packet (RotateHeadPacket/EntityHeadRotation).
        sendPacket(players, createTeleport());
    }

    public void teleport(Player player, Location location) {
        if (invalidTeleport(location)) return;

        sendLocation(player);
    }

    private boolean invalidTeleport(@NotNull Location location) {
        World world = location.getWorld();
        if (this.world != null && (world == null || !Objects.equals(world, this.world))) return true;

        this.location = location;
        this.world = world;

        spawn = null;
        teleport = null;

        return false;
    }

    private boolean invalid() {
        // Prevent errors when trying to send packets when the plugin is being disabled.
        return destroyed || !plugin.isEnabled();
    }

    private @NotNull List<Object> createEquipment() {
        if (!isStand) return Collections.emptyList();
        if (equipments != null) return equipments;

        List<Object> packets = new ArrayList<>();

        for (ItemSlot slot : ItemSlot.values()) {
            try {
                ItemStack temp = settings.getEquipment().get(slot);
                Object item = asNMSCopy.invoke(temp != null ? temp : RoulettePlugin.EMPTY_ITEM);

                packets.add(packetEntityEquipment.invoke(id, List.of(of.invoke(slot.getNmsObject(), item))));
            } catch (Throwable throwable) {
                throw new RuntimeException("Failed to create a packet!", throwable);
            }
        }

        return (equipments = packets);
    }

    public void sendEquipment(@NotNull Collection<Player> players) {
        equipments = null;
        if (players.isEmpty()) return;

        // Create the packets once and send them to the players.
        sendPacket(players, createEquipment().toArray());
    }

    public @Nullable Object createMetadata() {
        if (metadata != null) return metadata;

        try {
            List<Object> values = new ArrayList<>();
            for (Object item : getDataWatcherItems()) {
                values.add(dataValue.invoke(item));
            }

            return (metadata = packetEntityMetadata.invoke(id, values));
        } catch (Throwable throwable) {
            throw new RuntimeException("Failed to create a packet!", throwable);
        }
    }

    private @NotNull List<Object> getDataWatcherItems() {
        try {
            List<Object> dataWatcherItems = new ArrayList<>();
            String name = settings.getCustomName();

            if (isStand) {
                dataWatcherItems.add(dataWatcherItem.invoke(DWO_ENTITY_DATA, (byte)
                        ((settings.isFire() ? 0x01 : 0)
                                | (settings.isInvisible() ? 0x20 : 0)
                                | (settings.isGlow() ? 0x40 : 0))));

                dataWatcherItems.add(dataWatcherItem.invoke(DWO_ARMOR_STAND_DATA, (byte)
                        ((settings.isSmall() ? 0x01 : 0)
                                | (settings.isArms() ? 0x04 : 0)
                                | (settings.isBasePlate() ? 0 : 0x08)
                                | (settings.isMarker() ? 0x10 : 0))));

                for (Pose pose : Pose.values()) {
                    addPoses(dataWatcherItems, pose.getDwo(), pose.get(settings));
                }

                Optional<Object> optionalName = Optional.ofNullable(name != null && !name.isEmpty() ? fromStringOrNull.invoke(name) : null);
                dataWatcherItems.add(dataWatcherItem.invoke(DWO_CUSTOM_NAME, optionalName));
                dataWatcherItems.add(dataWatcherItem.invoke(DWO_CUSTOM_NAME_VISIBLE, settings.isCustomNameVisible()));
            } else {
                Vector scale = settings.getScale();
                dataWatcherItems.add(dataWatcherItem.invoke(DWO_SCALE_ID, new Vector3f(
                        (float) scale.getX(),
                        (float) scale.getY(),
                        (float) scale.getZ())));
                dataWatcherItems.add(dataWatcherItem.invoke(DWO_TEXT_ID, fromStringOrNull.invoke(Strings.nullToEmpty(name))));
                dataWatcherItems.add(dataWatcherItem.invoke(DWO_BACKGROUND_COLOR_ID, settings.getBackgroundColor()));
            }

            return dataWatcherItems;
        } catch (Throwable throwable) {
            throw new RuntimeException("Failed to create a packet!", throwable);
        }
    }

    private void addPoses(@NotNull List<Object> dataWatcherItems, Object dwoObject, @NotNull EulerAngle angle) throws Throwable {
        dataWatcherItems.add(dataWatcherItem.invoke(dwoObject, vector3f.invoke(
                (float) Math.toDegrees(angle.getX()),
                (float) Math.toDegrees(angle.getY()),
                (float) Math.toDegrees(angle.getZ()))));
    }

    public void sendMetadata(@NotNull Collection<Player> players) {
        metadata = null;
        if (players.isEmpty()) return;

        // Create the packet once and send it to the players.
        sendPacket(players, createMetadata());
    }

    public void sendMetadata(Player player) {
        sendPacket(player, createMetadata());
    }

    private @Nullable Object createDestroyEntitiesPacket() {
        if (destroyEntities != null) return destroyEntities;

        try {
            return (destroyEntities = packetEntityDestroy.invoke(new int[]{id}));
        } catch (Throwable throwable) {
            throw new RuntimeException("Failed to create a packet!", throwable);
        }
    }

    // This method should only be called when removing the vehicle.
    public void destroy() {
        sendPacket(world.getPlayers(), createDestroyEntitiesPacket());
        destroyed = true;
    }

    public void destroy(Player player) {
        sendPacket(player, createDestroyEntitiesPacket());
    }

    private void sendPacket(@NotNull Collection<Player> players, Object... packets) {
        for (Player player : players) {
            sendPacket(player, packets);
        }
    }

    public void sendPacket(Player player, Object... packets) {
        if (packets == null || packets.length == 0) return;

        sendPacket(getPlayerConnection(player), packets);
    }

    public void sendPacket(Object connection, Object... packets) {
        if (packets == null || packets.length == 0 || invalid()) return;

        try {
            for (Object packet : packets) {
                if (packet == null) continue;
                sendPacket.invoke(connection, packet);
            }
        } catch (Throwable throwable) {
            throw new RuntimeException("Failed to send a packet!", throwable);
        }
    }

    private @Nullable Object getPlayerConnection(Player player) {
        try {
            Object handle = getHandle.invoke(player);
            return CONNECTION.invoke(handle);
        } catch (Throwable throwable) {
            return null;
        }
    }

    private static @Nullable Object getType(EntityType type) {
        // CraftBukkit classes aren't obfuscated, so this works on every server.
        try {
            MethodHandle toNMS = Reflection.getMethod(CRAFT_ENTITY_TYPE, "bukkitToMinecraft", MethodType.methodType(ENTITY_TYPES, EntityType.class), true, true);
            return Objects.requireNonNull(toNMS).invoke(type);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Can't convert the entity type " + type + "!", throwable);
        }
    }
}
