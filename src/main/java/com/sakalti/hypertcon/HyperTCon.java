package com.sakalti.hypertcon;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(HyperTCon.MODID)
public class HyperTCon {
  public static final String MODID = "hyper_tcon";
  public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
  public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
  public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
  public static final String[] MATERIALS = {"crimsonium","sunmetal","xanthica","bloomgreen","cyansteel","neptunium","violedium","supremium"};
  public static final int[] COLORS = {0xFFB51F36,0xFFFFD45A,0xFFE6B8FF,0xFF53D65C,0xFF35D9D0,0xFF267BCE,0xFFA64CFF,0xFFFF315F};
  @SuppressWarnings("unchecked") public static final RegistryObject<Item>[] INGOTS = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Item>[] NUGGETS = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Item>[] CHUNKS = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Block>[] STORAGE = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Block>[] ORES = new RegistryObject[8];
  public static final RegistryObject<Item> STAR_CHUNK = ITEMS.register("nether_star_chunk", () -> new Item(new Item.Properties().stacksTo(16)));
  public static final RegistryObject<CreativeModeTab> TAB = TABS.register("materials", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.hyper_tcon.materials")).icon(() -> new ItemStack(INGOTS[7].get())).build());

  public HyperTCon() {
    IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
    for (int i=0;i<8;i++) {
      final String id=MATERIALS[i]; final int idx=i;
      INGOTS[i]=ITEMS.register(id+"_ingot",()->new Item(new Item.Properties()));
      NUGGETS[i]=ITEMS.register(id+"_nugget",()->new Item(new Item.Properties()));
      CHUNKS[i]=ITEMS.register(id+"_chunk",()->new Item(new Item.Properties().stacksTo(16)));
      STORAGE[i]=BLOCKS.register(id+"_block",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(8.0F,1200.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(s->idx==7?15:Math.min(12,2+idx))));
      ORES[i]=BLOCKS.register(id+"_ore",()->new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(7.0F,900.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
      ITEMS.register(id+"_block",()->new BlockItem(STORAGE[idx].get(),new Item.Properties()));
      ITEMS.register(id+"_ore",()->new BlockItem(ORES[idx].get(),new Item.Properties()));
    }
    ITEMS.register(bus); BLOCKS.register(bus); TABS.register(bus);
    HyperEffects.register(bus); HyperFluids.register(bus);
    bus.addListener(this::addCreative);
    bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(HyperMiningTiers::register));
    MinecraftForge.EVENT_BUS.register(this);
  }
  private void addCreative(BuildCreativeModeTabContentsEvent e) {
    if(e.getTabKey().equals(TAB.getKey())) {
      e.accept(STAR_CHUNK);
      for(int i=0;i<8;i++){e.accept(INGOTS[i]);e.accept(NUGGETS[i]);e.accept(CHUNKS[i]);e.accept(STORAGE[i]);e.accept(ORES[i]);e.accept(HyperFluids.BUCKET[i]);}
    }
  }
  private boolean contains(Tag tag,String value) {
    if(tag==null)return false;
    if(tag instanceof StringTag s)return s.getAsString().equals(value);
    if(tag instanceof CompoundTag c){for(String k:c.getAllKeys())if(contains(c.get(k),value))return true;}
    if(tag instanceof ListTag l)for(Tag t:l)if(contains(t,value))return true;
    return false;
  }
  private int materialTier(ItemStack stack) {
    if(stack.isEmpty()||!stack.hasTag())return -1;
    int tier=-1;
    for(int i=0;i<8;i++)if(contains(stack.getTag(),MODID+":"+MATERIALS[i]))tier=i;
    return tier;
  }
  private Player findPlayer(DamageSource source) {
    Entity owner=source.getEntity();
    if(owner instanceof Player player)return player;
    Entity direct=source.getDirectEntity();
    if(direct instanceof Player player)return player;
    if(direct instanceof Projectile projectile && projectile.getOwner() instanceof Player player)return player;
    if(owner instanceof Projectile projectile && projectile.getOwner() instanceof Player player)return player;
    return null;
  }
  private int attackerTier(DamageSource source) {
    int tier=-1;
    Player player=findPlayer(source);
    if(player!=null) tier=Math.max(materialTier(player.getMainHandItem()),materialTier(player.getOffhandItem()));
    Entity direct=source.getDirectEntity();
    if(direct instanceof AbstractArrow arrow) tier=Math.max(tier,materialTier(arrow.getPickupItem()));
    return tier;
  }
  private boolean hasAbsoluteArmor(LivingEntity entity) {
    int pieces=0;
    for(EquipmentSlot slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}) {
      if(materialTier(entity.getItemBySlot(slot))==7)pieces++;
    }
    return pieces==4;
  }
  @SubscribeEvent public void onAttack(LivingAttackEvent e) {
    if(hasAbsoluteArmor(e.getEntity())) { e.setCanceled(true); e.getEntity().setHealth(e.getEntity().getMaxHealth()); e.getEntity().clearFire(); return; }
    if(attackerTier(e.getSource())>=4) e.getEntity().invulnerableTime=0;
  }
  @SubscribeEvent public void onHurt(LivingHurtEvent e) {
    LivingEntity target=e.getEntity();
    if(hasAbsoluteArmor(target)){e.setCanceled(true);target.setHealth(target.getMaxHealth());return;}
    int tier=attackerTier(e.getSource()); if(tier<0)return;
    HyperEffects.apply(target,tier,240+tier*240);
    double[] damage = {40.0D, 600.0D, 50000.0D, 5000000.0D, 2147483647.0D, 680000000000000.0D, (double)Float.MAX_VALUE, (double)Float.MAX_VALUE};
    e.setAmount((float)damage[tier]);
    target.invulnerableTime=0;
    if(tier==7) {
      target.getPersistentData().putBoolean("hyper_tcon:discard_after_loot", true);
      target.setHealth(0.0F);
      target.die(e.getSource());
      target.setHealth(0.0F);
    }
  }
  @SubscribeEvent public void onDamage(LivingDamageEvent e) {
    if(hasAbsoluteArmor(e.getEntity())) {e.setCanceled(true);e.getEntity().setHealth(e.getEntity().getMaxHealth());}
  }
  @SubscribeEvent public void onDeath(LivingDeathEvent e) {
    if(hasAbsoluteArmor(e.getEntity())) {e.setCanceled(true);e.getEntity().setHealth(e.getEntity().getMaxHealth());}
  }
  @SubscribeEvent public void onSupremiumLoot(LivingDropsEvent e) {
    LivingEntity target = e.getEntity();
    if (target.getPersistentData().getBoolean("hyper_tcon:discard_after_loot")) {
      // LivingDropsEvent is fired after vanilla/Forge has assembled the drops.
      // Discard removes the entity from its Level and prevents chunk re-save.
      target.getPersistentData().remove("hyper_tcon:discard_after_loot");
      target.discard();
    }
  }
  @SubscribeEvent public void onTick(LivingEvent.LivingTickEvent e) {
    LivingEntity entity=e.getEntity(); if(entity.level().isClientSide)return;
    if(hasAbsoluteArmor(entity)) {if(entity.getHealth()<entity.getMaxHealth())entity.setHealth(entity.getMaxHealth()); entity.clearFire(); entity.fallDistance=0; entity.removeAllEffects(); return;}
    if(entity.getPersistentData().getBoolean("hyper_tcon:locked")) {
      long until=entity.getPersistentData().getLong("hyper_tcon:lock_until");
      if(entity.level().getGameTime()<=until) {
        entity.setDeltaMovement(Vec3.ZERO); entity.hurtMarked=true;
        if(entity instanceof Mob mob){mob.setNoAi(true);mob.setTarget(null);}
      } else {
        entity.getPersistentData().remove("hyper_tcon:locked");entity.getPersistentData().remove("hyper_tcon:lock_until");
        if(entity instanceof Mob mob)mob.setNoAi(false);
      }
    }
  }
}
