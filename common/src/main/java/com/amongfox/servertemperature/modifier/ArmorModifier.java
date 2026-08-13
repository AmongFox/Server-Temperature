package com.amongfox.servertemperature.modifier;

import com.amongfox.servertemperature.Config;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ArmorModifier implements TemperatureModifier {
    @Override
    public String name() {
        return "Защита";
    }

    @Override
    public float apply(TempContext context, float current) {
        return current;
    }

    public static float coldProtection(ServerPlayer player) {
        if (!Config.MOD_ARMOR_ENABLED.getAsBoolean()) {
            return 0.0f;
        }
        float protection = 0.0f;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (!slot.isArmor()) {
                continue;
            }
            protection += pieceValue(player.getItemBySlot(slot).getItem());
        }
        return protection;
    }

    public static float heatProtection(ServerPlayer player) {
        if (!Config.MOD_ARMOR_ENABLED.getAsBoolean()) {
            return 0.0f;
        }
        float protection = 0.0f;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (!slot.isArmor()) {
                continue;
            }
            Item item = player.getItemBySlot(slot).getItem();
            if (isHelmet(item)) {
                protection += pieceValue(item) + (float) Config.ARMOR_HEAT_HELMET_BONUS.getAsDouble();
            } else if (isBoots(item)) {
                protection += pieceValue(item) + (float) Config.ARMOR_HEAT_BOOTS_BONUS.getAsDouble();
            }
        }
        return protection;
    }

    private static boolean isHelmet(Item item) {
        return item == Items.LEATHER_HELMET || item == Items.IRON_HELMET || item == Items.DIAMOND_HELMET
                || item == Items.GOLDEN_HELMET || item == Items.NETHERITE_HELMET;
    }

    private static boolean isBoots(Item item) {
        return item == Items.LEATHER_BOOTS || item == Items.IRON_BOOTS || item == Items.DIAMOND_BOOTS
                || item == Items.GOLDEN_BOOTS || item == Items.NETHERITE_BOOTS;
    }

    private static float pieceValue(Item item) {
        if (item == Items.LEATHER_HELMET) {
            return (float) Config.ARMOR_LEATHER_HELMET.getAsDouble();
        }
        if (item == Items.LEATHER_CHESTPLATE) {
            return (float) Config.ARMOR_LEATHER_CHESTPLATE.getAsDouble();
        }
        if (item == Items.LEATHER_LEGGINGS) {
            return (float) Config.ARMOR_LEATHER_LEGGINGS.getAsDouble();
        }
        if (item == Items.LEATHER_BOOTS) {
            return (float) Config.ARMOR_LEATHER_BOOTS.getAsDouble();
        }
        if (item == Items.IRON_HELMET) {
            return (float) Config.ARMOR_IRON_HELMET.getAsDouble();
        }
        if (item == Items.IRON_CHESTPLATE) {
            return (float) Config.ARMOR_IRON_CHESTPLATE.getAsDouble();
        }
        if (item == Items.IRON_LEGGINGS) {
            return (float) Config.ARMOR_IRON_LEGGINGS.getAsDouble();
        }
        if (item == Items.IRON_BOOTS) {
            return (float) Config.ARMOR_IRON_BOOTS.getAsDouble();
        }
        if (item == Items.DIAMOND_HELMET) {
            return (float) Config.ARMOR_DIAMOND_HELMET.getAsDouble();
        }
        if (item == Items.DIAMOND_CHESTPLATE) {
            return (float) Config.ARMOR_DIAMOND_CHESTPLATE.getAsDouble();
        }
        if (item == Items.DIAMOND_LEGGINGS) {
            return (float) Config.ARMOR_DIAMOND_LEGGINGS.getAsDouble();
        }
        if (item == Items.DIAMOND_BOOTS) {
            return (float) Config.ARMOR_DIAMOND_BOOTS.getAsDouble();
        }
        if (item == Items.GOLDEN_HELMET) {
            return (float) Config.ARMOR_GOLD_HELMET.getAsDouble();
        }
        if (item == Items.GOLDEN_CHESTPLATE) {
            return (float) Config.ARMOR_GOLD_CHESTPLATE.getAsDouble();
        }
        if (item == Items.GOLDEN_LEGGINGS) {
            return (float) Config.ARMOR_GOLD_LEGGINGS.getAsDouble();
        }
        if (item == Items.GOLDEN_BOOTS) {
            return (float) Config.ARMOR_GOLD_BOOTS.getAsDouble();
        }
        if (item == Items.NETHERITE_HELMET) {
            return (float) Config.ARMOR_NETHERITE_HELMET.getAsDouble();
        }
        if (item == Items.NETHERITE_CHESTPLATE) {
            return (float) Config.ARMOR_NETHERITE_CHESTPLATE.getAsDouble();
        }
        if (item == Items.NETHERITE_LEGGINGS) {
            return (float) Config.ARMOR_NETHERITE_LEGGINGS.getAsDouble();
        }
        if (item == Items.NETHERITE_BOOTS) {
            return (float) Config.ARMOR_NETHERITE_BOOTS.getAsDouble();
        }
        return 0.0f;
    }
}
