package com.ultraenchants.init;

import com.ultraenchants.UltraEnchantsMain;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public final class ModEnchantments {
    private record BreakKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private record PreBreakSnapshot(Set<UUID> itemIds, long gameTime) {
    }

    private static final Map<BreakKey, PreBreakSnapshot> PRE_BREAK_ITEMS = new HashMap<>();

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
        ServerLivingEntityEvents.ALLOW_DEATH.register(ModEnchantments::allowDeath);
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (level instanceof ServerLevel serverLevel) {
                PRE_BREAK_ITEMS.entrySet().removeIf(entry ->
                        entry.getKey().dimension().equals(serverLevel.dimension())
                                && serverLevel.getGameTime() - entry.getValue().gameTime() > 2);

                Set<UUID> itemIds = new HashSet<>();
                for (ItemEntity item : serverLevel.getEntitiesOfClass(
                        ItemEntity.class, new AABB(pos).inflate(0.25), ItemEntity::isAlive)) {
                    itemIds.add(item.getUUID());
                }
                PRE_BREAK_ITEMS.put(new BreakKey(serverLevel.dimension(), pos.immutable()),
                        new PreBreakSnapshot(itemIds, serverLevel.getGameTime()));
            }
            return true;
        });
        PlayerBlockBreakEvents.AFTER.register(ModEnchantments::afterBlockBreak);
    }

    private static void afterDamage(LivingEntity target, DamageSource source, float baseDamage, float damageTaken, boolean blocked) {
        if (blocked || damageTaken <= 0) {
            return;
        }

        if (source.getEntity() instanceof ServerPlayer attacker && source.getDirectEntity() == attacker) {
            applyMeleeEffects(attacker, target, damageTaken);
        } else if (source.getEntity() instanceof ServerPlayer shooter
                && source.getDirectEntity() instanceof AbstractArrow arrow) {
            applyProjectileEffects(shooter, arrow, target);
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
            spawnLightning(level, target, attacker);
        }
    }

    private static void applyProjectileEffects(ServerPlayer shooter, AbstractArrow arrow, LivingEntity target) {
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            return;
        }

        ServerLevel level = (ServerLevel) shooter.level();

        int explosive = getLevel(level, weapon, EXPLOSIVE_ARROW);
        if (explosive > 0) {
            level.explode(arrow, target.getX(), target.getY(), target.getZ(),
                    1.5f + 0.5f * explosive, false, Level.ExplosionInteraction.NONE);
        }

        int wither = getLevel(level, weapon, WITHER_ARROW);
        if (wither > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100 * wither, 1));
        }

        int ice = getLevel(level, weapon, ICESHOT);
        if (ice > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60 * ice, 2 + ice));
            target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60 * ice, 0));
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 1, target.getZ(),
                    20, 0.5, 0.5, 0.5, 0.1);
        }

        int sniper = getLevel(level, weapon, SNIPER);
        if (sniper > 0) {
            double distance = shooter.distanceTo(target);
            if (distance > 10) {
                target.hurt(level.damageSources().magic(), (float) (distance * 0.05 * sniper));
            }
        }

        int chain = getLevel(level, weapon, CHAIN_LIGHTNING);
        if (chain > 0) {
            int hitCount = 0;
            for (LivingEntity nearby : level.getEntitiesOfClass(
                    LivingEntity.class,
                    target.getBoundingBox().inflate(6 + 2.0 * chain),
                    entity -> entity != target && entity != shooter && entity.isAlive() && !entity.isAlliedTo(shooter))) {
                nearby.hurt(level.damageSources().magic(), 3 * chain);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        nearby.getX(), nearby.getY() + 1, nearby.getZ(), 8, 0.3, 0.5, 0.3, 0.2);
                if (++hitCount >= 3 * chain) {
                    break;
                }
            }
        }
    }

    private static void spawnLightning(ServerLevel level, LivingEntity target, ServerPlayer cause) {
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
            lightning.setCause(cause);
            level.addFreshEntity(lightning);
        }
    }

    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && attacker != entity) {
            for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                int reflect = getLevel(entity.level(), entity.getItemBySlot(slot), REFLECT);
                if (reflect > 0 && entity.getRandom().nextFloat() < 0.15f * reflect) {
                    attacker.hurt(entity.level().damageSources().magic(), amount * 0.5f);
                    return false;
                }
            }
        }

        if (source.is(net.minecraft.world.damagesource.DamageTypes.FALL)
                && entity instanceof Player player
                && getLevel(player.level(), player.getItemBySlot(EquipmentSlot.FEET), ANTI_GRAVITY) > 0) {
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

    private static boolean allowDeath(LivingEntity entity, DamageSource source, float damageAmount) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        int undying = getLevel(entity.level(), chest, UNDYING_PLUS);
        if (undying <= 0) {
            return true;
        }

        chest.shrink(1);
        entity.setHealth(Math.min(entity.getMaxHealth(), 2.0f + 4.0f * undying));
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, undying));
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, undying));
        if (undying >= 3) {
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200));
            entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
        }
        return false;
    }

    private static void onLevelTick(ServerLevel level) {
        Set<AbstractArrow> homingArrows = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            applyPassiveEffects(level, player);
            homingArrows.addAll(level.getEntitiesOfClass(
                    AbstractArrow.class,
                    player.getBoundingBox().inflate(32),
                    arrow -> arrow.isAlive() && arrow.getOwner() == player
            ));
        }

        for (AbstractArrow arrow : homingArrows) {
            steerArrow(level, arrow);
        }
    }

    private static void steerArrow(ServerLevel level, AbstractArrow arrow) {
        if (!(arrow.getOwner() instanceof ServerPlayer shooter) || arrow.getWeaponItem() == null) {
            return;
        }

        int homing = getLevel(level, arrow.getWeaponItem(), HOMING);
        if (homing <= 0) {
            return;
        }

        double radius = Math.min(8.0 * homing, 24.0);
        LivingEntity nearest = level.getEntitiesOfClass(
                        LivingEntity.class,
                        arrow.getBoundingBox().inflate(radius),
                        entity -> entity != shooter && entity.isAlive() && !entity.isAlliedTo(shooter))
                .stream()
                .min((first, second) -> Double.compare(first.distanceToSqr(arrow), second.distanceToSqr(arrow)))
                .orElse(null);
        if (nearest == null) {
            return;
        }

        var velocity = arrow.getDeltaMovement();
        double speed = velocity.length();
        if (speed == 0) {
            return;
        }

        var direction = nearest.position().add(0, nearest.getBbHeight() * 0.5, 0)
                .subtract(arrow.position())
                .normalize();
        arrow.setDeltaMovement(velocity.add(direction.scale(0.05 * homing)).normalize().scale(speed));
    }

    private static void afterBlockBreak(Level level, Player player, BlockPos pos, BlockState state,
                                        net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)
                || player.getAbilities().instabuild) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        int magnet = getLevel(serverLevel, tool, MAGNETIC_PICK);
        if (magnet > 0) {
            attractNearbyItems(serverLevel, serverPlayer, Math.min(4.0 * magnet, 16.0));
        }

        int replant = getLevel(serverLevel, tool, REPLANT);
        if (replant > 0 && state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)
                && serverLevel.getBlockState(pos.below()).is(Blocks.FARMLAND)) {
            serverLevel.setBlock(pos, crop.getStateForAge(0), 3);
        }

        int veinminer = getLevel(serverLevel, tool, VEINMINER);
        int titanPick = getLevel(serverLevel, tool, TITAN_PICK);
        int miningLimit = 8 * veinminer + 8 * titanPick;
        if (miningLimit > 0 && !state.hasBlockEntity()) {
            breakConnectedBlocks(serverLevel, serverPlayer, tool, pos, state, miningLimit, false);
        }

        int lumber = getLevel(serverLevel, tool, LUMBER);
        if (lumber > 0 && state.is(BlockTags.LOGS)) {
            breakConnectedBlocks(serverLevel, serverPlayer, tool, pos, state, 32 * lumber, true);
        }

        int smelting = getLevel(serverLevel, tool, SMELTING);
        if (smelting > 0) {
            smeltNearbyDrops(serverLevel, pos);
        }

        int explosiveMine = getLevel(serverLevel, tool, EXPLOSIVE_MINE);
        if (explosiveMine > 0) {
            serverLevel.explode(serverPlayer, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    1.0f + 0.5f * explosiveMine, false, Level.ExplosionInteraction.NONE);
        }
    }

    private static void smeltNearbyDrops(ServerLevel level, BlockPos pos) {
        PreBreakSnapshot snapshot = PRE_BREAK_ITEMS.remove(new BreakKey(level.dimension(), pos));
        if (snapshot == null) {
            return;
        }

        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(0.25),
                item -> item.isAlive() && !snapshot.itemIds().contains(item.getUUID()))) {
            ItemStack input = drop.getItem();
            var inputRecipe = new SingleRecipeInput(input);
            var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, inputRecipe, level);
            if (recipe.isEmpty()) {
                continue;
            }

            ItemStack output = recipe.get().value().assemble(inputRecipe);
            int outputCount = output.getCount() * input.getCount();
            if (!output.isEmpty() && outputCount <= output.getMaxStackSize()) {
                output.setCount(outputCount);
                drop.setItem(output);
            }
        }
    }

    private static void breakConnectedBlocks(ServerLevel level, ServerPlayer player, ItemStack tool,
                                             BlockPos origin, BlockState originState, int blockLimit,
                                             boolean includeLeaves) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(origin);
        visited.add(origin);
        int broken = 0;

        while (!queue.isEmpty() && broken < blockLimit && !tool.isEmpty()) {
            BlockPos current = queue.remove();
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                if (!visited.add(neighbor) || !level.hasChunkAt(neighbor)) {
                    continue;
                }

                BlockState neighborState = level.getBlockState(neighbor);
                boolean connected = neighborState.getBlock() == originState.getBlock()
                        || includeLeaves && neighborState.is(BlockTags.LEAVES);
                if (!connected || neighborState.hasBlockEntity() || !player.mayBuild()) {
                    continue;
                }

                if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(
                        level, player, neighbor, neighborState, level.getBlockEntity(neighbor))) {
                    continue;
                }

                if (level.destroyBlock(neighbor, true, player)) {
                    tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                    queue.add(neighbor.immutable());
                    broken++;
                    if (broken >= blockLimit || tool.isEmpty()) {
                        break;
                    }
                }
            }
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
