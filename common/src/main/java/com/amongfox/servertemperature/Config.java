package com.amongfox.servertemperature;

import dev.architectury.injectables.annotations.ExpectPlatform;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class Config {
    private static final Values V = config();

    public static final BooleanSupplier ENABLED = V.enabled();
    public static final IntSupplier UPDATE_INTERVAL = V.updateInterval();
    public static final DoubleSupplier NOISE_TEMP_MIN = V.noiseTempMin();
    public static final DoubleSupplier NOISE_TEMP_MAX = V.noiseTempMax();
    public static final DoubleSupplier NOISE_SCALE = V.noiseScale();
    public static final DoubleSupplier NOISE_OFFSET = V.noiseOffset();
    public static final BooleanSupplier ENABLE_NETHER = V.enableNether();
    public static final BooleanSupplier ENABLE_END = V.enableEnd();
    public static final Supplier<List<? extends String>> DISABLED_DIMENSIONS = V.disabledDimensions();

    public static final BooleanSupplier MOD_NOISE_ENABLED = V.modNoiseEnabled();
    public static final BooleanSupplier MOD_TIME_ENABLED = V.modTimeEnabled();
    public static final BooleanSupplier MOD_WEATHER_ENABLED = V.modWeatherEnabled();
    public static final BooleanSupplier MOD_BLOCKS_ENABLED = V.modBlocksEnabled();
    public static final BooleanSupplier MOD_STATE_ENABLED = V.modStateEnabled();
    public static final BooleanSupplier MOD_ARMOR_ENABLED = V.modArmorEnabled();

    public static final BooleanSupplier STATIC_TEMP_ENABLED = V.staticTempEnabled();
    public static final DoubleSupplier STATIC_TEMP_VALUE = V.staticTempValue();

    public static final BooleanSupplier DAMAGE_COLD_ENABLED = V.damageColdEnabled();
    public static final BooleanSupplier DAMAGE_HEAT_ENABLED = V.damageHeatEnabled();
    public static final BooleanSupplier DAMAGE_PARTICLES_ENABLED = V.damageParticlesEnabled();

    public static final DoubleSupplier DIMENSION_NETHER = V.dimensionNether();
    public static final DoubleSupplier DIMENSION_END = V.dimensionEnd();

    public static final DoubleSupplier CLIMATE_BIOME_WEIGHT = V.climateBiomeWeight();
    public static final DoubleSupplier CLIMATE_SCALE = V.climateScale();
    public static final DoubleSupplier CLIMATE_OFFSET = V.climateOffset();
    public static final DoubleSupplier CLIMATE_SMOOTH_RATE = V.climateSmoothRate();
    public static final IntSupplier ALTITUDE_START = V.altitudeStart();
    public static final DoubleSupplier ALTITUDE_COOLING = V.altitudeCooling();

    public static final DoubleSupplier ARMOR_LEATHER_HELMET = V.armorLeatherHelmet();
    public static final DoubleSupplier ARMOR_LEATHER_CHESTPLATE = V.armorLeatherChestplate();
    public static final DoubleSupplier ARMOR_LEATHER_LEGGINGS = V.armorLeatherLeggings();
    public static final DoubleSupplier ARMOR_LEATHER_BOOTS = V.armorLeatherBoots();
    public static final DoubleSupplier ARMOR_IRON_HELMET = V.armorIronHelmet();
    public static final DoubleSupplier ARMOR_IRON_CHESTPLATE = V.armorIronChestplate();
    public static final DoubleSupplier ARMOR_IRON_LEGGINGS = V.armorIronLeggings();
    public static final DoubleSupplier ARMOR_IRON_BOOTS = V.armorIronBoots();
    public static final DoubleSupplier ARMOR_DIAMOND_HELMET = V.armorDiamondHelmet();
    public static final DoubleSupplier ARMOR_DIAMOND_CHESTPLATE = V.armorDiamondChestplate();
    public static final DoubleSupplier ARMOR_DIAMOND_LEGGINGS = V.armorDiamondLeggings();
    public static final DoubleSupplier ARMOR_DIAMOND_BOOTS = V.armorDiamondBoots();
    public static final DoubleSupplier ARMOR_GOLD_HELMET = V.armorGoldHelmet();
    public static final DoubleSupplier ARMOR_GOLD_CHESTPLATE = V.armorGoldChestplate();
    public static final DoubleSupplier ARMOR_GOLD_LEGGINGS = V.armorGoldLeggings();
    public static final DoubleSupplier ARMOR_GOLD_BOOTS = V.armorGoldBoots();
    public static final DoubleSupplier ARMOR_NETHERITE_HELMET = V.armorNetheriteHelmet();
    public static final DoubleSupplier ARMOR_NETHERITE_CHESTPLATE = V.armorNetheriteChestplate();
    public static final DoubleSupplier ARMOR_NETHERITE_LEGGINGS = V.armorNetheriteLeggings();
    public static final DoubleSupplier ARMOR_NETHERITE_BOOTS = V.armorNetheriteBoots();
    public static final DoubleSupplier ARMOR_HEAT_HELMET_BONUS = V.armorHeatHelmetBonus();
    public static final DoubleSupplier ARMOR_HEAT_BOOTS_BONUS = V.armorHeatBootsBonus();

    public static final BooleanSupplier HOUSE_ENABLED = V.houseEnabled();
    public static final DoubleSupplier HOUSE_OPTIMAL_TEMP = V.houseOptimalTemp();
    public static final DoubleSupplier HOUSE_HEAT_RATE = V.houseHeatRate();
    public static final IntSupplier HOUSE_ROOF_DISTANCE = V.houseRoofDistance();
    public static final IntSupplier HOUSE_SCAN_RADIUS = V.houseScanRadius();
    public static final IntSupplier HOUSE_SCAN_HEIGHT = V.houseScanHeight();
    public static final DoubleSupplier HOUSE_HEAT_FURNACE = V.houseHeatFurnace();
    public static final DoubleSupplier HOUSE_HEAT_CAMPFIRE = V.houseHeatCampfire();
    public static final DoubleSupplier HOUSE_HEAT_SOUL_CAMPFIRE = V.houseHeatSoulCampfire();
    public static final DoubleSupplier HOUSE_HEAT_LAVA = V.houseHeatLava();
    public static final DoubleSupplier HOUSE_HEAT_MAGMA = V.houseHeatMagma();

    public static final DoubleSupplier TIME_DAY = V.timeDay();
    public static final DoubleSupplier TIME_NOON = V.timeNoon();
    public static final DoubleSupplier TIME_NIGHT = V.timeNight();
    public static final DoubleSupplier TIME_MIDNIGHT = V.timeMidnight();

    public static final DoubleSupplier WEATHER_RAIN = V.weatherRain();
    public static final DoubleSupplier WEATHER_SNOW = V.weatherSnow();
    public static final DoubleSupplier WEATHER_THUNDER = V.weatherThunder();

    public static final IntSupplier BLOCK_SCAN_RADIUS = V.blockScanRadius();
    public static final DoubleSupplier HOT_CAMPFIRE = V.hotCampfire();
    public static final DoubleSupplier HOT_SOUL_CAMPFIRE = V.hotSoulCampfire();
    public static final DoubleSupplier HOT_FIRE = V.hotFire();
    public static final DoubleSupplier HOT_SOUL_FIRE = V.hotSoulFire();
    public static final DoubleSupplier HOT_LAVA = V.hotLava();
    public static final DoubleSupplier HOT_MAGMA = V.hotMagma();
    public static final DoubleSupplier HOT_TORCH = V.hotTorch();
    public static final DoubleSupplier HOT_SOUL_TORCH = V.hotSoulTorch();
    public static final DoubleSupplier HOT_LANTERN = V.hotLantern();
    public static final DoubleSupplier HOT_SOUL_LANTERN = V.hotSoulLantern();
    public static final DoubleSupplier HOT_GLOWSTONE = V.hotGlowstone();
    public static final DoubleSupplier HOT_JACK_O_LANTERN = V.hotJackOLantern();
    public static final DoubleSupplier COLD_ICE = V.coldIce();
    public static final DoubleSupplier COLD_PACKED_ICE = V.coldPackedIce();
    public static final DoubleSupplier COLD_BLUE_ICE = V.coldBlueIce();

    public static final DoubleSupplier INSIDE_WATER = V.insideWater();
    public static final DoubleSupplier INSIDE_POWDER_SNOW = V.insidePowderSnow();
    public static final Supplier<List<? extends String>> MAX_INSIDE_BLOCKS = V.maxInsideBlocks();

    public static final DoubleSupplier TOP_MAGMA = V.topMagma();

    private Config() {
    }

    @ExpectPlatform
    public static Values config() {
        throw new AssertionError("Platform implementation expected");
    }

    @ExpectPlatform
    public static void reload() {
        throw new AssertionError("Platform implementation expected");
    }

    public interface Values {
        BooleanSupplier enabled();
        IntSupplier updateInterval();
        DoubleSupplier noiseTempMin();
        DoubleSupplier noiseTempMax();
        DoubleSupplier noiseScale();
        DoubleSupplier noiseOffset();
        BooleanSupplier enableNether();
        BooleanSupplier enableEnd();
        Supplier<List<? extends String>> disabledDimensions();

        BooleanSupplier modNoiseEnabled();
        BooleanSupplier modTimeEnabled();
        BooleanSupplier modWeatherEnabled();
        BooleanSupplier modBlocksEnabled();
        BooleanSupplier modStateEnabled();
        BooleanSupplier modArmorEnabled();

        BooleanSupplier staticTempEnabled();
        DoubleSupplier staticTempValue();

        BooleanSupplier damageColdEnabled();
        BooleanSupplier damageHeatEnabled();
        BooleanSupplier damageParticlesEnabled();

        DoubleSupplier dimensionNether();
        DoubleSupplier dimensionEnd();

        DoubleSupplier climateBiomeWeight();
        DoubleSupplier climateScale();
        DoubleSupplier climateOffset();
        DoubleSupplier climateSmoothRate();
        IntSupplier altitudeStart();
        DoubleSupplier altitudeCooling();

        DoubleSupplier armorLeatherHelmet();
        DoubleSupplier armorLeatherChestplate();
        DoubleSupplier armorLeatherLeggings();
        DoubleSupplier armorLeatherBoots();
        DoubleSupplier armorIronHelmet();
        DoubleSupplier armorIronChestplate();
        DoubleSupplier armorIronLeggings();
        DoubleSupplier armorIronBoots();
        DoubleSupplier armorDiamondHelmet();
        DoubleSupplier armorDiamondChestplate();
        DoubleSupplier armorDiamondLeggings();
        DoubleSupplier armorDiamondBoots();
        DoubleSupplier armorGoldHelmet();
        DoubleSupplier armorGoldChestplate();
        DoubleSupplier armorGoldLeggings();
        DoubleSupplier armorGoldBoots();
        DoubleSupplier armorNetheriteHelmet();
        DoubleSupplier armorNetheriteChestplate();
        DoubleSupplier armorNetheriteLeggings();
        DoubleSupplier armorNetheriteBoots();
        DoubleSupplier armorHeatHelmetBonus();
        DoubleSupplier armorHeatBootsBonus();

        BooleanSupplier houseEnabled();
        DoubleSupplier houseOptimalTemp();
        DoubleSupplier houseHeatRate();
        IntSupplier houseRoofDistance();
        IntSupplier houseScanRadius();
        IntSupplier houseScanHeight();
        DoubleSupplier houseHeatFurnace();
        DoubleSupplier houseHeatCampfire();
        DoubleSupplier houseHeatSoulCampfire();
        DoubleSupplier houseHeatLava();
        DoubleSupplier houseHeatMagma();

        DoubleSupplier timeDay();
        DoubleSupplier timeNoon();
        DoubleSupplier timeNight();
        DoubleSupplier timeMidnight();

        DoubleSupplier weatherRain();
        DoubleSupplier weatherSnow();
        DoubleSupplier weatherThunder();

        IntSupplier blockScanRadius();
        DoubleSupplier hotCampfire();
        DoubleSupplier hotSoulCampfire();
        DoubleSupplier hotFire();
        DoubleSupplier hotSoulFire();
        DoubleSupplier hotLava();
        DoubleSupplier hotMagma();
        DoubleSupplier hotTorch();
        DoubleSupplier hotSoulTorch();
        DoubleSupplier hotLantern();
        DoubleSupplier hotSoulLantern();
        DoubleSupplier hotGlowstone();
        DoubleSupplier hotJackOLantern();
        DoubleSupplier coldIce();
        DoubleSupplier coldPackedIce();
        DoubleSupplier coldBlueIce();

        DoubleSupplier insideWater();
        DoubleSupplier insidePowderSnow();
        Supplier<List<? extends String>> maxInsideBlocks();

        DoubleSupplier topMagma();
    }
}
