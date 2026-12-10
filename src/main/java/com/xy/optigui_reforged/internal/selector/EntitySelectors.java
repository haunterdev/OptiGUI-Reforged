package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.filter.ContainingFilter;
import com.xy.optigui_reforged.filter.EqualityFilter;
import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.PreProcessorFilter;
import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.selector.ISelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.DyeColor;

import java.util.Collection;
import java.util.Locale;
import java.util.function.Function;

/**
 * Selectors reading the entity interacted with (or ridden): horse family, llamas and chest boats.
 */
final class EntitySelectors {
    private EntitySelectors() {
    }

    private static Entity target(Interaction interaction) {
        return interaction.data().entityOrRiddenEntity();
    }

    private static <E extends Enum<E>> E enumByLowercaseName(E[] values, String name) {
        for (E value : values) {
            if (value.name().toLowerCase(Locale.ROOT).equals(name)) return value;
        }
        return null;
    }

    /**
     * A boolean selector: {@code true} or {@code false}, compared against a property of the target.
     */
    private abstract static class BooleanSelector implements ISelector {
        private final String description;

        BooleanSelector(String description) {
            this.description = description;
        }

        abstract Boolean read(Interaction interaction);

        @Override
        public IFilter<Interaction, ?> createFilter(String selector) {
            return PreProcessorFilter.nullGuarded(this::read, description, null, new EqualityFilter<>(Util.toBooleanStrict(selector)));
        }

        @Override
        public String getRawSelector(Interaction interaction) {
            Boolean value = read(interaction);
            return value == null ? null : value.toString();
        }
    }

    /**
     * A list selector matching any of the listed values of a target property.
     */
    private abstract static class ContainsSelector<T> extends AbstractListSelector<T> {
        private final String errorPrefix;
        private final String description;
        private final Function<Interaction, T> read;

        ContainsSelector(String errorPrefix, String description, Function<Interaction, T> read) {
            this.errorPrefix = errorPrefix;
            this.description = description;
            this.read = read;
        }

        @Override
        protected final void parseFailed(Collection<String> invalidSelectors) {
            throw invalid(errorPrefix, invalidSelectors);
        }

        @Override
        protected final IFilter<Interaction, ?> createListFilter(Collection<T> parsedSelectors) {
            return PreProcessorFilter.nullGuarded(read, description, null, new ContainingFilter<>(parsedSelectors));
        }

        @Override
        protected Object transformInteraction(Interaction interaction) {
            return read.apply(interaction);
        }
    }

    static final class ChestBoatVariantSelector extends ContainsSelector<Boat.Type> {
        ChestBoatVariantSelector() {
            super("Invalid chest boat variants: ", "Get chest boat variant",
                    interaction -> target(interaction) instanceof Boat boat ? boat.getVariant() : null);
        }

        @Override
        protected Boat.Type parseSelector(String selector) {
            return Boat.Type.CODEC.byName(selector);
        }
    }

    static final class DonkeyChestSelector extends BooleanSelector {
        DonkeyChestSelector() {
            super("Check if donkey has chest");
        }

        @Override
        Boolean read(Interaction interaction) {
            return target(interaction) instanceof AbstractChestedHorse donkey ? donkey.hasChest() : null;
        }
    }

    static final class HorseSaddleSelector extends BooleanSelector {
        HorseSaddleSelector() {
            super("Check if horse is saddled");
        }

        @Override
        Boolean read(Interaction interaction) {
            return target(interaction) instanceof AbstractHorse horse ? horse.isSaddled() : null;
        }
    }

    static final class HorseVariantSelector extends ContainsSelector<Variant> {
        HorseVariantSelector() {
            super("Invalid horse variants: ", "Get horse variant",
                    interaction -> target(interaction) instanceof Horse horse ? horse.getVariant() : null);
        }

        @Override
        protected Variant parseSelector(String selector) {
            return enumByLowercaseName(Variant.values(), selector);
        }

        @Override
        protected Object transformInteraction(Interaction interaction) {
            Object variant = super.transformInteraction(interaction);
            return variant == null ? null : ((Variant) variant).name().toLowerCase(Locale.ROOT);
        }
    }

    static final class HorseMarkingSelector extends ContainsSelector<Markings> {
        HorseMarkingSelector() {
            super("Invalid horse markings: ", "Get horse marking",
                    interaction -> target(interaction) instanceof Horse horse ? horse.getMarkings() : null);
        }

        @Override
        protected Markings parseSelector(String selector) {
            return enumByLowercaseName(Markings.values(), selector);
        }

        @Override
        protected Object transformInteraction(Interaction interaction) {
            Object marking = super.transformInteraction(interaction);
            return marking == null ? null : ((Markings) marking).name().toLowerCase(Locale.ROOT);
        }
    }

    static final class LlamaCarpetColorSelector extends ContainsSelector<DyeColor> {
        LlamaCarpetColorSelector() {
            // No carpet is a mismatch, because at this point, a carpet is required
            super("Invalid llama carpet colors: ", "Get llama carpet color",
                    interaction -> target(interaction) instanceof Llama llama ? llama.getSwag() : null);
        }

        @Override
        protected DyeColor parseSelector(String selector) {
            return DyeColor.byName(selector, null);
        }

        @Override
        protected Object transformInteraction(Interaction interaction) {
            Object color = super.transformInteraction(interaction);
            return color == null ? null : ((DyeColor) color).getName();
        }
    }

    static final class LlamaVariantSelector extends ContainsSelector<Llama.Variant> {
        LlamaVariantSelector() {
            super("Invalid llama variants: ", "Get llama variant",
                    interaction -> target(interaction) instanceof Llama llama ? llama.getVariant() : null);
        }

        @Override
        protected Llama.Variant parseSelector(String selector) {
            return enumByLowercaseName(Llama.Variant.values(), selector);
        }

        @Override
        protected Object transformInteraction(Interaction interaction) {
            Object variant = super.transformInteraction(interaction);
            return variant == null ? null : ((Llama.Variant) variant).getSerializedName();
        }
    }
}
