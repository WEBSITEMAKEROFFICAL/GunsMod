package com.qalaa.gunsmod.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GunItem extends Item {
    private final float damage;
    private final float speed;
    private final int cooldownTicks;
    private final int pellets;
    private final float spread;
    private final float pitch;

    public GunItem(Properties properties, float damage, float speed, int cooldownTicks, int pellets, float spread, float pitch) {
        super(properties);
        this.damage = damage;
        this.speed = speed;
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

            Vec3 look = player.getLookAngle();
            for (int i = 0; i < pellets; i++) {
                Snowball projectile = new Snowball(level, player, new ItemStack(ModItems.BULLET)) {
                    @Override
                    protected void onHitEntity(net.minecraft.world.phys.EntityHitResult result) {
                        result.getEntity().hurt(this.damageSources().playerAttack(player), damage);
                        this.discard();
                    }

                    @Override
                    protected void onHitBlock(net.minecraft.world.phys.BlockHitResult result) {
                        this.discard();
                    }
                };
                projectile.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
                projectile.shoot(look.x, look.y, look.z, speed, spread);
                level.addFreshEntity(projectile);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.45f, pitch);
        }

        player.getCooldowns().addCooldown(stack, cooldownTicks);
        return InteractionResult.SUCCESS;
    }
}
