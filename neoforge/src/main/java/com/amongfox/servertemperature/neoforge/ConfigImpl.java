package com.amongfox.servertemperature.neoforge;

import java.io.BufferedReader;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import org.slf4j.Logger;

import com.amongfox.servertemperature.Config;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.toml.TomlParser;
import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigImpl {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CONFIG_FILE_NAME = "servertemperature-common.toml";

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Главный переключатель системы температуры.")
            .define("включено", true);

    public static final ModConfigSpec.IntValue UPDATE_INTERVAL = BUILDER
            .comment("Единый период (в тиках) для пересчёта температуры, обновления боссбара и плавного перехода климата. 20 тиков = 1 секунда.")
            .defineInRange("периодПересчётаТики", 20, 1, 1200);

    public static final ModConfigSpec.DoubleValue NOISE_TEMP_MIN = BUILDER
            .comment("Нижний предел шума температуры мира (климатический параметр Overworld).")
            .defineInRange("шумМин", -0.5, -2.0, 2.0);

    public static final ModConfigSpec.DoubleValue NOISE_TEMP_MAX = BUILDER
            .comment("Верхний предел шума температуры мира (климатический параметр Overworld).")
            .defineInRange("шумМакс", 1.0, -2.0, 2.0);

    public static final ModConfigSpec.DoubleValue NOISE_SCALE = BUILDER
            .comment("Температура = шум * масштаб + сдвиг.\n"
                    + "По умолчанию: шумМин (-0.5) = -25°C, шумМакс (1.0) = 98°C.")
            .defineInRange("шумМасштаб", 82.0, 0.0, 200.0);

    public static final ModConfigSpec.DoubleValue NOISE_OFFSET = BUILDER
            .comment("Добавляется к температуре из шума.")
            .defineInRange("шумСдвиг", 15.7, -200.0, 200.0);

    public static final ModConfigSpec.BooleanValue ENABLE_NETHER = BUILDER
            .comment("Включать ли температуру в Незере.")
            .define("включитьНезер", true);

    public static final ModConfigSpec.BooleanValue ENABLE_END = BUILDER
            .comment("Включать ли температуру в Энд-крае.")
            .define("включитьЭнд", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_DIMENSIONS = BUILDER
            .comment("Измерения (ресурс-локации), где температура отключена, например \"minecraft:the_nether\".")
            .defineListAllowEmpty("отключённыеИзмерения", List.of(), () -> "", ConfigImpl::validateDimension);

    public static final ModConfigSpec.BooleanValue MOD_NOISE_ENABLED;
    public static final ModConfigSpec.BooleanValue MOD_TIME_ENABLED;
    public static final ModConfigSpec.BooleanValue MOD_WEATHER_ENABLED;
    public static final ModConfigSpec.BooleanValue MOD_BLOCKS_ENABLED;
    public static final ModConfigSpec.BooleanValue MOD_STATE_ENABLED;
    public static final ModConfigSpec.BooleanValue MOD_ARMOR_ENABLED;

    public static final ModConfigSpec.BooleanValue STATIC_TEMP_ENABLED;
    public static final ModConfigSpec.DoubleValue STATIC_TEMP_VALUE;

    public static final ModConfigSpec.BooleanValue DAMAGE_COLD_ENABLED;
    public static final ModConfigSpec.BooleanValue DAMAGE_HEAT_ENABLED;
    public static final ModConfigSpec.BooleanValue DAMAGE_PARTICLES_ENABLED;

    public static final ModConfigSpec.DoubleValue DIMENSION_NETHER;
    public static final ModConfigSpec.DoubleValue DIMENSION_END;

    public static final ModConfigSpec.DoubleValue CLIMATE_BIOME_WEIGHT;
    public static final ModConfigSpec.DoubleValue CLIMATE_SCALE;
    public static final ModConfigSpec.DoubleValue CLIMATE_OFFSET;
    public static final ModConfigSpec.DoubleValue CLIMATE_SMOOTH_RATE;
    public static final ModConfigSpec.IntValue ALTITUDE_START;
    public static final ModConfigSpec.DoubleValue ALTITUDE_COOLING;

    public static final ModConfigSpec.DoubleValue ARMOR_LEATHER_HELMET;
    public static final ModConfigSpec.DoubleValue ARMOR_LEATHER_CHESTPLATE;
    public static final ModConfigSpec.DoubleValue ARMOR_LEATHER_LEGGINGS;
    public static final ModConfigSpec.DoubleValue ARMOR_LEATHER_BOOTS;
    public static final ModConfigSpec.DoubleValue ARMOR_IRON_HELMET;
    public static final ModConfigSpec.DoubleValue ARMOR_IRON_CHESTPLATE;
    public static final ModConfigSpec.DoubleValue ARMOR_IRON_LEGGINGS;
    public static final ModConfigSpec.DoubleValue ARMOR_IRON_BOOTS;
    public static final ModConfigSpec.DoubleValue ARMOR_DIAMOND_HELMET;
    public static final ModConfigSpec.DoubleValue ARMOR_DIAMOND_CHESTPLATE;
    public static final ModConfigSpec.DoubleValue ARMOR_DIAMOND_LEGGINGS;
    public static final ModConfigSpec.DoubleValue ARMOR_DIAMOND_BOOTS;
    public static final ModConfigSpec.DoubleValue ARMOR_GOLD_HELMET;
    public static final ModConfigSpec.DoubleValue ARMOR_GOLD_CHESTPLATE;
    public static final ModConfigSpec.DoubleValue ARMOR_GOLD_LEGGINGS;
    public static final ModConfigSpec.DoubleValue ARMOR_GOLD_BOOTS;
    public static final ModConfigSpec.DoubleValue ARMOR_NETHERITE_HELMET;
    public static final ModConfigSpec.DoubleValue ARMOR_NETHERITE_CHESTPLATE;
    public static final ModConfigSpec.DoubleValue ARMOR_NETHERITE_LEGGINGS;
    public static final ModConfigSpec.DoubleValue ARMOR_NETHERITE_BOOTS;
    public static final ModConfigSpec.DoubleValue ARMOR_HEAT_HELMET_BONUS;
    public static final ModConfigSpec.DoubleValue ARMOR_HEAT_BOOTS_BONUS;

    public static final ModConfigSpec.BooleanValue HOUSE_ENABLED;
    public static final ModConfigSpec.DoubleValue HOUSE_OPTIMAL_TEMP;
    public static final ModConfigSpec.DoubleValue HOUSE_HEAT_RATE;
    public static final ModConfigSpec.IntValue HOUSE_ROOF_DISTANCE;
    public static final ModConfigSpec.IntValue HOUSE_SCAN_RADIUS;
    public static final ModConfigSpec.IntValue HOUSE_SCAN_HEIGHT;
    public static final ModConfigSpec.DoubleValue HOUSE_HEAT_FURNACE;
    public static final ModConfigSpec.DoubleValue HOUSE_HEAT_CAMPFIRE;
    public static final ModConfigSpec.DoubleValue HOUSE_HEAT_SOUL_CAMPFIRE;
    public static final ModConfigSpec.DoubleValue HOUSE_HEAT_LAVA;
    public static final ModConfigSpec.DoubleValue HOUSE_HEAT_MAGMA;

    public static final ModConfigSpec.DoubleValue TIME_DAY;
    public static final ModConfigSpec.DoubleValue TIME_NOON;
    public static final ModConfigSpec.DoubleValue TIME_NIGHT;
    public static final ModConfigSpec.DoubleValue TIME_MIDNIGHT;

    public static final ModConfigSpec.DoubleValue WEATHER_RAIN;
    public static final ModConfigSpec.DoubleValue WEATHER_SNOW;
    public static final ModConfigSpec.DoubleValue WEATHER_THUNDER;

    public static final ModConfigSpec.IntValue BLOCK_SCAN_RADIUS;
    public static final ModConfigSpec.DoubleValue HOT_CAMPFIRE;
    public static final ModConfigSpec.DoubleValue HOT_SOUL_CAMPFIRE;
    public static final ModConfigSpec.DoubleValue HOT_FIRE;
    public static final ModConfigSpec.DoubleValue HOT_SOUL_FIRE;
    public static final ModConfigSpec.DoubleValue HOT_LAVA;
    public static final ModConfigSpec.DoubleValue HOT_MAGMA;
    public static final ModConfigSpec.DoubleValue HOT_TORCH;
    public static final ModConfigSpec.DoubleValue HOT_SOUL_TORCH;
    public static final ModConfigSpec.DoubleValue HOT_LANTERN;
    public static final ModConfigSpec.DoubleValue HOT_SOUL_LANTERN;
    public static final ModConfigSpec.DoubleValue HOT_GLOWSTONE;
    public static final ModConfigSpec.DoubleValue HOT_JACK_O_LANTERN;
    public static final ModConfigSpec.DoubleValue COLD_ICE;
    public static final ModConfigSpec.DoubleValue COLD_PACKED_ICE;
    public static final ModConfigSpec.DoubleValue COLD_BLUE_ICE;

    public static final ModConfigSpec.DoubleValue INSIDE_WATER;
    public static final ModConfigSpec.DoubleValue INSIDE_POWDER_SNOW;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MAX_INSIDE_BLOCKS;

    public static final ModConfigSpec.DoubleValue TOP_MAGMA;

    static {
        BUILDER.push("модификаторы");
        MOD_NOISE_ENABLED = BUILDER
                .comment("Включать ли модификатор климата (шум/биом).")
                .define("климат", true);
        MOD_TIME_ENABLED = BUILDER
                .comment("Включать ли модификатор времени суток.")
                .define("времяСуток", true);
        MOD_WEATHER_ENABLED = BUILDER
                .comment("Включать ли модификатор погоды.")
                .define("погода", true);
        MOD_BLOCKS_ENABLED = BUILDER
                .comment("Включать ли модификатор блоков (горячие/холодные вокруг игрока).")
                .define("блоки", true);
        MOD_STATE_ENABLED = BUILDER
                .comment("Включать ли модификатор состояния (в чём/на чём стоит игрок).")
                .define("состояние", true);
        MOD_ARMOR_ENABLED = BUILDER
                .comment("Включать ли защиту от температуры брони.")
                .define("броня", true);
        BUILDER.pop();

        BUILDER.push("статическаяТемпература");
        STATIC_TEMP_ENABLED = BUILDER
                .comment("Использовать статическую температуру вместо климата.\n"
                        + "На неё также влияют остальные модификаторы (время суток, погода, блоки и т.д.).")
                .define("включена", false);
        STATIC_TEMP_VALUE = BUILDER
                .comment("Значение статической температуры, если она включена.")
                .defineInRange("температура", 28.0, -100.0, 100.0);
        BUILDER.pop();

        BUILDER.push("урон");
        DAMAGE_COLD_ENABLED = BUILDER
                .comment("Наносить ли урон от холода.")
                .define("уронОтХолода", true);
        DAMAGE_HEAT_ENABLED = BUILDER
                .comment("Наносить ли урон от жары.")
                .define("уронОтЖары", true);
        DAMAGE_PARTICLES_ENABLED = BUILDER
                .comment("Показывать ли частицы (lava/poof) при уроне от температуры.")
                .define("частицыУрона", true);
        BUILDER.pop();

        BUILDER.push("измерения");
        DIMENSION_NETHER = BUILDER
                .comment("Базовая температура в Незере. Модификаторы шума, времени суток и погоды там не действуют.")
                .defineInRange("незер", 40.0, -100.0, 100.0);
        DIMENSION_END = BUILDER
                .comment("Базовая температура в Энд-крае. Модификаторы шума, времени суток и погоды там не действуют.")
                .defineInRange("энд", 0.7, -100.0, 100.0);
        BUILDER.pop();

        BUILDER.push("климат");
        CLIMATE_BIOME_WEIGHT = BUILDER
                .comment("Вес ванильной биомной температуры (с учётом высоты) при смешивании с шумом.\n"
                        + "0 = только шум, 1 = только биом (точное совпадение со снегом ванили).")
                .defineInRange("весБиома", 0.7, 0.0, 1.0);
        CLIMATE_SCALE = BUILDER
                .comment("Биомная температура -> градусы: T = биом * масштаб + сдвиг.\n"
                        + "По умолчанию снежная линия (0.15) = 0°C, равнины (0.8) = 28°C.")
                .defineInRange("масштаб", 43.0, -200.0, 200.0);
        CLIMATE_OFFSET = BUILDER
                .comment("Сдвиг биомной температуры (см. масштаб).")
                .defineInRange("сдвиг", -6.5, -200.0, 200.0);
        CLIMATE_SMOOTH_RATE = BUILDER
                .comment("Плавный переход температуры ТОЛЬКО для климата: градусов за 20 тиков,\n"
                        + "когда игрок переходит из одного климата в другой (например, с гор в пустыню).\n"
                        + "0 = мгновенно (сглаживание выключено).")
                .defineInRange("сглаживаниеГрадусЗа20Тик", 5.0, 0.0, 100.0);
        BUILDER.push("высота");
        ALTITUDE_START = BUILDER
                .comment("Y, начиная с которой температура биома снижается с высотой (как в ванили Biome.getTemperature).")
                .defineInRange("старт", 80, -64, 1024);
        ALTITUDE_COOLING = BUILDER
                .comment("Охлаждение в биомных единицах на каждый блок выше старта (ваниль: 0.00125).\n"
                        + "Тайга (0.25) достигает снежной линии на y=160, grove (0.3) на y=200.")
                .defineInRange("охлаждениеНаБлок", 0.00125, 0.0, 1.0);
        BUILDER.pop();
        BUILDER.pop();

        BUILDER.push("броня");
        ARMOR_LEATHER_HELMET = BUILDER
                .comment("Кожаный шлем: защита от холода и жары в градусах.\n"
                        + "Шлемы и ботинки защищают и от холода, и от жары; нагрудники и штаны - только от холода.\n"
                        + "Например, защита 20 убирает эффекты холода до -20°C (пороги сдвигаются на -20).")
                .defineInRange("кожаныйШлем", 2.0, 0.0, 100.0);
        ARMOR_LEATHER_CHESTPLATE = BUILDER
                .comment("Кожаный нагрудник: защита от холода в градусах.")
                .defineInRange("кожаныйНагрудник", 10.0, 0.0, 100.0);
        ARMOR_LEATHER_LEGGINGS = BUILDER
                .comment("Кожаные штаны: защита от холода в градусах.")
                .defineInRange("кожаныеШтаны", 5.0, 0.0, 100.0);
        ARMOR_LEATHER_BOOTS = BUILDER
                .comment("Кожаные ботинки: защита от холода и жары в градусах.")
                .defineInRange("кожаныеБотинки", 3.0, 0.0, 100.0);
        ARMOR_IRON_HELMET = BUILDER
                .comment("Железный шлем: защита от холода и жары в градусах.")
                .defineInRange("железныйШлем", 1.0, 0.0, 100.0);
        ARMOR_IRON_CHESTPLATE = BUILDER
                .comment("Железный нагрудник: защита от холода в градусах.")
                .defineInRange("железныйНагрудник", 3.0, 0.0, 100.0);
        ARMOR_IRON_LEGGINGS = BUILDER
                .comment("Железные штаны: защита от холода в градусах.")
                .defineInRange("железныеШтаны", 2.0, 0.0, 100.0);
        ARMOR_IRON_BOOTS = BUILDER
                .comment("Железные ботинки: защита от холода и жары в градусах.")
                .defineInRange("железныеБотинки", 1.0, 0.0, 100.0);
        ARMOR_DIAMOND_HELMET = BUILDER
                .comment("Алмазный шлем: защита от холода и жары в градусах.")
                .defineInRange("алмазныйШлем", 1.0, 0.0, 100.0);
        ARMOR_DIAMOND_CHESTPLATE = BUILDER
                .comment("Алмазный нагрудник: защита от холода в градусах.")
                .defineInRange("алмазныйНагрудник", 3.0, 0.0, 100.0);
        ARMOR_DIAMOND_LEGGINGS = BUILDER
                .comment("Алмазные штаны: защита от холода в градусах.")
                .defineInRange("алмазныеШтаны", 2.0, 0.0, 100.0);
        ARMOR_DIAMOND_BOOTS = BUILDER
                .comment("Алмазные ботинки: защита от холода и жары в градусах.")
                .defineInRange("алмазныеБотинки", 1.0, 0.0, 100.0);
        ARMOR_GOLD_HELMET = BUILDER
                .comment("Золотой шлем: защита от холода и жары в градусах.")
                .defineInRange("золотойШлем", 1.0, 0.0, 100.0);
        ARMOR_GOLD_CHESTPLATE = BUILDER
                .comment("Золотой нагрудник: защита от холода в градусах.")
                .defineInRange("золотойНагрудник", 3.0, 0.0, 100.0);
        ARMOR_GOLD_LEGGINGS = BUILDER
                .comment("Золотые штаны: защита от холода в градусах.")
                .defineInRange("золотыеШтаны", 2.0, 0.0, 100.0);
        ARMOR_GOLD_BOOTS = BUILDER
                .comment("Золотые ботинки: защита от холода и жары в градусах.")
                .defineInRange("золотыеБотинки", 1.0, 0.0, 100.0);
        ARMOR_NETHERITE_HELMET = BUILDER
                .comment("Незеритовый шлем: защита от холода и жары в градусах.")
                .defineInRange("незеритовыйШлем", 1.0, 0.0, 100.0);
        ARMOR_NETHERITE_CHESTPLATE = BUILDER
                .comment("Незеритовый нагрудник: защита от холода в градусах.")
                .defineInRange("незеритовыйНагрудник", 3.0, 0.0, 100.0);
        ARMOR_NETHERITE_LEGGINGS = BUILDER
                .comment("Незеритовые штаны: защита от холода в градусах.")
                .defineInRange("незеритовыеШтаны", 2.0, 0.0, 100.0);
        ARMOR_NETHERITE_BOOTS = BUILDER
                .comment("Незеритовые ботинки: защита от холода и жары в градусах (как у алмаза).")
                .defineInRange("незеритовыеБотинки", 1.0, 0.0, 100.0);
        ARMOR_HEAT_HELMET_BONUS = BUILDER
                .comment("Дополнительная защита от жары для всех шлемов (прибавляется к значению шлема).")
                .defineInRange("бонусЖарыШлем", 3.0, 0.0, 100.0);
        ARMOR_HEAT_BOOTS_BONUS = BUILDER
                .comment("Дополнительная защита от жары для всех ботинок (прибавляется к значению ботинок).")
                .defineInRange("бонусЖарыБотинки", 2.0, 0.0, 100.0);
        BUILDER.pop();

        BUILDER.push("дом");
        HOUSE_ENABLED = BUILDER
                .comment("Нормализация температуры под крышей (укрытие).\n"
                        + "Если игрок под крышей, температура плавно идёт к оптимальной.\n"
                        + "Обогреватели (печка, костёр и т.д.) ускоряют этот процесс (множитель 1+мощность).")
                .define("включено", true);
        HOUSE_OPTIMAL_TEMP = BUILDER
                .comment("Оптимальная температура под крышей. К ней стремится температура.")
                .defineInRange("оптимальнаяТемпература", 28.0, -100.0, 100.0);
        HOUSE_HEAT_RATE = BUILDER
                .comment("Базовая скорость нагрева/нормализации: градусов за 20 тиков, пока температура не достигнет оптимальной.\n"
                        + "0 = мгновенно (скачок к оптимальной).")
                .defineInRange("скоростьНагреваГрадусЗа20Тик", 2.0, 0.0, 100.0);
        HOUSE_ROOF_DISTANCE = BUILDER
                .comment("Максимальная высота крыши (в блоках) над игроком, чтобы считаться под крышей.\n"
                        + "Стены не требуются — защищает любое пространство под крышей, размер дома не важен.")
                .defineInRange("максимумВысотаКрыши", 20, 1, 128);
        HOUSE_SCAN_RADIUS = BUILDER
                .comment("Сторона квадрата сканирования обогревателей вокруг игрока (в блоках).")
                .defineInRange("радиусСканаТепла", 6, 1, 16);
        HOUSE_SCAN_HEIGHT = BUILDER
                .comment("Высота сканирования обогревателей вокруг игрока (в блоках, вверх/вниз).")
                .defineInRange("высотаСканаТепла", 3, 1, 16);
        HOUSE_HEAT_FURNACE = BUILDER
                .comment("Мощность зажжённой печки (коптильни/плавильни): ускоряет нагрев под крышей. 0 = не учитывать.")
                .defineInRange("нагревПечки", 1.0, 0.0, 100.0);
        HOUSE_HEAT_CAMPFIRE = BUILDER
                .comment("Мощность зажжённого костра: ускоряет нагрев под крышей.")
                .defineInRange("нагревКостёр", 2.0, 0.0, 100.0);
        HOUSE_HEAT_SOUL_CAMPFIRE = BUILDER
                .comment("Мощность зажжённого костра душ: ускоряет нагрев под крышей.")
                .defineInRange("нагревКостёрДуш", 1.0, 0.0, 100.0);
        HOUSE_HEAT_LAVA = BUILDER
                .comment("Мощность лавы: ускоряет нагрев под крышей.")
                .defineInRange("нагревЛава", 2.0, 0.0, 100.0);
        HOUSE_HEAT_MAGMA = BUILDER
                .comment("Мощность магмы: ускоряет нагрев под крышей.")
                .defineInRange("нагревМагма", 1.0, 0.0, 100.0);
        BUILDER.pop();

        BUILDER.push("времяСуток");
        TIME_DAY = BUILDER
                .comment("День (тики 1000). Добавляется к температуре из шума.")
                .defineInRange("день", 2.0, -100.0, 100.0);
        TIME_NOON = BUILDER
                .comment("Полдень (тики 6000). Добавляется к температуре из шума.")
                .defineInRange("полдень", 5.0, -100.0, 100.0);
        TIME_NIGHT = BUILDER
                .comment("Ночь (тики 13000). Добавляется к температуре из шума.")
                .defineInRange("ночь", -10.0, -100.0, 100.0);
        TIME_MIDNIGHT = BUILDER
                .comment("Полночь (тики 18000). Добавляется к температуре из шума.")
                .defineInRange("полночь", -15.0, -100.0, 100.0);
        BUILDER.pop();

        BUILDER.push("погода");
        WEATHER_RAIN = BUILDER
                .comment("Идёт дождь. Добавляется к температуре из шума.")
                .defineInRange("дождь", -8.0, -200.0, 200.0);
        WEATHER_SNOW = BUILDER
                .comment("Идёт снег. Добавляется к температуре из шума (снежные биомы и высота).")
                .defineInRange("снег", -12.0, -200.0, 200.0);
        WEATHER_THUNDER = BUILDER
                .comment("Идёт гроза. Добавляется к температуре из шума (заменяет дождь/снег).")
                .defineInRange("гроза", -12.0, -200.0, 200.0);
        BUILDER.pop();

        BUILDER.push("блоки");
        BLOCK_SCAN_RADIUS = BUILDER
                .comment("Радиус сканирования блоков вокруг игрока (в блоках).")
                .defineInRange("радиусСкана", 3, 0, 16);

        BUILDER.push("горячиеБлоки");
        HOT_CAMPFIRE = BUILDER.comment("Костёр.").defineInRange("костёр", 25.0, 0.0, 200.0);
        HOT_SOUL_CAMPFIRE = BUILDER.comment("Костёр душ.").defineInRange("костёрДуш", 25.0, 0.0, 200.0);
        HOT_FIRE = BUILDER.comment("Огонь.").defineInRange("огонь", 25.0, 0.0, 200.0);
        HOT_SOUL_FIRE = BUILDER.comment("Огонь душ.").defineInRange("огоньДуш", 25.0, 0.0, 200.0);
        HOT_LAVA = BUILDER.comment("Лава.").defineInRange("лава", 30.0, 0.0, 200.0);
        HOT_MAGMA = BUILDER.comment("Магма.").defineInRange("магма", 20.0, 0.0, 200.0);
        HOT_TORCH = BUILDER.comment("Факел.").defineInRange("факел", 3.0, 0.0, 200.0);
        HOT_SOUL_TORCH = BUILDER.comment("Факел душ.").defineInRange("факелДуш", 3.0, 0.0, 200.0);
        HOT_LANTERN = BUILDER.comment("Фонарь.").defineInRange("фонарь", 3.0, 0.0, 200.0);
        HOT_SOUL_LANTERN = BUILDER.comment("Фонарь душ.").defineInRange("фонарьДуш", 3.0, 0.0, 200.0);
        HOT_GLOWSTONE = BUILDER.comment("Светокамень.").defineInRange("светокамень", 3.0, 0.0, 200.0);
        HOT_JACK_O_LANTERN = BUILDER.comment("Светильник-тыква.").defineInRange("светильникТыква", 3.0, 0.0, 200.0);
        BUILDER.pop();

        BUILDER.push("холодныеБлоки");
        COLD_ICE = BUILDER.comment("Лёд.").defineInRange("лёд", -4.0, -200.0, 0.0);
        COLD_PACKED_ICE = BUILDER.comment("Плотный лёд.").defineInRange("плотныйЛёд", -6.0, -200.0, 0.0);
        COLD_BLUE_ICE = BUILDER.comment("Синий лёд.").defineInRange("синийЛёд", -8.0, -200.0, 0.0);
        BUILDER.pop();

        BUILDER.push("блокВнутри");
        INSIDE_WATER = BUILDER
                .comment("Игрок находится внутри воды.")
                .defineInRange("вода", -8.0, -200.0, 200.0);
        INSIDE_POWDER_SNOW = BUILDER
                .comment("Игрок находится внутри рыхлого снега.")
                .defineInRange("рыхлыйСнег", -30.0, -200.0, 200.0);
        MAX_INSIDE_BLOCKS = BUILDER
                .comment("Блоки, при нахождении внутри которых температура поднимается до максимума (100°C), "
                        + "например \"minecraft:lava\".")
                .defineListAllowEmpty("блокиДоМаксимума", List.of("minecraft:lava"), () -> "",
                        ConfigImpl::validateBlockId);
        BUILDER.pop();

        BUILDER.push("стоитНа");
        TOP_MAGMA = BUILDER
                .comment("Игрок стоит на магме.")
                .defineInRange("магма", 40.0, -200.0, 200.0);
        BUILDER.pop();

        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static final Values VALUES = new Values();

    private ConfigImpl() {
    }

    public static Config.Values config() {
        return VALUES;
    }

    public static void reload() {
        Path path = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE_NAME);
        try {
            CommentedConfig loaded = currentLoadedConfig();
            try (BufferedReader reader = Files.newBufferedReader(path)) {
                new TomlParser().parse(reader, loaded, ParsingMode.REPLACE);
            }
            SPEC.afterReload();
            LOGGER.info("Конфиг перезагружен");
        } catch (Exception e) {
            LOGGER.error("Не удалось перезагрузить конфиг", e);
        }
    }

    private static CommentedConfig currentLoadedConfig() throws ReflectiveOperationException {
        Field field = ModConfigSpec.class.getDeclaredField("loadedConfig");
        field.setAccessible(true);
        return ((IConfigSpec.ILoadedConfig) field.get(SPEC)).config();
    }

    private static boolean validateDimension(Object obj) {
        return obj instanceof String s && ResourceLocation.tryParse(s) != null;
    }

    private static boolean validateBlockId(Object obj) {
        return obj instanceof String s && ResourceLocation.tryParse(s) != null;
    }

    private static final class Values implements Config.Values {
        @Override
        public BooleanSupplier enabled() {
            return ENABLED;
        }

        @Override
        public IntSupplier updateInterval() {
            return UPDATE_INTERVAL;
        }

        @Override
        public DoubleSupplier noiseTempMin() {
            return NOISE_TEMP_MIN;
        }

        @Override
        public DoubleSupplier noiseTempMax() {
            return NOISE_TEMP_MAX;
        }

        @Override
        public DoubleSupplier noiseScale() {
            return NOISE_SCALE;
        }

        @Override
        public DoubleSupplier noiseOffset() {
            return NOISE_OFFSET;
        }

        @Override
        public BooleanSupplier enableNether() {
            return ENABLE_NETHER;
        }

        @Override
        public BooleanSupplier enableEnd() {
            return ENABLE_END;
        }

        @Override
        public Supplier<List<? extends String>> disabledDimensions() {
            return DISABLED_DIMENSIONS;
        }

        @Override
        public BooleanSupplier modNoiseEnabled() {
            return MOD_NOISE_ENABLED;
        }

        @Override
        public BooleanSupplier modTimeEnabled() {
            return MOD_TIME_ENABLED;
        }

        @Override
        public BooleanSupplier modWeatherEnabled() {
            return MOD_WEATHER_ENABLED;
        }

        @Override
        public BooleanSupplier modBlocksEnabled() {
            return MOD_BLOCKS_ENABLED;
        }

        @Override
        public BooleanSupplier modStateEnabled() {
            return MOD_STATE_ENABLED;
        }

        @Override
        public BooleanSupplier modArmorEnabled() {
            return MOD_ARMOR_ENABLED;
        }

        @Override
        public BooleanSupplier staticTempEnabled() {
            return STATIC_TEMP_ENABLED;
        }

        @Override
        public DoubleSupplier staticTempValue() {
            return STATIC_TEMP_VALUE;
        }

        @Override
        public BooleanSupplier damageColdEnabled() {
            return DAMAGE_COLD_ENABLED;
        }

        @Override
        public BooleanSupplier damageHeatEnabled() {
            return DAMAGE_HEAT_ENABLED;
        }

        @Override
        public BooleanSupplier damageParticlesEnabled() {
            return DAMAGE_PARTICLES_ENABLED;
        }

        @Override
        public DoubleSupplier dimensionNether() {
            return DIMENSION_NETHER;
        }

        @Override
        public DoubleSupplier dimensionEnd() {
            return DIMENSION_END;
        }

        @Override
        public DoubleSupplier climateBiomeWeight() {
            return CLIMATE_BIOME_WEIGHT;
        }

        @Override
        public DoubleSupplier climateScale() {
            return CLIMATE_SCALE;
        }

        @Override
        public DoubleSupplier climateOffset() {
            return CLIMATE_OFFSET;
        }

        @Override
        public DoubleSupplier climateSmoothRate() {
            return CLIMATE_SMOOTH_RATE;
        }

        @Override
        public IntSupplier altitudeStart() {
            return ALTITUDE_START;
        }

        @Override
        public DoubleSupplier altitudeCooling() {
            return ALTITUDE_COOLING;
        }

        @Override
        public DoubleSupplier armorLeatherHelmet() {
            return ARMOR_LEATHER_HELMET;
        }

        @Override
        public DoubleSupplier armorLeatherChestplate() {
            return ARMOR_LEATHER_CHESTPLATE;
        }

        @Override
        public DoubleSupplier armorLeatherLeggings() {
            return ARMOR_LEATHER_LEGGINGS;
        }

        @Override
        public DoubleSupplier armorLeatherBoots() {
            return ARMOR_LEATHER_BOOTS;
        }

        @Override
        public DoubleSupplier armorIronHelmet() {
            return ARMOR_IRON_HELMET;
        }

        @Override
        public DoubleSupplier armorIronChestplate() {
            return ARMOR_IRON_CHESTPLATE;
        }

        @Override
        public DoubleSupplier armorIronLeggings() {
            return ARMOR_IRON_LEGGINGS;
        }

        @Override
        public DoubleSupplier armorIronBoots() {
            return ARMOR_IRON_BOOTS;
        }

        @Override
        public DoubleSupplier armorDiamondHelmet() {
            return ARMOR_DIAMOND_HELMET;
        }

        @Override
        public DoubleSupplier armorDiamondChestplate() {
            return ARMOR_DIAMOND_CHESTPLATE;
        }

        @Override
        public DoubleSupplier armorDiamondLeggings() {
            return ARMOR_DIAMOND_LEGGINGS;
        }

        @Override
        public DoubleSupplier armorDiamondBoots() {
            return ARMOR_DIAMOND_BOOTS;
        }

        @Override
        public DoubleSupplier armorGoldHelmet() {
            return ARMOR_GOLD_HELMET;
        }

        @Override
        public DoubleSupplier armorGoldChestplate() {
            return ARMOR_GOLD_CHESTPLATE;
        }

        @Override
        public DoubleSupplier armorGoldLeggings() {
            return ARMOR_GOLD_LEGGINGS;
        }

        @Override
        public DoubleSupplier armorGoldBoots() {
            return ARMOR_GOLD_BOOTS;
        }

        @Override
        public DoubleSupplier armorNetheriteHelmet() {
            return ARMOR_NETHERITE_HELMET;
        }

        @Override
        public DoubleSupplier armorNetheriteChestplate() {
            return ARMOR_NETHERITE_CHESTPLATE;
        }

        @Override
        public DoubleSupplier armorNetheriteLeggings() {
            return ARMOR_NETHERITE_LEGGINGS;
        }

        @Override
        public DoubleSupplier armorNetheriteBoots() {
            return ARMOR_NETHERITE_BOOTS;
        }

        @Override
        public DoubleSupplier armorHeatHelmetBonus() {
            return ARMOR_HEAT_HELMET_BONUS;
        }

        @Override
        public DoubleSupplier armorHeatBootsBonus() {
            return ARMOR_HEAT_BOOTS_BONUS;
        }

        @Override
        public BooleanSupplier houseEnabled() {
            return HOUSE_ENABLED;
        }

        @Override
        public DoubleSupplier houseOptimalTemp() {
            return HOUSE_OPTIMAL_TEMP;
        }

        @Override
        public DoubleSupplier houseHeatRate() {
            return HOUSE_HEAT_RATE;
        }

        @Override
        public IntSupplier houseRoofDistance() {
            return HOUSE_ROOF_DISTANCE;
        }

        @Override
        public IntSupplier houseScanRadius() {
            return HOUSE_SCAN_RADIUS;
        }

        @Override
        public IntSupplier houseScanHeight() {
            return HOUSE_SCAN_HEIGHT;
        }

        @Override
        public DoubleSupplier houseHeatFurnace() {
            return HOUSE_HEAT_FURNACE;
        }

        @Override
        public DoubleSupplier houseHeatCampfire() {
            return HOUSE_HEAT_CAMPFIRE;
        }

        @Override
        public DoubleSupplier houseHeatSoulCampfire() {
            return HOUSE_HEAT_SOUL_CAMPFIRE;
        }

        @Override
        public DoubleSupplier houseHeatLava() {
            return HOUSE_HEAT_LAVA;
        }

        @Override
        public DoubleSupplier houseHeatMagma() {
            return HOUSE_HEAT_MAGMA;
        }

        @Override
        public DoubleSupplier timeDay() {
            return TIME_DAY;
        }

        @Override
        public DoubleSupplier timeNoon() {
            return TIME_NOON;
        }

        @Override
        public DoubleSupplier timeNight() {
            return TIME_NIGHT;
        }

        @Override
        public DoubleSupplier timeMidnight() {
            return TIME_MIDNIGHT;
        }

        @Override
        public DoubleSupplier weatherRain() {
            return WEATHER_RAIN;
        }

        @Override
        public DoubleSupplier weatherSnow() {
            return WEATHER_SNOW;
        }

        @Override
        public DoubleSupplier weatherThunder() {
            return WEATHER_THUNDER;
        }

        @Override
        public IntSupplier blockScanRadius() {
            return BLOCK_SCAN_RADIUS;
        }

        @Override
        public DoubleSupplier hotCampfire() {
            return HOT_CAMPFIRE;
        }

        @Override
        public DoubleSupplier hotSoulCampfire() {
            return HOT_SOUL_CAMPFIRE;
        }

        @Override
        public DoubleSupplier hotFire() {
            return HOT_FIRE;
        }

        @Override
        public DoubleSupplier hotSoulFire() {
            return HOT_SOUL_FIRE;
        }

        @Override
        public DoubleSupplier hotLava() {
            return HOT_LAVA;
        }

        @Override
        public DoubleSupplier hotMagma() {
            return HOT_MAGMA;
        }

        @Override
        public DoubleSupplier hotTorch() {
            return HOT_TORCH;
        }

        @Override
        public DoubleSupplier hotSoulTorch() {
            return HOT_SOUL_TORCH;
        }

        @Override
        public DoubleSupplier hotLantern() {
            return HOT_LANTERN;
        }

        @Override
        public DoubleSupplier hotSoulLantern() {
            return HOT_SOUL_LANTERN;
        }

        @Override
        public DoubleSupplier hotGlowstone() {
            return HOT_GLOWSTONE;
        }

        @Override
        public DoubleSupplier hotJackOLantern() {
            return HOT_JACK_O_LANTERN;
        }

        @Override
        public DoubleSupplier coldIce() {
            return COLD_ICE;
        }

        @Override
        public DoubleSupplier coldPackedIce() {
            return COLD_PACKED_ICE;
        }

        @Override
        public DoubleSupplier coldBlueIce() {
            return COLD_BLUE_ICE;
        }

        @Override
        public DoubleSupplier insideWater() {
            return INSIDE_WATER;
        }

        @Override
        public DoubleSupplier insidePowderSnow() {
            return INSIDE_POWDER_SNOW;
        }

        @Override
        public Supplier<List<? extends String>> maxInsideBlocks() {
            return MAX_INSIDE_BLOCKS;
        }

        @Override
        public DoubleSupplier topMagma() {
            return TOP_MAGMA;
        }
    }
}
