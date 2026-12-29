package me.matsubara.roulette.model.stand.data;

import lombok.Getter;
import me.matsubara.roulette.util.Reflection;
import org.bukkit.inventory.EquipmentSlot;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.util.Objects;

@Getter
public enum ItemSlot {
    MAINHAND(EquipmentSlot.HAND, "main-hand"),
    OFFHAND(EquipmentSlot.OFF_HAND, "off-hand"),
    FEET(EquipmentSlot.FEET, "boots"),
    LEGS(EquipmentSlot.LEGS, "leggings"),
    CHEST(EquipmentSlot.CHEST, "chestplate"),
    HEAD(EquipmentSlot.HEAD, "helmet");

    private final EquipmentSlot slot;
    private final String path;
    private final Object nmsObject;

    ItemSlot(EquipmentSlot slot, String path) {
        this.slot = slot;
        this.path = path;
        this.nmsObject = toNMS(slot);
    }

    private static Object toNMS(EquipmentSlot slot) {
        // CraftBukkit classes aren't obfuscated, so this works on every server.
        try {
            Class<?> craftSlot = Reflection.getCraftClass(null, "CraftEquipmentSlot");
            Class<?> nmsSlot = Reflection.getNMSClass("world.entity", "EquipmentSlot", "EnumItemSlot");

            MethodHandle getNMS = Reflection.getMethod(craftSlot, "getNMS", MethodType.methodType(nmsSlot, EquipmentSlot.class), true, true);
            return Objects.requireNonNull(getNMS).invoke(slot);
        } catch (Throwable throwable) {
            throw new IllegalStateException("Can't convert the equipment slot " + slot + "!", throwable);
        }
    }
}