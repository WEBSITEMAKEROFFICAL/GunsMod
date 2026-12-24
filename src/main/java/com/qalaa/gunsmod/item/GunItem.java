package com.qalaa.gunsmod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

public class GunItem extends Item {
    private final float damage;
    private final float range;
    private final int cooldownTicks;
    private final int pellets;
    private final float spread;
    private final float pitch;
    private final float recoil;
    private final String description;
    private final String statsLine;

    public GunItem(Properties properties, float damage, float speed, int cooldownTicks,
                   int pellets, float spread, float pitch, float recoil,
                   String description, String statsLine) {
        super(properties);
        this.damage = damage;
        this.range = speed * 12.0f;
        this.cooldownTicks = cooldownTicks;
        this.pellets = pellets;
        this.spread = spread;
        this.pitch = pitch;
        this.recoil = recoil;
        this.description = description;
        this.statsLine = statsLine;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Check for bullet in inventory (unless in Creative mode)
        boolean hasAmmo = player.getAbilities().instabuild;
        ItemStack ammoStack = ItemStack.EMPTY;
        if (!hasAmmo) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack slot = player.getInventory().getItem(i);
                if (slot.is(ModItems.BULLET)) {
                    hasAmmo = true;
                    ammoStack = slot;
                    break;
                }
            }
        }

        if (!hasAmmo) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.5f);
            return InteractionResult.FAIL;
        }

        // Camera recoil kick & hand swing animation
        player.setXRot(Math.max(-90.0f, player.getXRot() - recoil));
        player.swing(hand, true);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                ammoStack.shrink(1);
            }

            Vec3 eyePos = player.getEyePosition();
            Vec3 look = player.getLookAngle();

            // Muzzle flash & smoke particles in front of the player
            Vec3 muzzlePos = eyePos.add(look.scale(1.1));
            serverLevel.sendParticles(ParticleTypes.FLAME, muzzlePos.x, muzzlePos.y - 0.1, muzzlePos.z, 2, 0.05, 0.05, 0.05, 0.01);
            serverLevel.sendParticles(ParticleTypes.SMOKE, muzzlePos.x, muzzlePos.y - 0.1, muzzlePos.z, 3, 0.08, 0.08, 0.08, 0.02);

            for (int i = 0; i < pellets; i++) {
                Vec3 dir = look.add(
                        (level.getRandom().nextDouble() - 0.5) * spread * 0.03,
                        (level.getRandom().nextDouble() - 0.5) * spread * 0.03,
                        (level.getRandom().nextDouble() - 0.5) * spread * 0.03
                ).normalize();

                Vec3 endPos = eyePos.add(dir.scale(range));
                AABB searchBox = player.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.0);
                List<Entity> targets = level.getEntities(player, searchBox,
                        e -> e instanceof LivingEntity && e != player && e.isPickable());

                Entity hitEntity = null;
                Vec3 hitPos = endPos;
                double closestDist = range * range;

                for (Entity target : targets) {
                    var box = target.getBoundingBox().inflate(0.3);
                    var hit = box.clip(eyePos, endPos);
                    if (hit.isPresent()) {
                        double dist = eyePos.distanceToSqr(hit.get());
                        if (dist < closestDist) {
                            closestDist = dist;
                            hitEntity = target;
                            hitPos = hit.get();
                        }
                    }
                }

                // Bullet tracer particle trail
                double totalDist = eyePos.distanceTo(hitPos);
                int steps = Math.min(20, Math.max(3, (int) (totalDist / 1.5)));
                for (int s = 1; s < steps; s++) {
                    double t = (double) s / steps;
                    Vec3 p = muzzlePos.lerp(hitPos, t);
                    serverLevel.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }

                if (hitEntity != null) {
                    float finalDamage = damage;
                    // Headshot check (top 25% of target bounding box)
                    double boxHeight = hitEntity.getBoundingBox().maxY - hitEntity.getBoundingBox().minY;
                    if (hitPos.y >= hitEntity.getBoundingBox().maxY - (boxHeight * 0.25)) {
                        finalDamage *= 1.75f;
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 1.8f);
                    }
                    hitEntity.hurt(level.damageSources().playerAttack(player), finalDamage);
                    serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, hitPos.x, hitPos.y, hitPos.z, 2, 0.1, 0.1, 0.1, 0.05);
                }
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.45f, pitch);
        }

        player.getCooldowns().addCooldown(stack, cooldownTicks);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal(description).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.literal(statsLine).withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.literal("Requires: Bullet | Right-Click to Fire").withStyle(ChatFormatting.DARK_GRAY));
    }
}
