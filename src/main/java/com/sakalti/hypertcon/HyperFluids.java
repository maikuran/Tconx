package com.sakalti.hypertcon;

import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.IEventBus;

public final class HyperFluids {
  public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, HyperTCon.MODID);
  public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, HyperTCon.MODID);
  public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, HyperTCon.MODID);
  public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HyperTCon.MODID);
  public static final int[] TEMPERATURES = {1450,2700,5200,9000,14000,22000,30000,36000};
  public static final String[] IDS = HyperTCon.MATERIALS;
  public static final int[] COLORS = HyperTCon.COLORS;
  @SuppressWarnings("unchecked") public static final RegistryObject<FluidType>[] TYPE = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Fluid>[] SOURCE = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Fluid>[] FLOWING = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Block>[] FLUID_BLOCK = new RegistryObject[8];
  @SuppressWarnings("unchecked") public static final RegistryObject<Item>[] BUCKET = new RegistryObject[8];
  static { for (int i=0;i<8;i++) registerFluid(i); }

  private static void registerFluid(int i) {
    final String id=IDS[i]; final int temp=TEMPERATURES[i]; final int color=COLORS[i];
    TYPE[i]=TYPES.register("molten_"+id, () -> new FluidType(FluidType.Properties.create()
        .descriptionId("fluid.hyper_tcon.molten_"+id).density(3000).viscosity(6000)
        .temperature(temp).lightLevel(i==7?15:Math.min(12,2+i))) {
      @Override public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
          @Override public ResourceLocation getStillTexture() { return new ResourceLocation(HyperTCon.MODID,"block/molten_"+id); }
          @Override public ResourceLocation getFlowingTexture() { return new ResourceLocation(HyperTCon.MODID,"block/flowing_molten_"+id); }
          @Override public int getTintColor() { return color; }
        });
      }
    });
    SOURCE[i]=FLUIDS.register("molten_"+id, () -> new ForgeFlowingFluid.Source(properties(i)));
    FLOWING[i]=FLUIDS.register("flowing_molten_"+id, () -> new ForgeFlowingFluid.Flowing(properties(i)));
    FLUID_BLOCK[i]=BLOCKS.register("molten_"+id, () -> new LiquidBlock(() -> (ForgeFlowingFluid)SOURCE[i].get(), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noCollission().strength(100.0F).noLootTable().lightLevel(s -> i==7?15:Math.min(12,2+i))));
    BUCKET[i]=ITEMS.register("molten_"+id+"_bucket", () -> new BucketItem(SOURCE[i], new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
  }
  private static ForgeFlowingFluid.Properties properties(int i) {
    return new ForgeFlowingFluid.Properties(TYPE[i], SOURCE[i], FLOWING[i]).bucket(BUCKET[i]).block(() -> (LiquidBlock)FLUID_BLOCK[i].get());
  }
  public static void register(IEventBus bus) { TYPES.register(bus); FLUIDS.register(bus); BLOCKS.register(bus); ITEMS.register(bus); }
}
