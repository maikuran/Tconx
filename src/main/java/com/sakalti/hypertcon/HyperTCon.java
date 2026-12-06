package com.sakalti.hypertcon;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;
import java.util.Map;

@Mod(HyperTCon.MODID)
public class HyperTCon {

    public static final String MODID = "hyper_tcon";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final String[] MATERIALS = {
            "crimsonium",
            "sunmetal",
            "xanthica",
            "bloomgreen",
            "cyansteel",
            "neptunium",
            "violedium",
            "supremium"
    };

    public static final int[] COLORS = {
            0xB52D43,
            0xFFD45A,
            0xE8D43A,
            0x45D65C,
            0x35D9D9,
            0x2468D8,
            0xA64BE0,
            0xF4F0FF
    };

    /*
     * Minecraftのダメージ値はfloatです。
     * Violediumはfloatの最大有限値を使用します。
     * Supremiumは数値ダメージではなく即死処理です。
     */
    public static final float[] DAMAGE_VALUES = {
            40.0F,
            600.0F,
            50_000.0F,
            5_000_000.0F,
            2_147_483_647.0F,
            680_000_000_000_000.0F,
            Float.MAX_VALUE,
            Float.MAX_VALUE
    };

    public static final int[] MELTING_TEMPERATURES = {
            1450,
            2700,
            4200,
            6800,
            9500,
            15000,
            24000,
            36000
    };

    public static final RegistryObject<CreativeModeTab> HYPER_TCON_TAB =
            CREATIVE_TABS.register("hyper_tcon",
                    () -> CreativeModeTab.builder()
                            .title(net.minecraft.network.chat.Component.translatable(
                                    "itemGroup.hyper_tcon"))
                            .icon(() -> INGOTS[0].get().getDefaultInstance())
                            .displayItems((parameters, output) -> {
                                for (RegistryObject<Item> item : INGOTS) {
                                    output.accept(item.get());
                                }

                                for (RegistryObject<Item> item : NUGGETS) {
                                    output.accept(item.get());
                                }

                                for (RegistryObject<Item> item : CHUNKS) {
                                    output.accept(item.get());
                                }

                                for (RegistryObject<Item> item : STAR_CHUNKS) {
                                    output.accept(item.get());
                                }

                                for (RegistryObject<Item> item : BLOCK_ITEMS) {
                                    output.accept(item.get());
                                }

                                for (RegistryObject<Item> item : ORE_ITEMS) {
                                    output.accept(item.get());
                                }
                            })
                            .build()
            );

    public static final RegistryObject<Item>[] INGOTS = createItemArray("ingot");
    public static final RegistryObject<Item>[] NUGGETS = createItemArray("nugget");
    public static final RegistryObject<Item>[] CHUNKS = createItemArray("chunk");
    public static final RegistryObject<Item>[] STAR_CHUNKS = createItemArray("star_chunk");

    public static final RegistryObject<Block>[] STORAGE_BLOCKS = createBlockArray("block");
    public static final RegistryObject<Block>[] ORES = createOreArray();

    public static final RegistryObject<Item>[] BLOCK_ITEMS = createBlockItemArray(STORAGE_BLOCKS);
    public static final RegistryObject<Item>[] ORE_ITEMS = createBlockItemArray(ORES);

    private static final String SUPREMIUM_KILL_MARKER =
            "hyper_tcon_supremium_kill";

    private static final String ARMOR_MARKER =
            "hyper_tcon_supremium_armor";

    private static final String ORIGINAL_INVULNERABLE_MARKER =
            "hyper_tcon_original_invulnerable";

    @SuppressWarnings("unchecked")
    private static RegistryObject<Item>[] createItemArray(String suffix) {
        RegistryObject<Item>[] result = new RegistryObject[MATERIALS.length];

        for (int i = 0; i < MATERIALS.length; i++) {
            String material = MATERIALS[i];

            result[i] = ITEMS.register(material + "_" + suffix,
                    () -> new Item(new Item.Properties()));
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private static RegistryObject<Block>[] createBlockArray(String suffix) {
        RegistryObject<Block>[] result = new RegistryObject[MATERIALS.length];

        for (int i = 0; i < MATERIALS.length; i++) {
            String material = MATERIALS[i];

            result[i] = BLOCKS.register(material + "_" + suffix,
                    () -> new Block(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(8.0F, 1200.0F)
                            .requiresCorrectToolForDrops()));
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private static RegistryObject<Block>[] createOreArray() {
        RegistryObject<Block>[] result = new RegistryObject[MATERIALS.length];

        for (int i = 0; i < MATERIALS.length; i++) {
            String material = MATERIALS[i];

            result[i] = BLOCKS.register(material + "_ore",
                    () -> new Block(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .strength(6.0F, 1200.0F)
                            .requiresCorrectToolForDrops()));
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private static RegistryObject<Item>[] createBlockItemArray(
            RegistryObject<Block>[] blocks) {

        RegistryObject<Item>[] result = new RegistryObject[blocks.length];

        for (int i = 0; i < blocks.length; i++) {
            final int index = i;

            String name;

            if (blocks == STORAGE_BLOCKS) {
                name = MATERIALS[i] + "_block";
            } else {
                name = MATERIALS[i] + "_ore";
            }

            result[index] = ITEMS.register(name,
                    () -> new BlockItem(blocks[index].get(), new Item.Properties()));
        }

        return result;
    }

    public HyperTCon() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ITEMS.register(modBus);
        BLOCKS.register(modBus);
        CREATIVE_TABS.register(modBus);

        HyperEffects.register(modBus);
        HyperFluids.register(modBus);

        modBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(HyperMiningTiers::register);
    }

    /*
     * アイテムの素材識別
     *
     * 登録名とNBTの両方を確認します。
     * TConのToolStack内部の素材情報を直接解析する処理ではありません。
     * TCon製ツールのNBT構造が異なる場合は、TCon APIに合わせた識別処理が必要です。
     */
    public static int materialTier(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return -1;
        }

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());

        if (id != null && MODID.equals(id.getNamespace())) {
            String path = id.getPath();

            for (int i = 0; i < MATERIALS.length; i++) {
                if (path.contains(MATERIALS[i])) {
                    return i;
                }
            }
        }

        CompoundTag tag = stack.getTag();

        if (tag != null) {
            int tier = findMaterialInTag(tag);

            if (tier >= 0) {
                return tier;
            }
        }

        return -1;
    }

    private static int findMaterialInTag(Tag tag) {
        if (tag instanceof CompoundTag compound) {
            for (String key : compound.getAllKeys()) {
                String lower = key.toLowerCase(Locale.ROOT);

                for (int i = 0; i < MATERIALS.length; i++) {
                    if (lower.contains(MATERIALS[i])) {
                        return i;
                    }
                }

                int result = findMaterialInTag(compound.get(key));

                if (result >= 0) {
                    return result;
                }
            }
        }

        if (tag instanceof ListTag list) {
            for (int i = 0; i < list.size(); i++) {
                int result = findMaterialInTag(list.get(i));

                if (result >= 0) {
                    return result;
                }
            }
        }

        if (tag instanceof net.minecraft.nbt.StringTag stringTag) {
            String value = stringTag.getAsString().toLowerCase(Locale.ROOT);

            for (int i = 0; i < MATERIALS.length; i++) {
                if (value.contains(MODID + ":" + MATERIALS[i])
                        || value.contains(MATERIALS[i])) {
                    return i;
                }
            }
        }

        return -1;
    }

    private static Player findPlayer(DamageSource source) {
        Entity attacker = source.getEntity();

        if (attacker instanceof Player player) {
            return player;
        }

        Entity direct = source.getDirectEntity();

        if (direct instanceof Player player) {
            return player;
        }

        if (direct != null && direct.getOwner() instanceof Player player) {
            return player;
        }

        return null;
    }

    public static int attackerTier(DamageSource source) {
        Player player = findPlayer(source);

        if (player == null) {
            return -1;
        }

        int mainHandTier = materialTier(player.getMainHandItem());
        int offHandTier = materialTier(player.getOffhandItem());

        return Math.max(mainHandTier, offHandTier);
    }

    private static boolean isSupremiumArmorPiece(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());

        if (id == null) {
            return false;
        }

        String path = id.getPath();

        return path.contains("supremium")
                && (path.contains("helmet")
                || path.contains("chestplate")
                || path.contains("leggings")
                || path.contains("boots")
                || path.contains("armor"));
    }

    public static boolean hasFullSupremiumArmor(LivingEntity entity) {
        int count = 0;

        for (ItemStack stack : entity.getArmorSlots()) {
            if (isSupremiumArmorPiece(stack)) {
                count++;
            }
        }

        return count >= 4;
    }

    private static void protectWithSupremium(LivingEntity entity) {
        if (!hasFullSupremiumArmor(entity)) {
            return;
        }

        entity.getPersistentData().putBoolean(ARMOR_MARKER, true);

        entity.setHealth(entity.getMaxHealth());

        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
        }

        entity.removeAllEffects();
    }

    private static boolean isSupremiumProtected(LivingEntity entity) {
        return hasFullSupremiumArmor(entity)
                || entity.getPersistentData().getBoolean(ARMOR_MARKER);
    }

    private static void applyTierEffects(LivingEntity target, int tier) {
        if (tier < 0 || tier >= MATERIALS.length) {
            return;
        }

        HyperEffects.apply(target, tier, 240 + tier * 240);
    }

    /*
     * 通常ダメージの受付段階。
     * Supremium防具は通常の攻撃・ダメージイベントを無効化します。
     */
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();

        if (isSupremiumProtected(target)) {
            event.setCanceled(true);
            target.setHealth(target.getMaxHealth());
            return;
        }

        int tier = attackerTier(event.getSource());

        if (tier >= 4) {
            target.invulnerableTime = 0;
        }
    }

    /*
     * ダメージ量の変更とSupremium武器の即死処理。
     */
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();

        if (isSupremiumProtected(target)) {
            event.setCanceled(true);
            target.setHealth(target.getMaxHealth());
            return;
        }

        int tier = attackerTier(event.getSource());

        if (tier < 0) {
            return;
        }

        applyTierEffects(target, tier);

        if (tier == 7) {
            target.getPersistentData().putBoolean(SUPREMIUM_KILL_MARKER, true);
            event.setAmount(Float.MAX_VALUE);
            target.setHealth(0.0F);
            return;
        }

        event.setAmount(Math.max(event.getAmount(), DAMAGE_VALUES[tier]));

        if (tier >= 4) {
            target.invulnerableTime = 0;
        }
    }

    /*
     * 最終ダメージ段階でもSupremium防具を保護します。
     */
    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();

        if (isSupremiumProtected(target)) {
            event.setCanceled(true);
            target.setHealth(target.getMaxHealth());
        }
    }

    /*
     * 死亡イベントでもSupremium防具を保護します。
     */
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();

        if (isSupremiumProtected(target)) {
            event.setCanceled(true);
            target.setHealth(target.getMaxHealth());
        }
    }

    /*
     * Supremium武器で倒したエンティティのドロップを維持します。
     *
     * ドロップ一覧は変更せず、死亡処理後にエンティティを破棄します。
     * 他MOD独自の死亡処理や復活処理まで完全に制御できるものではありません。
     */
    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();

        if (!target.getPersistentData().getBoolean(SUPREMIUM_KILL_MARKER)) {
            return;
        }

        target.getPersistentData().remove(SUPREMIUM_KILL_MARKER);

        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().execute(target::discard);
        }
    }

    /*
     * 防具装着中のHP維持。
     */
    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide) {
            return;
        }

        if (hasFullSupremiumArmor(entity)) {
            entity.getPersistentData().putBoolean(ARMOR_MARKER, true);

            if (entity.getHealth() < entity.getMaxHealth()) {
                entity.setHealth(entity.getMaxHealth());
            }

            entity.removeAllEffects();
        } else {
            entity.getPersistentData().remove(ARMOR_MARKER);
        }
    }
}
