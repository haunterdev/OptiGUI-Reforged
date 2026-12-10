package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.registry.LoadSelectorRegistry;
import com.xy.optigui_reforged.registry.SelectorRegistry;

/**
 * Registers the built-in selectors and load selectors under their keys.
 */
public final class Selectors {
    private Selectors() {
    }

    public static void registerSelectors() {
        SelectorRegistry.register("beacon.levels", new NumberSelectors.BeaconLevelSelector());

        SelectorRegistry.register("biomes", new WorldSelectors.BiomeSelector());

        SelectorRegistry.register("book.page.count", new NumberSelectors.BookPageCountSelector());
        SelectorRegistry.register("book.page.current", new NumberSelectors.BookPageSelector());

        SelectorRegistry.register("chest.large", new WorldSelectors.LargeChestSelector());

        SelectorRegistry.register("chest_boat.variants", new EntitySelectors.ChestBoatVariantSelector());

        SelectorRegistry.register("comparator.output", new NumberSelectors.RedstoneComparatorOutputSelector());

        SelectorRegistry.register("date", new WorldSelectors.DateSelector());

        SelectorRegistry.register("heights", new NumberSelectors.HeightSelector());

        SelectorRegistry.register("donkey.has_chest", new EntitySelectors.DonkeyChestSelector());
        SelectorRegistry.register("horse.has_saddle", new EntitySelectors.HorseSaddleSelector());
        SelectorRegistry.register("horse.markings", new EntitySelectors.HorseMarkingSelector());
        SelectorRegistry.register("horse.variants", new EntitySelectors.HorseVariantSelector());

        SelectorRegistry.register("llama.colors", new EntitySelectors.LlamaCarpetColorSelector());
        SelectorRegistry.register("llama.variants", new EntitySelectors.LlamaVariantSelector());

        SelectorRegistry.register("interaction.hand", new WorldSelectors.InteractionHandSelector());
        SelectorRegistry.register("interaction.texture", new WorldSelectors.InteractionTextureSelector());

        SelectorRegistry.register("name", new NameSelectors.LiteralNameSelector());
        SelectorRegistry.register("name.regex", new NameSelectors.RegexNameSelector(false));
        SelectorRegistry.register("name.regex.ignore_case", new NameSelectors.RegexNameSelector(true));
        SelectorRegistry.register("name.wildcard", new NameSelectors.WildcardNameSelector(false));
        SelectorRegistry.register("name.wildcard.ignore_case", new NameSelectors.WildcardNameSelector(true));

        SelectorRegistry.register("villager.professions", new WorldSelectors.VillagerProfessionSelector());
        SelectorRegistry.register("villager.type", new WorldSelectors.VillagerTypeSelector());

        SelectorRegistry.register("player.biomes", new WorldSelectors.PlayerBiomeSelector());
        SelectorRegistry.register("player.heights", new WorldSelectors.PlayerHeightSelector());
        SelectorRegistry.register("player.name", new NameSelectors.LiteralPlayerNameSelector());
        SelectorRegistry.register("player.name.regex", new NameSelectors.RegexPlayerNameSelector(false));
        SelectorRegistry.register("player.name.regex.ignore_case", new NameSelectors.RegexPlayerNameSelector(true));
        SelectorRegistry.register("player.name.wildcard", new NameSelectors.WildcardPlayerNameSelector(false));
        SelectorRegistry.register("player.name.wildcard.ignore_case", new NameSelectors.WildcardPlayerNameSelector(true));
    }

    public static void registerLoadSelectors() {
        LoadSelectorRegistry.register("if", new LoadSelectors.ConditionalLoadSelector());
        LoadSelectorRegistry.register("if.mods", new LoadSelectors.ModsLoadSelector());
    }
}
