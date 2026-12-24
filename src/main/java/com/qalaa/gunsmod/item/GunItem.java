package com.qalaa.gunsmod.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class GunItem extends Item {
    private final float damage;
    private final float range;
    private final int cooldownTicks;
    private final int pellets;
    private final float spread;
    private final float pitch;

    public GunItem(Properties properties, float damage, float speed, int cooldownTicks, int pellets, float spread, float pitch) {
        super(properties);
        this.damage = damage;
        this.range = speed * 12.0f;
        this.cooldownTicks = cooldownTicks;
        this.pellets = pellets;
        this.spread = spread;
        this.pitch = pitch;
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

        if (!level.isClientSide()) {
            if (!player.getAbilities().instabuild) {
                ammoStack.shrink(1);
            }

            Vec3 eyePos = player.getEyePosition();
            Vec3 look = player.getLookAngle();

            for (int i = 0; i < pellets; i++) {
                Vec3 dir = look.add(
                        (level.getRandom().nextDouble() - 0.5) * spread * 0.03,
                        (level.getRandom().nextDouble() - 0.5) * spread * 0.03,
                        (level.getRandom().nextDouble() - 0.5) * spread * 0.03
                ).normalize();

                Vec3 endPos = eyePos.add(dir.scale(range));
                AABB searchBox = player.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.0);
                List<Entity> targets = level.getEntities(player, searchBox, e -> e instanceof LivingEntity && e != player && e.isPickable());

                Entity hitEntity = null;
                double closestDist = range * range;
                for (Entity target : targets) {
                    var box = target.getBoundingBox().inflate(0.3);
                    var hit = box.clip(eyePos, endPos);
                    if (hit.isPresent()) {
                        double dist = eyePos.distanceToSqr(hit.get());
                        if (dist < closestDist) {
                            closestDist = dist;
                            hitEntity = target;
                        }
                    }
                }

                if (hitEntity != null) {
                    hitEntity.hurt(level.damageSources().playerAttack(player), damage);
                }
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.45f, pitch);
        }

        player.getCooldowns().addCooldown(stack, cooldownTicks);
        return InteractionResult.SUCCESS;
    }
}
