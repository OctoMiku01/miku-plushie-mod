package com.any.mikuplushie.datagen;

import com.any.mikuplushie.MikuPlushie;
import com.any.mikuplushie.registry.ModBlocks;
import com.any.mikuplushie.util.ModUtil;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class ModAdvancements extends FabricAdvancementProvider {
    private static final List<String> PLUSH_NAMES = List.of(
        "miku",
        "aiko",
        "teto",
        "akita_neru",
        "rin",
        "len",
        "konoha",
        "luka",
        "meiko",
        "gumi",
        "kaito"
    );

    public ModAdvancements(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registryLookup, Consumer<AdvancementHolder> consumer) {
        String keyPrefix = "advancements." + MikuPlushie.MOD_ID + ".";

        // ROOT ADVANCEMENT: CRAFT MIKU PLUSH
        AdvancementHolder craftMiku = Advancement.Builder.advancement()
            .rootDisplay(
                ModBlocks.MIKU_PLUSH.asItem(),
                Component.translatable(keyPrefix + "craft_miku.title"),
                Component.translatable(keyPrefix + "craft_miku.description"),
                Identifier.withDefaultNamespace("gui/advancements/backgrounds/adventure"),
                AdvancementType.TASK, true, false, true
            )
            .addCriterion("craft_miku", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.MIKU_PLUSH))
            .save(consumer, Identifier.withDefaultNamespace(MikuPlushie.MOD_ID + "/craft_miku"));

        // ADD ADVANCEMENTS FOR EACH PLUSH CHARACTER
        for (String plushName : PLUSH_NAMES) {
            if (plushName.equals("konoha") || plushName.equals("len") || plushName.equals("rin")) {
                continue;
            }

            List<Block> matchingBlocks = new ArrayList<>();
            Block baseBlock = null;
            for (Block block : ModBlocks.PLUSH_BLOCKS) {
                String blockId = ModUtil.getBlockIdFromBlock(block);
                if (ModUtil.getFirstNameFromBlockId(blockId).equals(plushName)) {
                    matchingBlocks.add(block);
                    if (blockId.equals(plushName + "_plush")) {
                        baseBlock = block;
                    }
                }
            }

            if (matchingBlocks.isEmpty()) {
                continue;
            }
            if (baseBlock == null) {
                baseBlock = matchingBlocks.getFirst();
            }

            AdvancementHolder plushMain;
            if (plushName.equals("miku")) {
                plushMain = craftMiku;
            } else {
                plushMain = Advancement.Builder.advancement()
                    .parent(craftMiku)
                    .display(
                        baseBlock.asItem(),
                        Component.translatable(keyPrefix + "craft_" + plushName + ".title"),
                        Component.translatable(keyPrefix + "craft_" + plushName + ".description"),
                        AdvancementType.TASK, true, false, false
                    )
                    .addCriterion("craft_" + plushName, InventoryChangeTrigger.TriggerInstance.hasItems(baseBlock))
                    .save(consumer, Identifier.withDefaultNamespace(MikuPlushie.MOD_ID + "/craft_" + plushName));
            }

            // CREATE COLLECTION ADVANCEMENT IF THERE ARE MORE THAN 5 VARIATIONS
            if (matchingBlocks.size() > 5) {
                Advancement.Builder plushCollection = Advancement.Builder.advancement()
                    .parent(plushMain)
                    .display(
                        baseBlock.asItem(),
                        Component.translatable(keyPrefix + "collect_" + plushName + ".title"),
                        Component.translatable(keyPrefix + "collect_" + plushName + ".description"),
                        AdvancementType.GOAL, true, false, false
                    );

                for (Block block : matchingBlocks) {
                    plushCollection.addCriterion(
                        "collect_" + ModUtil.getBlockIdFromBlock(block),
                        InventoryChangeTrigger.TriggerInstance.hasItems(block)
                    );
                }

                plushCollection.save(consumer, Identifier.withDefaultNamespace(MikuPlushie.MOD_ID + "/collect_" + plushName));
            }
        }

        // CREATE RIN AND LEN ADVANCEMENT
        Advancement.Builder.advancement()
            .parent(craftMiku)
            .display(
                ModBlocks.RIN_PLUSH.asItem(),
                Component.translatable(keyPrefix + "craft_rin_len.title"),
                Component.translatable(keyPrefix + "craft_rin_len.description"),
                AdvancementType.TASK, true, false, false
            )
            .addCriterion("craft_rin", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.RIN_PLUSH))
            .addCriterion("craft_len", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.LEN_PLUSH))
            .save(consumer, Identifier.withDefaultNamespace(MikuPlushie.MOD_ID + "/craft_rin_len"));

        // CREATE ALL PLUSHIES CHALLENGE
        Advancement.Builder allPlushies = Advancement.Builder.advancement()
            .parent(craftMiku)
            .display(
                ModBlocks.MIKU_PLUSH.asItem(),
                Component.translatable(keyPrefix + "collect_every_plush.title"),
                Component.translatable(keyPrefix + "collect_every_plush.description"),
                AdvancementType.CHALLENGE, true, true, true
            );

        for (Block block : ModBlocks.PLUSH_BLOCKS) {
            allPlushies.addCriterion(
                "has_" + ModUtil.getBlockIdFromBlock(block),
                InventoryChangeTrigger.TriggerInstance.hasItems(block)
            );
        }
        allPlushies.save(consumer, Identifier.withDefaultNamespace(MikuPlushie.MOD_ID + "/collect_every_plush"));
    }
}
