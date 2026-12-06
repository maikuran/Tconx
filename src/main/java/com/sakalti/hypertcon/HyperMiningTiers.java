
package com.sakalti.hypertcon;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.common.TierSortingRegistry;

public final class HyperMiningTiers {

    private HyperMiningTiers() {
    }

    public static void register() {

        ResourceLocation previous =
                new ResourceLocation("minecraft", "netherite");

        for (int i = 0;
             i < HyperTCon.MATERIALS.length;
             i++) {

            final int index = i;
            final String name = HyperTCon.MATERIALS[i];

            ResourceLocation id =
                    new ResourceLocation(
                            HyperTCon.MODID,
                            name
                    );

            TagKey<Block> required =
                    BlockTags.create(
                            new ResourceLocation(
                                    HyperTCon.MODID,
                                    "needs_" + name + "_tool"
                            )
                    );

            Tier tier = new Tier() {

                @Override
                public int getUses() {
                    return Integer.MAX_VALUE;
                }

                @Override
                public float getSpeed() {
                    return Float.MAX_VALUE;
                }

                @Override
                public float getAttackDamageBonus() {
                    return Float.MAX_VALUE;
                }

                @Override
                public int getLevel() {
                    return Integer.MAX_VALUE;
                }

                @Override
                public int getEnchantmentValue() {
                    return Integer.MAX_VALUE;
                }

                @Override
                public Ingredient getRepairIngredient() {

                    return Ingredient.of(
                            HyperTCon.INGOTS[index].get()
                    );
                }

                @Override
                public TagKey<Block> getTag() {
                    return required;
                }
            };

            TierSortingRegistry.registerTier(
                    tier,
                    id,
                    List.of(previous),
                    List.of()
            );

            previous = id;
        }
    }
}
