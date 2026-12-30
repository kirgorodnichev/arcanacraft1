package dev.arcana.wands.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import java.util.List;

public class MagicWandItem extends Item {
    private static final String SPELL_KEY = "ArcanaSpell";
    private static final String[] SPELLS = {
        "Fire", "Repulse", "Blast", "Ruina Recta", "Lightning", "Ice",
        "Invisibility", "Flight", "Teleport", "Heal", "Vortex", "Meteor",
        "Wither", "Knockback", "Mining Beam", "Water Breathing"
    };

    public MagicWandItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int selected = stack.getOrCreateTag().getInt(SPELL_KEY);
        if (player.isShiftKeyDown()) {
            selected = (selected + 1) % SPELLS.length;
            stack.getOrCreateTag().putInt(SPELL_KEY, selected);
            if (!level.isClientSide) player.displayClientMessage(Component.literal("Spell: " + SPELLS[selected]), true);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) cast(level, player, selected, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void cast(Level level, Player player, int spell, ItemStack wand) {
        Vec3 look = player.getLookAngle();
        Vec3 eye = player.getEyePosition();
        HitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(48)),
            ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        BlockPos target = hit.getType() == HitResult.Type.BLOCK ? ((BlockHitResult)hit).getBlockPos() : BlockPos.containing(eye.add(look.scale(12)));
        Entity aimed = findTarget(player, 24);
        switch (spell) {
            case 0 -> { // blue-flame style burst
                for (int i=1;i<=9;i++) {
                    Vec3 p = eye.add(look.scale(i * 1.25));
                    level.getEntitiesOfClass(LivingEntity.class, new AABB(p,p).inflate(1.35),
                        e -> e != player).forEach(e -> e.hurt(level.damageSources().magic(), 3.0F));
                }
                if (level instanceof ServerLevel s) s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    eye.x, eye.y, eye.z, 35, look.x*2, look.y*2, look.z*2, 0.08);
            }
            case 1 -> affectLine(level, player, look, 22, e -> e.setDeltaMovement(look.scale(2.8).add(0,0.65,0)));
            case 2 -> {
                if (aimed instanceof LivingEntity living) living.hurt(level.damageSources().magic(), 14);
                level.explode(player, target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5, 2.0F,
                    Level.ExplosionInteraction.NONE);
            }
            case 3, 14 -> destroyLine(level, player, look, spell == 3 ? 18 : 10);
            case 4 -> {
                if (level instanceof ServerLevel s) s.strikeLightning(target);
            }
            case 5 -> affectLine(level, player, look, 18, e -> {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
                e.hurt(level.damageSources().magic(), 5);
            });
            case 6 -> player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20*30, 0, false, false, false));
            case 7 -> {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20*30, 0, false, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20*30, 1, false, false, false));
                player.setDeltaMovement(player.getDeltaMovement().add(0, 0.9, 0));
            }
            case 8 -> {
                Vec3 dest = eye.add(look.scale(12));
                BlockPos safe = BlockPos.containing(dest);
                if (level.getBlockState(safe).isAir() && level.getBlockState(safe.above()).isAir())
                    player.teleportTo(dest.x, dest.y, dest.z);
            }
            case 9 -> player.heal(8);
            case 10 -> {
                List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(9), e -> e != player);
                for (LivingEntity e : nearby) e.setDeltaMovement(e.position().subtract(player.position()).normalize().scale(-1.5).add(0,0.3,0));
            }
            case 11 -> {
                level.explode(player, target.getX()+0.5, target.getY()+0.5, target.getZ()+0.5, 3.0F,
                    Level.ExplosionInteraction.NONE);
            }
            case 12 -> affectLine(level, player, look, 16, e -> e.hurt(level.damageSources().wither(), 7));
            case 13 -> affectLine(level, player, look, 16, e -> e.hurt(level.damageSources().magic(), 8));
            case 15 -> player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20*90, 0, false, false, false));
        }
        if (wand.isDamageableItem() && !wand.getItem().toString().contains("elder")) wand.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        player.getCooldowns().addCooldown(this, 12);
    }

    private Entity findTarget(Player player, double range) {
        Vec3 start = player.getEyePosition(), end = start.add(player.getLookAngle().scale(range));
        AABB box = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.5);
        EntityHitResult result = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
            player, start, end, box, e -> e != player && e.isPickable(), range*range);
        return result == null ? null : result.getEntity();
    }
    private void affectLine(Level level, Player player, Vec3 dir, double range, java.util.function.Consumer<LivingEntity> action) {
        for (int i=1;i<=range;i++) {
            Vec3 p = player.getEyePosition().add(dir.scale(i));
            level.getEntitiesOfClass(LivingEntity.class, new AABB(p,p).inflate(1.25), e -> e != player).forEach(action);
        }
    }
    private void destroyLine(Level level, Player player, Vec3 dir, int range) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && !player.isCreative()) return;
        for (int i=1;i<=range;i++) {
            BlockPos center = BlockPos.containing(player.getEyePosition().add(dir.scale(i)));
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1,-1,-1), center.offset(1,1,1))) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0 && !state.is(Blocks.BEDROCK)
                    && !state.is(Blocks.END_PORTAL) && !state.is(Blocks.END_PORTAL_FRAME)
                    && !state.is(Blocks.COMMAND_BLOCK) && !state.is(Blocks.REINFORCED_DEEPSLATE)) {
                    level.destroyBlock(pos, true, player);
                }
            }
        }
    }
}
