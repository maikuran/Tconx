package com.sakalti.hypertcon;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.IEventBus;

public final class HyperEffects {
  public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, HyperTCon.MODID);
  public static final String[] IDS = {"dread_lock","nerve_collapse","gravity_crush","soul_rot","void_sickness","time_fracture","blood_freeze","mind_shatter","null_pulse","absolute_despair"};
  public static final int[] COLORS = {0xA51C32,0x7423A8,0x1A223D,0x3D0A12,0x14141F,0x257B9B,0x3C86C9,0x7A3C91,0x080812,0xFF1744};
  @SuppressWarnings("unchecked") public static final RegistryObject<MobEffect>[] ALL = new RegistryObject[10];
  static {
    for (int i=0;i<10;i++) { final int index=i; ALL[i]=EFFECTS.register(IDS[i], () -> new LockEffect(COLORS[index], index)); }
  }
  public static void register(IEventBus bus) { EFFECTS.register(bus); }
  public static void apply(LivingEntity target, int tier, int duration) {
    for (RegistryObject<MobEffect> effect : ALL) target.addEffect(new MobEffectInstance(effect.get(), duration, 255, false, true, true));
    target.getPersistentData().putBoolean("hyper_tcon:locked", true);
    target.getPersistentData().putLong("hyper_tcon:lock_until", target.level().getGameTime() + duration);
    target.setDeltaMovement(Vec3.ZERO);
    target.hurtMarked = true;
  }
  private static final class LockEffect extends MobEffect {
    private final int index;
    LockEffect(int color, int index) { super(MobEffectCategory.HARMFUL, color); this.index=index; }
    @Override public boolean isDurationEffectTick(int duration, int amplifier) { return true; }
    @Override public void applyEffectTick(LivingEntity entity, int amplifier) {
      switch (index) {
        case 0 -> immobilize(entity); // Dread Lock
        case 1 -> { // Nerve Collapse
          entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 255, true, true, true));
          entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 255, true, true, true));
        }
        case 2 -> immobilize(entity); // Gravity Crush
        case 3 -> { if (entity.tickCount % 10 == 0) entity.hurt(entity.damageSources().magic(), 256.0F); } // Soul Rot
        case 4 -> { if (entity.tickCount % 5 == 0) entity.hurt(entity.damageSources().magic(), 256.0F); } // Void Sickness
        case 5 -> { immobilize(entity); entity.invulnerableTime = 0; } // Time Fracture
        case 6 -> { // Blood Freeze
          entity.clearFire();
          entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 255, true, true, true));
          if (entity.tickCount % 20 == 0) entity.hurt(entity.damageSources().magic(), 256.0F);
        }
        case 7 -> { // Mind Shatter
          entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 2, true, true, true));
          entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 40, 2, true, true, true));
        }
        case 8 -> immobilize(entity); // Null Pulse
        case 9 -> { immobilize(entity); entity.invulnerableTime = 0; entity.hurt(entity.damageSources().magic(), 256.0F); } // Absolute Despair
        default -> { }
      }
    }
    private static void immobilize(LivingEntity entity) {
      entity.setDeltaMovement(Vec3.ZERO);
      entity.hurtMarked = true;
      if (entity instanceof Mob mob) { mob.setNoAi(true); mob.setTarget(null); }
    }
  }
}
