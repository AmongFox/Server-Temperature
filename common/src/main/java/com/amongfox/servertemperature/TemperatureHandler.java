package com.amongfox.servertemperature;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.amongfox.servertemperature.modifier.ArmorModifier;
import com.amongfox.servertemperature.modifier.BlockModifier;
import com.amongfox.servertemperature.modifier.DimensionModifier;
import com.amongfox.servertemperature.modifier.HouseModifier;
import com.amongfox.servertemperature.modifier.LimitModifier;
import com.amongfox.servertemperature.modifier.NoiseModifier;
import com.amongfox.servertemperature.modifier.StateModifier;
import com.amongfox.servertemperature.modifier.TempContext;
import com.amongfox.servertemperature.modifier.TemperaturePipeline;
import com.amongfox.servertemperature.modifier.TimeOfDayModifier;
import com.amongfox.servertemperature.modifier.WeatherModifier;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

public class TemperatureHandler {
    private static final Map<ServerPlayer, ServerBossEvent> BOSS_BARS = new HashMap<>();
    private static final Map<ServerPlayer, Integer> DAMAGE_TICKS = new HashMap<>();

    private static final TemperaturePipeline PIPELINE = new TemperaturePipeline()
            .add(new DimensionModifier())
            .add(new NoiseModifier())
            .add(new HouseModifier())
            .add(new TimeOfDayModifier())
            .add(new WeatherModifier())
            .add(new BlockModifier())
            .add(new StateModifier())
            .add(new LimitModifier())
            .add(new ArmorModifier());

    private TemperatureHandler() {
    }

    public static void init() {
        TickEvent.PLAYER_PRE.register(TemperatureHandler::onPlayerTick);
        CommandRegistrationEvent.EVENT.register((dispatcher, context, selection) -> registerCommands(dispatcher));
        PlayerEvent.PLAYER_QUIT.register(player -> {
            if (player instanceof ServerPlayer serverPlayer) {
                removeState(serverPlayer);
            }
        });
        PlayerEvent.PLAYER_CLONE.register((oldPlayer, newPlayer, wonGame) -> {
            if (oldPlayer instanceof ServerPlayer serverPlayer) {
                removeState(serverPlayer);
            }
        });
    }

    private static void onPlayerTick(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ServerPlayer p = serverPlayer;
        if (!Config.ENABLED.getAsBoolean() || isDisabledDimension(p.level())) {
            removeState(p);
            return;
        }
        if (p.isSpectator() || p.isDeadOrDying()) {
            removeState(p);
            return;
        }
        if (!PlayerData.isEnabled(p)) {
            removeState(p);
            p.setTicksFrozen(0);
            p.setRemainingFireTicks(0);
            return;
        }

        float temp = PlayerData.getTemperature(p);
        float effectTemp = adjustedTemp(p, temp);
        applyVisualEffects(p, effectTemp);
        applyDamage(p, effectTemp);

        int interval = Math.max(1, Config.UPDATE_INTERVAL.getAsInt());
        if (p.tickCount % interval != 0) {
            return;
        }

        float manual = PlayerData.getManualTemperature(p);
        if (!Float.isNaN(manual)) {
            temp = Mth.clamp(manual, LimitModifier.MIN, LimitModifier.MAX);
        } else {
            TempContext context = new TempContext(p, p.level(), p.blockPosition());
            temp = PIPELINE.computeFinal(context);
        }
        PlayerData.setTemperature(p, temp);
        updateBossBar(p, temp);
        applyStateEffects(p, effectTemp, interval);
    }

    private static float adjustedTemp(ServerPlayer player, float temp) {
        if (temp < 0.0f) {
            return temp + ArmorModifier.coldProtection(player);
        }
        if (temp > 0.0f) {
            return temp - ArmorModifier.heatProtection(player);
        }
        return temp;
    }

    private static void applyStateEffects(ServerPlayer player, float temp, int interval) {
        int duration = Math.max(60, interval * 2);
        int level = effectLevel(temp);
        if (level > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, level - 1, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, duration, level - 1, false, false, false));
        }
    }

    private static void applyDamage(ServerPlayer player, float temp) {
        if (player.isCreative()) {
            DAMAGE_TICKS.remove(player);
            return;
        }
        boolean cold = temp <= 0.0f;
        if (cold ? !Config.DAMAGE_COLD_ENABLED.getAsBoolean() : !Config.DAMAGE_HEAT_ENABLED.getAsBoolean()) {
            DAMAGE_TICKS.remove(player);
            return;
        }
        int interval = damageInterval(temp);
        if (interval == 0) {
            DAMAGE_TICKS.remove(player);
            return;
        }
        int ticks = DAMAGE_TICKS.merge(player, 1, Integer::sum);
        if (ticks < interval) {
            return;
        }
        DAMAGE_TICKS.put(player, 0);
        if (hasHealthProtection(temp) && player.getHealth() <= 6.0f) {
            return;
        }
        DamageSource source = cold ? player.damageSources().freeze() : player.damageSources().onFire();
        player.hurt(source, 1.0f);
        spawnDamageParticles(player, temp);
    }

    private static void spawnDamageParticles(ServerPlayer player, float temp) {
        if (!Config.DAMAGE_PARTICLES_ENABLED.getAsBoolean()) {
            return;
        }
        ServerLevel level = player.level();
        double x = player.getX();
        double y = player.getY() + 1.0;
        double z = player.getZ();
        if (temp <= 0.0f) {
            level.sendParticles(ParticleTypes.POOF, x, y, z, 3, 0.3, 0.3, 0.3, 0.02);
        } else {
            level.sendParticles(ParticleTypes.LAVA, x, y, z, 3, 0.3, 0.3, 0.3, 0.02);
        }
    }

    private static void applyVisualEffects(ServerPlayer player, float temp) {
        if (temp <= -40.0f) {
            player.setTicksFrozen(player.getTicksRequiredToFreeze());
        } else if (temp <= -28.0f) {
            player.setTicksFrozen(100);
        } else if (player.getTicksFrozen() > 0 && !inPowderSnow(player)) {
            player.setTicksFrozen(0);
        }

        if (temp >= 60.0f) {
            player.setRemainingFireTicks(2);
        }
    }

    private static boolean inPowderSnow(ServerPlayer player) {
        return player.level().getBlockState(player.blockPosition()).is(Blocks.POWDER_SNOW);
    }

    private static int effectLevel(float temp) {
        if (temp <= -40.0f || temp >= 60.0f) {
            return 3;
        }
        if (temp <= -28.0f || temp >= 50.0f) {
            return 2;
        }
        if (temp <= -5.0f || temp >= 40.0f) {
            return 1;
        }
        return 0;
    }

    private static int damageInterval(float temp) {
        if (temp <= -40.0f || temp >= 60.0f) {
            return 20;
        }
        if (temp <= -28.0f || temp >= 50.0f) {
            return 40;
        }
        if (temp <= -15.0f || temp >= 45.0f) {
            return 60;
        }
        return 0;
    }

    private static boolean hasHealthProtection(float temp) {
        return (temp <= -15.0f && temp > -28.0f) || (temp >= 45.0f && temp < 50.0f);
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("temperature")
                .then(Commands.literal("debug")
                        .executes(ctx -> debugCommand(ctx, ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("toggle")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.argument("игрок", EntityArgument.player())
                                .executes(ctx -> toggleCommand(ctx, EntityArgument.getPlayer(ctx, "игрок")))))
                .then(Commands.literal("set")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.argument("игрок", EntityArgument.player())
                                .then(Commands.argument("температура", DoubleArgumentType.doubleArg(-100.0, 100.0))
                                        .executes(ctx -> setCommand(ctx, EntityArgument.getPlayer(ctx, "игрок"),
                                                DoubleArgumentType.getDouble(ctx, "температура"))))))
                .then(Commands.literal("reset")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.argument("игрок", EntityArgument.player())
                                .executes(ctx -> resetCommand(ctx, EntityArgument.getPlayer(ctx, "игрок")))))
                .then(Commands.literal("reload")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .executes(TemperatureHandler::reloadCommand)));
    }

    private static int debugCommand(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        TempContext context = new TempContext(player, player.level(), player.blockPosition());
        List<TemperaturePipeline.Step> steps = PIPELINE.compute(context);
        CommandSourceStack source = ctx.getSource();
        source.sendSuccess(() -> Component.literal("--- Температура: модификаторы ---"), false);
        float total = 0.0f;
        for (TemperaturePipeline.Step step : steps) {
            if (step.modifier() instanceof ArmorModifier) {
                source.sendSuccess(() -> Component.literal(String.format("%s: %.0f°C, от жары: %.0f°C",
                        step.modifier().name(), ArmorModifier.coldProtection(player), ArmorModifier.heatProtection(player))),
                        false);
                continue;
            }
            total += step.contribution();
            if (step.modifier() instanceof LimitModifier) {
                continue;
            }
            source.sendSuccess(() -> Component.literal(String.format("%s: %+.1f°C", step.modifier().name(), step.contribution())),
                    false);
        }
        final float finalTotal = total;
        source.sendSuccess(() -> Component.literal(String.format("Итого: %.1f°C", finalTotal))
                .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int toggleCommand(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        boolean enabled = PlayerData.isEnabled(target);
        boolean now = !enabled;
        PlayerData.setEnabled(target, now);
        if (!now) {
            removeState(target);
            target.setTicksFrozen(0);
            target.setRemainingFireTicks(0);
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Температура для игрока "
                + target.getGameProfile().name() + (now ? " включена" : " выключена")), true);
        return 1;
    }

    private static int setCommand(CommandContext<CommandSourceStack> ctx, ServerPlayer target, double value) {
        PlayerData.setManualTemperature(target, (float) value);
        ctx.getSource().sendSuccess(() -> Component.literal("Установлена температура игрока "
                + target.getGameProfile().name() + ": " + String.format("%.1f°C", value)), true);
        return 1;
    }

    private static int resetCommand(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        PlayerData.setManualTemperature(target, Float.NaN);
        ctx.getSource().sendSuccess(() -> Component.literal("Температура игрока "
                + target.getGameProfile().name() + " сброшена"), true);
        return 1;
    }

    private static int reloadCommand(CommandContext<CommandSourceStack> ctx) {
        Config.reload();
        NoiseModifier.clearCaches();
        HouseModifier.clearCaches();
        BlockModifier.clearCaches();
        ctx.getSource().sendSuccess(() -> Component.literal("Конфиг перезагружен"), true);
        return 1;
    }

    private static void updateBossBar(ServerPlayer player, float temp) {
        ServerBossEvent bar = BOSS_BARS.computeIfAbsent(player, p -> {
            ServerBossEvent b = new ServerBossEvent(p.getUUID(), Component.literal("Температура"),
                    BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);
            b.addPlayer(p);
            return b;
        });
        float minTemp = (float) Config.NOISE_TEMP_MIN.getAsDouble() * (float) Config.NOISE_SCALE.getAsDouble()
                + (float) Config.NOISE_OFFSET.getAsDouble();
        float maxTemp = (float) Config.NOISE_TEMP_MAX.getAsDouble() * (float) Config.NOISE_SCALE.getAsDouble()
                + (float) Config.NOISE_OFFSET.getAsDouble();
        float progress = maxTemp <= minTemp ? 0.5f : (temp - minTemp) / (maxTemp - minTemp);
        bar.setProgress(Mth.clamp(progress, 0.0f, 1.0f));
        BossEvent.BossBarColor color = barColor(temp);
        bar.setColor(color);
        bar.setName(Component.literal(String.format("Температура: %.1f°C", temp)).withStyle(barFormat(color)));
    }

    private static ChatFormatting barFormat(BossEvent.BossBarColor color) {
        return switch (color) {
            case BLUE -> ChatFormatting.BLUE;
            case RED -> ChatFormatting.RED;
            case YELLOW -> ChatFormatting.YELLOW;
            case PINK -> ChatFormatting.LIGHT_PURPLE;
            case PURPLE -> ChatFormatting.DARK_PURPLE;
            case WHITE -> ChatFormatting.WHITE;
            default -> ChatFormatting.GREEN;
        };
    }

    private static BossEvent.BossBarColor barColor(float temp) {
        if (temp <= -1.0f) {
            return BossEvent.BossBarColor.BLUE;
        }
        if (temp >= 60.0f) {
            return BossEvent.BossBarColor.RED;
        }
        if (temp >= 35.0f) {
            return BossEvent.BossBarColor.YELLOW;
        }
        return BossEvent.BossBarColor.GREEN;
    }

    private static void removeState(ServerPlayer player) {
        ServerBossEvent bar = BOSS_BARS.remove(player);
        if (bar != null) {
            bar.removePlayer(player);
        }
        DAMAGE_TICKS.remove(player);
        NoiseModifier.reset(player);
        HouseModifier.reset(player);
        BlockModifier.reset(player);
    }

    private static boolean isDisabledDimension(ServerLevel level) {
        Identifier dim = level.dimension().identifier();
        if (!Config.ENABLE_NETHER.getAsBoolean() && dim.equals(Identifier.withDefaultNamespace("the_nether"))) {
            return true;
        }
        if (!Config.ENABLE_END.getAsBoolean() && dim.equals(Identifier.withDefaultNamespace("the_end"))) {
            return true;
        }
        String str = dim.toString();
        for (String s : Config.DISABLED_DIMENSIONS.get()) {
            if (s.equals(str)) {
                return true;
            }
        }
        return false;
    }
}
