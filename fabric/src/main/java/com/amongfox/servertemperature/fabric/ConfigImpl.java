package com.amongfox.servertemperature.fabric;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import org.slf4j.Logger;

import com.amongfox.servertemperature.Config;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;

import dev.architectury.platform.Platform;

public class ConfigImpl {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CONFIG_FILE_NAME = "servertemperature.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final String DEFAULT_CONFIG = """
            {
              "включено": true,
              "периодПересчётаТики": 20,
              "шумМин": -0.5,
              "шумМакс": 1.0,
              "шумМасштаб": 82.0,
              "шумСдвиг": 15.7,
              "включитьНезер": true,
              "включитьЭнд": true,
              "отключённыеИзмерения": [],
              "модификаторы": {
                "климат": true,
                "времяСуток": true,
                "погода": true,
                "блоки": true,
                "состояние": true,
                "броня": true
              },
              "статическаяТемпература": {
                "включена": false,
                "температура": 28.0
              },
              "урон": {
                "уронОтХолода": true,
                "уронОтЖары": true,
                "частицыУрона": true
              },
              "измерения": {
                "незер": 40.0,
                "энд": 0.7
              },
              "климат": {
                "весБиома": 0.7,
                "масштаб": 43.0,
                "сдвиг": -6.5,
                "сглаживаниеГрадусЗа20Тик": 5.0,
                "высота": {
                  "старт": 80,
                  "охлаждениеНаБлок": 0.00125
                }
              },
              "броня": {
                "кожаныйШлем": 2.0,
                "кожаныйНагрудник": 10.0,
                "кожаныеШтаны": 5.0,
                "кожаныеБотинки": 3.0,
                "железныйШлем": 1.0,
                "железныйНагрудник": 3.0,
                "железныеШтаны": 2.0,
                "железныеБотинки": 1.0,
                "алмазныйШлем": 1.0,
                "алмазныйНагрудник": 3.0,
                "алмазныеШтаны": 2.0,
                "алмазныеБотинки": 1.0,
                "золотойШлем": 1.0,
                "золотойНагрудник": 3.0,
                "золотыеШтаны": 2.0,
                "золотыеБотинки": 1.0,
                "незеритовыйШлем": 1.0,
                "незеритовыйНагрудник": 3.0,
                "незеритовыеШтаны": 2.0,
                "незеритовыеБотинки": 1.0,
                "бонусЖарыШлем": 3.0,
                "бонусЖарыБотинки": 2.0
              },
              "дом": {
                "включено": true,
                "оптимальнаяТемпература": 28.0,
                "скоростьНагреваГрадусЗа20Тик": 2.0,
                "максимумВысотаКрыши": 20,
                "радиусСканаТепла": 6,
                "высотаСканаТепла": 3,
                "нагревПечки": 1.0,
                "нагревКостёр": 2.0,
                "нагревКостёрДуш": 1.0,
                "нагревЛава": 2.0,
                "нагревМагма": 1.0
              },
              "времяСуток": {
                "день": 2.0,
                "полдень": 5.0,
                "ночь": -10.0,
                "полночь": -15.0
              },
              "погода": {
                "дождь": -8.0,
                "снег": -12.0,
                "гроза": -12.0
              },
              "блоки": {
                "радиусСкана": 3,
                "горячиеБлоки": {
                  "костёр": 25.0,
                  "костёрДуш": 25.0,
                  "огонь": 25.0,
                  "огоньДуш": 25.0,
                  "лава": 30.0,
                  "магма": 20.0,
                  "факел": 3.0,
                  "факелДуш": 3.0,
                  "фонарь": 3.0,
                  "фонарьДуш": 3.0,
                  "светокамень": 3.0,
                  "светильникТыква": 3.0
                },
                "холодныеБлоки": {
                  "лёд": -4.0,
                  "плотныйЛёд": -6.0,
                  "синийЛёд": -8.0
                },
                "блокВнутри": {
                  "вода": -8.0,
                  "рыхлыйСнег": -30.0,
                  "блокиДоМаксимума": ["minecraft:lava"]
                },
                "стоитНа": {
                  "магма": 40.0
                }
              }
            }
            """;

    private static volatile JsonObject root = load();

    private ConfigImpl() {
    }

    private static JsonObject load() {
        Path path = Platform.getConfigFolder().resolve(CONFIG_FILE_NAME);
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path.getParent());
                Files.writeString(path, GSON.toJson(JsonParser.parseString(DEFAULT_CONFIG)), StandardCharsets.UTF_8);
                LOGGER.info("Создан конфиг: {}", path);
            } catch (IOException e) {
                LOGGER.error("Не удалось создать конфиг", e);
            }
        }
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(content);
            if (!parsed.isJsonObject()) {
                LOGGER.error("Конфиг не является JSON-объектом: {}", path);
                return JsonParser.parseString(DEFAULT_CONFIG).getAsJsonObject();
            }
            return parsed.getAsJsonObject();
        } catch (Exception e) {
            LOGGER.error("Не удалось прочитать конфиг {}", path, e);
            return JsonParser.parseString(DEFAULT_CONFIG).getAsJsonObject();
        }
    }

    private static JsonElement get(JsonObject object, String[] path) {
        JsonObject current = object;
        for (int i = 0; i < path.length - 1; i++) {
            JsonElement child = current.get(path[i]);
            if (child == null || !child.isJsonObject()) {
                return null;
            }
            current = child.getAsJsonObject();
        }
        return current.get(path[path.length - 1]);
    }

    private static boolean readBoolean(JsonObject root, String[] path, boolean def) {
        JsonElement el = get(root, path);
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean()
                ? el.getAsBoolean() : def;
    }

    private static int readInt(JsonObject root, String[] path, int def) {
        JsonElement el = get(root, path);
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()
                ? el.getAsInt() : def;
    }

    private static double readDouble(JsonObject root, String[] path, double def) {
        JsonElement el = get(root, path);
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()
                ? el.getAsDouble() : def;
    }

    private static List<String> readStringList(JsonObject root, String[] path) {
        JsonElement el = get(root, path);
        if (el == null || !el.isJsonArray()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        el.getAsJsonArray().forEach(item -> {
            if (item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                result.add(item.getAsString());
            }
        });
        return result;
    }

    public static Config.Values config() {
        return new Values();
    }

    public static void reload() {
        root = load();
        LOGGER.info("Конфиг перезагружен");
    }

    private static final class Values implements Config.Values {
        @Override
        public BooleanSupplier enabled() {
            return () -> readBoolean(root, new String[]{"включено"}, true);
        }

        @Override
        public IntSupplier updateInterval() {
            return () -> readInt(root, new String[]{"периодПересчётаТики"}, 20);
        }

        @Override
        public DoubleSupplier noiseTempMin() {
            return () -> readDouble(root, new String[]{"шумМин"}, -0.5);
        }

        @Override
        public DoubleSupplier noiseTempMax() {
            return () -> readDouble(root, new String[]{"шумМакс"}, 1.0);
        }

        @Override
        public DoubleSupplier noiseScale() {
            return () -> readDouble(root, new String[]{"шумМасштаб"}, 82.0);
        }

        @Override
        public DoubleSupplier noiseOffset() {
            return () -> readDouble(root, new String[]{"шумСдвиг"}, 15.7);
        }

        @Override
        public BooleanSupplier enableNether() {
            return () -> readBoolean(root, new String[]{"включитьНезер"}, true);
        }

        @Override
        public BooleanSupplier enableEnd() {
            return () -> readBoolean(root, new String[]{"включитьЭнд"}, true);
        }

        @Override
        public Supplier<List<? extends String>> disabledDimensions() {
            return () -> readStringList(root, new String[]{"отключённыеИзмерения"});
        }

        @Override
        public BooleanSupplier modNoiseEnabled() {
            return () -> readBoolean(root, new String[]{"модификаторы", "климат"}, true);
        }

        @Override
        public BooleanSupplier modTimeEnabled() {
            return () -> readBoolean(root, new String[]{"модификаторы", "времяСуток"}, true);
        }

        @Override
        public BooleanSupplier modWeatherEnabled() {
            return () -> readBoolean(root, new String[]{"модификаторы", "погода"}, true);
        }

        @Override
        public BooleanSupplier modBlocksEnabled() {
            return () -> readBoolean(root, new String[]{"модификаторы", "блоки"}, true);
        }

        @Override
        public BooleanSupplier modStateEnabled() {
            return () -> readBoolean(root, new String[]{"модификаторы", "состояние"}, true);
        }

        @Override
        public BooleanSupplier modArmorEnabled() {
            return () -> readBoolean(root, new String[]{"модификаторы", "броня"}, true);
        }

        @Override
        public BooleanSupplier staticTempEnabled() {
            return () -> readBoolean(root, new String[]{"статическаяТемпература", "включена"}, false);
        }

        @Override
        public DoubleSupplier staticTempValue() {
            return () -> readDouble(root, new String[]{"статическаяТемпература", "температура"}, 28.0);
        }

        @Override
        public BooleanSupplier damageColdEnabled() {
            return () -> readBoolean(root, new String[]{"урон", "уронОтХолода"}, true);
        }

        @Override
        public BooleanSupplier damageHeatEnabled() {
            return () -> readBoolean(root, new String[]{"урон", "уронОтЖары"}, true);
        }

        @Override
        public BooleanSupplier damageParticlesEnabled() {
            return () -> readBoolean(root, new String[]{"урон", "частицыУрона"}, true);
        }

        @Override
        public DoubleSupplier dimensionNether() {
            return () -> readDouble(root, new String[]{"измерения", "незер"}, 40.0);
        }

        @Override
        public DoubleSupplier dimensionEnd() {
            return () -> readDouble(root, new String[]{"измерения", "энд"}, 0.7);
        }

        @Override
        public DoubleSupplier climateBiomeWeight() {
            return () -> readDouble(root, new String[]{"климат", "весБиома"}, 0.7);
        }

        @Override
        public DoubleSupplier climateScale() {
            return () -> readDouble(root, new String[]{"климат", "масштаб"}, 43.0);
        }

        @Override
        public DoubleSupplier climateOffset() {
            return () -> readDouble(root, new String[]{"климат", "сдвиг"}, -6.5);
        }

        @Override
        public DoubleSupplier climateSmoothRate() {
            return () -> readDouble(root, new String[]{"климат", "сглаживаниеГрадусЗа20Тик"}, 5.0);
        }

        @Override
        public IntSupplier altitudeStart() {
            return () -> readInt(root, new String[]{"климат", "высота", "старт"}, 80);
        }

        @Override
        public DoubleSupplier altitudeCooling() {
            return () -> readDouble(root, new String[]{"климат", "высота", "охлаждениеНаБлок"}, 0.00125);
        }

        @Override
        public DoubleSupplier armorLeatherHelmet() {
            return () -> readDouble(root, new String[]{"броня", "кожаныйШлем"}, 2.0);
        }

        @Override
        public DoubleSupplier armorLeatherChestplate() {
            return () -> readDouble(root, new String[]{"броня", "кожаныйНагрудник"}, 10.0);
        }

        @Override
        public DoubleSupplier armorLeatherLeggings() {
            return () -> readDouble(root, new String[]{"броня", "кожаныеШтаны"}, 5.0);
        }

        @Override
        public DoubleSupplier armorLeatherBoots() {
            return () -> readDouble(root, new String[]{"броня", "кожаныеБотинки"}, 3.0);
        }

        @Override
        public DoubleSupplier armorIronHelmet() {
            return () -> readDouble(root, new String[]{"броня", "железныйШлем"}, 1.0);
        }

        @Override
        public DoubleSupplier armorIronChestplate() {
            return () -> readDouble(root, new String[]{"броня", "железныйНагрудник"}, 3.0);
        }

        @Override
        public DoubleSupplier armorIronLeggings() {
            return () -> readDouble(root, new String[]{"броня", "железныеШтаны"}, 2.0);
        }

        @Override
        public DoubleSupplier armorIronBoots() {
            return () -> readDouble(root, new String[]{"броня", "железныеБотинки"}, 1.0);
        }

        @Override
        public DoubleSupplier armorDiamondHelmet() {
            return () -> readDouble(root, new String[]{"броня", "алмазныйШлем"}, 1.0);
        }

        @Override
        public DoubleSupplier armorDiamondChestplate() {
            return () -> readDouble(root, new String[]{"броня", "алмазныйНагрудник"}, 3.0);
        }

        @Override
        public DoubleSupplier armorDiamondLeggings() {
            return () -> readDouble(root, new String[]{"броня", "алмазныеШтаны"}, 2.0);
        }

        @Override
        public DoubleSupplier armorDiamondBoots() {
            return () -> readDouble(root, new String[]{"броня", "алмазныеБотинки"}, 1.0);
        }

        @Override
        public DoubleSupplier armorGoldHelmet() {
            return () -> readDouble(root, new String[]{"броня", "золотойШлем"}, 1.0);
        }

        @Override
        public DoubleSupplier armorGoldChestplate() {
            return () -> readDouble(root, new String[]{"броня", "золотойНагрудник"}, 3.0);
        }

        @Override
        public DoubleSupplier armorGoldLeggings() {
            return () -> readDouble(root, new String[]{"броня", "золотыеШтаны"}, 2.0);
        }

        @Override
        public DoubleSupplier armorGoldBoots() {
            return () -> readDouble(root, new String[]{"броня", "золотыеБотинки"}, 1.0);
        }

        @Override
        public DoubleSupplier armorNetheriteHelmet() {
            return () -> readDouble(root, new String[]{"броня", "незеритовыйШлем"}, 1.0);
        }

        @Override
        public DoubleSupplier armorNetheriteChestplate() {
            return () -> readDouble(root, new String[]{"броня", "незеритовыйНагрудник"}, 3.0);
        }

        @Override
        public DoubleSupplier armorNetheriteLeggings() {
            return () -> readDouble(root, new String[]{"броня", "незеритовыеШтаны"}, 2.0);
        }

        @Override
        public DoubleSupplier armorNetheriteBoots() {
            return () -> readDouble(root, new String[]{"броня", "незеритовыеБотинки"}, 1.0);
        }

        @Override
        public DoubleSupplier armorHeatHelmetBonus() {
            return () -> readDouble(root, new String[]{"броня", "бонусЖарыШлем"}, 3.0);
        }

        @Override
        public DoubleSupplier armorHeatBootsBonus() {
            return () -> readDouble(root, new String[]{"броня", "бонусЖарыБотинки"}, 2.0);
        }

        @Override
        public BooleanSupplier houseEnabled() {
            return () -> readBoolean(root, new String[]{"дом", "включено"}, true);
        }

        @Override
        public DoubleSupplier houseOptimalTemp() {
            return () -> readDouble(root, new String[]{"дом", "оптимальнаяТемпература"}, 28.0);
        }

        @Override
        public DoubleSupplier houseHeatRate() {
            return () -> readDouble(root, new String[]{"дом", "скоростьНагреваГрадусЗа20Тик"}, 2.0);
        }

        @Override
        public IntSupplier houseRoofDistance() {
            return () -> readInt(root, new String[]{"дом", "максимумВысотаКрыши"}, 20);
        }

        @Override
        public IntSupplier houseScanRadius() {
            return () -> readInt(root, new String[]{"дом", "радиусСканаТепла"}, 6);
        }

        @Override
        public IntSupplier houseScanHeight() {
            return () -> readInt(root, new String[]{"дом", "высотаСканаТепла"}, 3);
        }

        @Override
        public DoubleSupplier houseHeatFurnace() {
            return () -> readDouble(root, new String[]{"дом", "нагревПечки"}, 1.0);
        }

        @Override
        public DoubleSupplier houseHeatCampfire() {
            return () -> readDouble(root, new String[]{"дом", "нагревКостёр"}, 2.0);
        }

        @Override
        public DoubleSupplier houseHeatSoulCampfire() {
            return () -> readDouble(root, new String[]{"дом", "нагревКостёрДуш"}, 1.0);
        }

        @Override
        public DoubleSupplier houseHeatLava() {
            return () -> readDouble(root, new String[]{"дом", "нагревЛава"}, 2.0);
        }

        @Override
        public DoubleSupplier houseHeatMagma() {
            return () -> readDouble(root, new String[]{"дом", "нагревМагма"}, 1.0);
        }

        @Override
        public DoubleSupplier timeDay() {
            return () -> readDouble(root, new String[]{"времяСуток", "день"}, 2.0);
        }

        @Override
        public DoubleSupplier timeNoon() {
            return () -> readDouble(root, new String[]{"времяСуток", "полдень"}, 5.0);
        }

        @Override
        public DoubleSupplier timeNight() {
            return () -> readDouble(root, new String[]{"времяСуток", "ночь"}, -10.0);
        }

        @Override
        public DoubleSupplier timeMidnight() {
            return () -> readDouble(root, new String[]{"времяСуток", "полночь"}, -15.0);
        }

        @Override
        public DoubleSupplier weatherRain() {
            return () -> readDouble(root, new String[]{"погода", "дождь"}, -8.0);
        }

        @Override
        public DoubleSupplier weatherSnow() {
            return () -> readDouble(root, new String[]{"погода", "снег"}, -12.0);
        }

        @Override
        public DoubleSupplier weatherThunder() {
            return () -> readDouble(root, new String[]{"погода", "гроза"}, -12.0);
        }

        @Override
        public IntSupplier blockScanRadius() {
            return () -> readInt(root, new String[]{"блоки", "радиусСкана"}, 3);
        }

        @Override
        public DoubleSupplier hotCampfire() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "костёр"}, 25.0);
        }

        @Override
        public DoubleSupplier hotSoulCampfire() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "костёрДуш"}, 25.0);
        }

        @Override
        public DoubleSupplier hotFire() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "огонь"}, 25.0);
        }

        @Override
        public DoubleSupplier hotSoulFire() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "огоньДуш"}, 25.0);
        }

        @Override
        public DoubleSupplier hotLava() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "лава"}, 30.0);
        }

        @Override
        public DoubleSupplier hotMagma() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "магма"}, 20.0);
        }

        @Override
        public DoubleSupplier hotTorch() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "факел"}, 3.0);
        }

        @Override
        public DoubleSupplier hotSoulTorch() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "факелДуш"}, 3.0);
        }

        @Override
        public DoubleSupplier hotLantern() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "фонарь"}, 3.0);
        }

        @Override
        public DoubleSupplier hotSoulLantern() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "фонарьДуш"}, 3.0);
        }

        @Override
        public DoubleSupplier hotGlowstone() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "светокамень"}, 3.0);
        }

        @Override
        public DoubleSupplier hotJackOLantern() {
            return () -> readDouble(root, new String[]{"блоки", "горячиеБлоки", "светильникТыква"}, 3.0);
        }

        @Override
        public DoubleSupplier coldIce() {
            return () -> readDouble(root, new String[]{"блоки", "холодныеБлоки", "лёд"}, -4.0);
        }

        @Override
        public DoubleSupplier coldPackedIce() {
            return () -> readDouble(root, new String[]{"блоки", "холодныеБлоки", "плотныйЛёд"}, -6.0);
        }

        @Override
        public DoubleSupplier coldBlueIce() {
            return () -> readDouble(root, new String[]{"блоки", "холодныеБлоки", "синийЛёд"}, -8.0);
        }

        @Override
        public DoubleSupplier insideWater() {
            return () -> readDouble(root, new String[]{"блоки", "блокВнутри", "вода"}, -8.0);
        }

        @Override
        public DoubleSupplier insidePowderSnow() {
            return () -> readDouble(root, new String[]{"блоки", "блокВнутри", "рыхлыйСнег"}, -30.0);
        }

        @Override
        public Supplier<List<? extends String>> maxInsideBlocks() {
            return () -> readStringList(root, new String[]{"блоки", "блокВнутри", "блокиДоМаксимума"});
        }

        @Override
        public DoubleSupplier topMagma() {
            return () -> readDouble(root, new String[]{"блоки", "стоитНа", "магма"}, 40.0);
        }
    }
}
