package com.ultraenchants.init;

import com.ultraenchants.UltraEnchantsMain;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class ModEnchantments {
    public static final ResourceKey<Enchantment> LIFESTEAL = key("lifesteal");
    public static final ResourceKey<Enchantment> THUNDERSTRIKE = key("thunderstrike");
    public static final ResourceKey<Enchantment> SOULREND = key("soulrend");
    public static final ResourceKey<Enchantment> BERSERKER = key("berserker");
    public static final ResourceKey<Enchantment> VENOM_BLADE = key("venom_blade");
    public static final ResourceKey<Enchantment> EXECUTE = key("execute");
    public static final ResourceKey<Enchantment> VAMPIRISM = key("vampirism");
    public static final ResourceKey<Enchantment> BLEED = key("bleed");
    public static final ResourceKey<Enchantment> GRAVITON = key("graviton");
    public static final ResourceKey<Enchantment> INFERNO = key("inferno");
    public static final ResourceKey<Enchantment> SNIPER = key("sniper");
    public static final ResourceKey<Enchantment> EXPLOSIVE_ARROW = key("explosive_arrow");
    public static final ResourceKey<Enchantment> CHAIN_LIGHTNING = key("chain_lightning");
    public static final ResourceKey<Enchantment> HOMING = key("homing");
    public static final ResourceKey<Enchantment> WITHER_ARROW = key("wither_arrow");
    public static final ResourceKey<Enchantment> ICESHOT = key("iceshot");
    public static final ResourceKey<Enchantment> MULTISHOT_PLUS = key("multishot_plus");
    public static final ResourceKey<Enchantment> BOUNCE = key("bounce");
    public static final ResourceKey<Enchantment> THORNS_PLUS = key("thorns_plus");
    public static final ResourceKey<Enchantment> GUARDIAN = key("guardian");
    public static final ResourceKey<Enchantment> ANGEL = key("angel");
    public static final ResourceKey<Enchantment> MAGNET = key("magnet");
    public static final ResourceKey<Enchantment> SPEED_BOOST = key("speed_boost");
    public static final ResourceKey<Enchantment> IRONHIDE = key("ironhide");
    public static final ResourceKey<Enchantment> REFLECT = key("reflect");
    public static final ResourceKey<Enchantment> WITHER_PROOF = key("wither_proof");
    public static final ResourceKey<Enchantment> UNDYING_PLUS = key("undying_plus");
    public static final ResourceKey<Enchantment> VEINMINER = key("veinminer");
    public static final ResourceKey<Enchantment> SMELTING = key("smelting");
    public static final ResourceKey<Enchantment> MAGNETIC_PICK = key("magnetic_pick");
    public static final ResourceKey<Enchantment> EXPLOSIVE_MINE = key("explosive_mine");
    public static final ResourceKey<Enchantment> LUMBER = key("lumber");
    public static final ResourceKey<Enchantment> REPLANT = key("replant");
    public static final ResourceKey<Enchantment> TITAN_PICK = key("titan_pick");
    public static final ResourceKey<Enchantment> SPRING = key("spring");
    public static final ResourceKey<Enchantment> LAVA_WALKER = key("lava_walker");
    public static final ResourceKey<Enchantment> DASH = key("dash");
    public static final ResourceKey<Enchantment> ANTI_GRAVITY = key("anti_gravity");
    public static final ResourceKey<Enchantment> CURSE_DECAY = key("curse_decay");
    public static final ResourceKey<Enchantment> SOULBOUND = key("soulbound");

    private ModEnchantments() {
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(
                Registries.ENCHANTMENT,
                Identifier.fromNamespaceAndPath(UltraEnchantsMain.MOD_ID, path)
        );
    }

    public static int getLevel(Level level, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return EnchantmentHelper.getItemEnchantmentLevel(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment),
                stack
        );
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ModEnchantments::afterDamage);
        ServerTickEvents.END_LEVEL_TICK.register(ModEnchantments::onLevelTick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(ModEnchantments::allowDamage);
    }

    private static void afterDamage(LivingEntity target, DamageSource source, float baseDamage, float damageTaken, boolean blocked) {
        if (blocked || damageTaken <= 0) {
            return;
        }

        if (source.getEntity() instanceof ServerPlayer attacker && source.getDirectEntity() == attacker) {
            applyMeleeEffects(attacker, target, damageTaken);
        }
    }

    private static void applyMeleeEffects(ServerPlayer attacker, LivingEntity target, float damageTaken) {
        ServerLevel level = (ServerLevel) attacker.level();
        ItemStack weapon = attacker.getMainHandItem();

        int lifesteal = getLevel(level, weapon, LIFESTEAL);
        if (lifesteal > 0) {
            attacker.heal(damageTaken * 0.05f * lifesteal);
        }

        int vampirism = getLevel(level, weapon, VAMPIRISM);
        if (vampirism > 0) {
            attacker.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60 + 40 * vampirism, vampirism - 1));
        }

        int venom = getLevel(level, weapon, VENOM_BLADE);
        if (venom > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100 * venom, venom - 1));
        }

        int bleed = getLevel(level, weapon, BLEED);
        if (bleed > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60 * bleed, bleed - 1));
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + 1, target.getZ(),
                    8, 0.3, 0.3, 0.3, 0.1);
        }

        int inferno = getLevel(level, weapon, INFERNO);
        if (inferno > 0) {
            target.igniteForSeconds(4 * inferno);
        }

        int graviton = getLevel(level, weapon, GRAVITON);
        if (graviton > 0) {
            target.push(attacker.getLookAngle().x * 0.45 * graviton,
                    0.4 * graviton,
                    attacker.getLookAngle().z * 0.45 * graviton);
        }

        int berserker = getLevel(level, weapon, BERSERKER);
        if (berserker > 0 && attacker.getHealth() / attacker.getMaxHealth() < 0.5f) {
            float healthRatio = attacker.getHealth() / attacker.getMaxHealth();
            float extraDamage = damageTaken * (0.5f - healthRatio) * 0.4f * berserker;
            if (extraDamage > 0) {
                target.hurt(level.damageSources().magic(), extraDamage);
            }
        }

        int execute = getLevel(level, weapon, EXECUTE);
        if (execute > 0 && target.isAlive() && target.getHealth() / target.getMaxHealth() < 0.25f) {
            target.hurt(level.damageSources().magic(), damageTaken * 0.5f * execute);
        }

        int soulrend = getLevel(level, weapon, SOULREND);
        if (soulrend > 0 && (target.getType().builtInRegistryHolder().is(net.minecraft.tags.EntityTypeTags.UNDEAD) || target instanceof Player)) {
            target.hurt(level.damageSources().magic(), 1.5f * soulrend);
        }

        int thunderstrike = getLevel(level, weapon, THUNDERSTRIKE);
        if (thunderstrike > 0 && level.getRandom().nextFloat() < 0.1f * thunderstrike) {
            ResourceKey<EntityType<?>> lightningKey = ResourceKey.create(
                    Registries.ENTITY_TYPE,
                    Identifier.fromNamespaceAndPath("minecraft", "lightning_bolt")
            );
            EntityType<?> lightningType = level.registryAccess()
                    .lookupOrThrow(Registries.ENTITY_TYPE)
                    .getOrThrow(lightningKey)
                    .value();
            Entity createdLightning = lightningType.create(level, EntitySpawnReason.TRIGGERED);
            if (createdLightning instanceof LightningBolt lightning) {
                lightning.setPos(target.getX(), target.getY(), target.getZ());
                lightning.setCause(attacker);
                level.addFreshEntity(lightning);
            }
        }
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.FALL)
                && entity instanceof Player player
                && getLevel(player.level(), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET), ANTI_GRAVITY) > 0) {
            return false;
        }

        if (source.is(net.minecraft.world.damagesource.DamageTypes.WITHER)) {
            for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                if (getLevel(entity.level(), entity.getItemBySlot(slot), WITHER_PROOF) > 0) {
                    return false;
                }
            }
        }

        return true;
    }

    private static void onLevelTick(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            applyPassiveEffects(level, player);
        }
    }

    private static void applyPassiveEffects(ServerLevel level, ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);

        applyEffect(player, MobEffects.SPEED, getLevel(level, boots, SPEED_BOOST));
        applyEffect(player, MobEffects.JUMP_BOOST, getLevel(level, boots, SPRING));
        applyEffect(player, MobEffects.RESISTANCE, getLevel(level, chest, IRONHIDE));

        int angel = getLevel(level, chest, ANGEL);
        if (angel > 0 && player.isCrouching() && player.fallDistance > 0) {
            applyEffect(player, MobEffects.SLOW_FALLING, angel);
        }

        int magnet = getLevel(level, chest, MAGNET);
        if (magnet > 0) {
            attractNearbyItems(level, player, 4 + 2 * magnet);
        }
    }

    private static void applyEffect(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int level) {
        if (level <= 0) {
            return;
        }

        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getAmplifier() < level - 1 || current.getDuration() <= 2) {
            player.addEffect(new MobEffectInstance(effect, 40, level - 1, true, false));
        }
    }

    private static void attractNearbyItems(ServerLevel level, ServerPlayer player, double radius) {
        AABB bounds = player.getBoundingBox().inflate(radius);
        for (net.minecraft.world.entity.item.ItemEntity item : level.getEntitiesOfClass(
                net.minecraft.world.entity.item.ItemEntity.class, bounds, candidate -> candidate.isAlive())) {
            if (item.getOwner() != null && !player.getUUID().equals(item.getOwner())) {
                continue;
            }

            var direction = player.position().subtract(item.position());
            if (direction.lengthSqr() < 0.25) {
                continue;
            }

            item.setDeltaMovement(item.getDeltaMovement().add(direction.normalize().scale(0.08)));
        }
    }
}
