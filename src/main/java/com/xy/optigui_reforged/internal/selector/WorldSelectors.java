package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.filter.ConjunctionFilter;
import com.xy.optigui_reforged.filter.ContainingFilter;
import com.xy.optigui_reforged.filter.DisjunctionFilter;
import com.xy.optigui_reforged.filter.EqualityFilter;
import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.PreProcessorFilter;
import com.xy.optigui_reforged.filter.Unit;
import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.selector.ISelector;
import com.xy.optigui_reforged.util.NumberOrRange;
import com.xy.optigui_reforged.util.RegistryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Selectors reading the world, the date, the interaction itself and villagers: biome, large chest, date, texture,
 * hand, villager profession and type, and the player's biome and height.
 */
final class WorldSelectors {
    private WorldSelectors() {
    }

    static class BiomeSelector extends AbstractListSelector<ResourceLocation> {
        @Override
        protected ResourceLocation parseSelector(String selector) {
            return ResourceLocation.tryParse(selector);
        }

        @Override
        protected void parseFailed(Collection<String> invalidSelectors) {
            throw invalid("Invalid biome identifiers: ", invalidSelectors);
        }

        @Override
        protected IFilter<Interaction, ?> createListFilter(Collection<ResourceLocation> parsedSelectors) {
            return PreProcessorFilter.nullGuarded(
                    this::transformInteraction,
                    "Get interaction biome",
                    null,
                    new ContainingFilter<>(parsedSelectors)
            );
        }

        @Override
        protected ResourceLocation transformInteraction(Interaction interaction) {
            Interaction.Data data = interaction.data();
            BlockPos pos = NumberSelectors.targetPos(data);
            return pos == null ? null : RegistryUtil.getBiomeId(data.world(), pos);
        }
    }

    static final class PlayerBiomeSelector extends BiomeSelector {
        @Override
        protected ResourceLocation transformInteraction(Interaction interaction) {
            Interaction.Data data = interaction.data();
            return RegistryUtil.getBiomeId(data.world(), data.player().blockPosition());
        }
    }

    static final class PlayerHeightSelector extends NumberSelectors.HeightSelector {
        @Override
        protected Integer transformInteraction(Interaction interaction) {
            return interaction.data().player().blockPosition().getY();
        }
    }

    static final class LargeChestSelector implements ISelector {
        @Override
        public IFilter<Interaction, ?> createFilter(String selector) {
            return PreProcessorFilter.nullGuarded(
                    LargeChestSelector::isChestLarge,
                    "Check if chest is large",
                    null,
                    new EqualityFilter<>(Util.toBooleanStrict(selector))
            );
        }

        private static Boolean isChestLarge(Interaction interaction) {
            if (!(interaction.data().blockEntity() instanceof ChestBlockEntity chest)) return null;
            BlockState state = interaction.data().world().getBlockState(chest.getBlockPos());
            if (!state.hasProperty(ChestBlock.TYPE)) return false;
            return state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
        }

        @Override
        public String getRawSelector(Interaction interaction) {
            Boolean large = isChestLarge(interaction);
            return large == null ? null : large.toString();
        }
    }

    record MonthDay(Month month, NumberOrRange day) {
    }

    static final class DateSelector extends AbstractListSelector<MonthDay> {
        private static LocalDate today() {
            return LocalDate.now();
        }

        @Override
        protected MonthDay parseSelector(String selector) {
            String[] parts = selector.split("@", -1);
            if (parts.length == 1) {
                Month month = getMonth(parts[0]);
                return month == null ? null : new MonthDay(month, null);
            }
            if (parts.length == 2) {
                Month month = getMonth(parts[0]);
                if (month == null) return null;
                return new MonthDay(month, NumberOrRange.tryParse(parts[1]));
            }
            return null;
        }

        @Override
        protected void parseFailed(Collection<String> invalidSelectors) {
            throw invalid("Invalid dates: ", invalidSelectors);
        }

        @Override
        protected IFilter<Interaction, ?> createListFilter(Collection<MonthDay> parsedSelectors) {
            List<IFilter<Interaction, ?>> dates = new ArrayList<>(parsedSelectors.size());
            for (MonthDay date : parsedSelectors) {
                IFilter<Interaction, Unit> monthFilter = PreProcessorFilter.nullGuarded(
                        interaction -> today().getMonth(),
                        "Get month",
                        null,
                        new EqualityFilter<>(date.month())
                );
                if (date.day() == null) {
                    dates.add(monthFilter);
                    continue;
                }
                dates.add(new ConjunctionFilter<Interaction>(
                        monthFilter,
                        PreProcessorFilter.nullGuarded(
                                interaction -> today().getDayOfMonth(),
                                "Get day of month",
                                null,
                                date.day().toFilter()
                        )
                ));
            }
            return new DisjunctionFilter<>(dates);
        }

        @Override
        protected String transformInteraction(Interaction interaction) {
            LocalDate today = today();
            return today.getMonth().name().toLowerCase(Locale.ROOT) + "@" + today.getDayOfMonth();
        }

        private static Month getMonth(String monthName) {
            return switch (monthName) {
                case "jan", "january", "1" -> Month.JANUARY;
                case "feb", "february", "2" -> Month.FEBRUARY;
                case "mar", "march", "3" -> Month.MARCH;
                case "apr", "april", "4" -> Month.APRIL;
                case "may", "5" -> Month.MAY;
                case "jun", "june", "6" -> Month.JUNE;
                case "jul", "july", "7" -> Month.JULY;
                case "aug", "augustus", "8" -> Month.AUGUST;
                case "sep", "september", "9" -> Month.SEPTEMBER;
                case "oct", "october", "spooktober", "10" -> Month.OCTOBER;
                case "nov", "november", "11" -> Month.NOVEMBER;
                case "dec", "december", "12" -> Month.DECEMBER;
                default -> null;
            };
        }
    }

    static final class InteractionTextureSelector implements ISelector {
        @Override
        public IFilter<Interaction, ?> createFilter(String selector) {
            return new PreProcessorFilter<>(
                    Interaction::texture,
                    "Get interaction screen texture",
                    new EqualityFilter<>(new ResourceLocation(selector))
            );
        }

        @Override
        public String getRawSelector(Interaction interaction) {
            return interaction.texture().toString();
        }
    }

    static final class InteractionHandSelector extends AbstractListSelector<InteractionHand> {
        @Override
        protected InteractionHand parseSelector(String selector) {
            for (InteractionHand hand : InteractionHand.values()) {
                if (hand.name().toLowerCase(Locale.ROOT).equals(selector)) return hand;
            }
            return null;
        }

        @Override
        protected void parseFailed(Collection<String> invalidSelectors) {
            throw invalid("Invalid hands: ", invalidSelectors);
        }

        @Override
        protected IFilter<Interaction, ?> createListFilter(Collection<InteractionHand> parsedSelectors) {
            return new PreProcessorFilter<>(
                    (Interaction interaction) -> interaction.data().hand(),
                    "Get interacting player hand",
                    new ContainingFilter<>(parsedSelectors)
            );
        }

        @Override
        protected String transformInteraction(Interaction interaction) {
            return interaction.data().hand().name().toLowerCase(Locale.ROOT);
        }
    }

    record ProfessionLevel(ResourceLocation profession, NumberOrRange level) {
    }

    static final class VillagerProfessionSelector extends AbstractListSelector<ProfessionLevel> {
        @Override
        protected ProfessionLevel parseSelector(String selector) {
            String[] parts = selector.split("@", -1);
            if (parts.length == 1) {
                ResourceLocation profession = ResourceLocation.tryParse(parts[0]);
                return profession == null ? null : new ProfessionLevel(profession, null);
            }
            if (parts.length == 2) {
                ResourceLocation profession = ResourceLocation.tryParse(parts[0]);
                if (profession == null) return null;
                NumberOrRange level = NumberOrRange.tryParse(parts[1]);
                if (level == null) return null;
                return new ProfessionLevel(profession, level);
            }
            return null;
        }

        @Override
        protected void parseFailed(Collection<String> invalidSelectors) {
            throw invalid("Invalid villager professions: ", invalidSelectors);
        }

        @Override
        protected IFilter<Interaction, ?> createListFilter(Collection<ProfessionLevel> parsedSelectors) {
            List<IFilter<Interaction, ?>> professions = new ArrayList<>(parsedSelectors.size());
            for (ProfessionLevel selector : parsedSelectors) {
                IFilter<Interaction, Unit> professionFilter = PreProcessorFilter.nullGuarded(
                        VillagerProfessionSelector::getVillagerProfession,
                        "Get villager profession",
                        null,
                        new EqualityFilter<>(selector.profession())
                );
                if (selector.level() == null) {
                    professions.add(professionFilter);
                    continue;
                }
                professions.add(new ConjunctionFilter<Interaction>(
                        professionFilter,
                        PreProcessorFilter.nullGuarded(
                                VillagerProfessionSelector::getVillagerLevel,
                                "Get villager level",
                                null,
                                selector.level().toFilter()
                        )
                ));
            }
            return new DisjunctionFilter<>(professions);
        }

        @Override
        protected String transformInteraction(Interaction interaction) {
            if (!(interaction.data().entity() instanceof Villager)) return null;
            return getVillagerProfession(interaction) + "@" + getVillagerLevel(interaction);
        }

        private static ResourceLocation getVillagerProfession(Interaction interaction) {
            Villager villager = interaction.data().entity() instanceof Villager v ? v : null;
            return BuiltInRegistries.VILLAGER_PROFESSION.getKey(villager == null ? null : villager.getVillagerData().getProfession());
        }

        private static Integer getVillagerLevel(Interaction interaction) {
            return interaction.data().entity() instanceof Villager villager ? villager.getVillagerData().getLevel() : null;
        }
    }

    static final class VillagerTypeSelector extends AbstractListSelector<ResourceLocation> {
        @Override
        protected ResourceLocation parseSelector(String selector) {
            return ResourceLocation.tryParse(selector);
        }

        @Override
        protected void parseFailed(Collection<String> invalidSelectors) {
            throw invalid("Invalid villager types: ", invalidSelectors);
        }

        @Override
        protected IFilter<Interaction, ?> createListFilter(Collection<ResourceLocation> parsedSelectors) {
            return PreProcessorFilter.nullGuarded(
                    this::transformInteraction,
                    "Get villager type",
                    null,
                    new ContainingFilter<>(parsedSelectors)
            );
        }

        @Override
        protected ResourceLocation transformInteraction(Interaction interaction) {
            return interaction.data().entity() instanceof Villager villager
                    ? BuiltInRegistries.VILLAGER_TYPE.getKey(villager.getVillagerData().getType())
                    : null;
        }
    }
}
