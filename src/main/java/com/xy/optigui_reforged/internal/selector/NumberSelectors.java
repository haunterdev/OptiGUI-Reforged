package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.interaction.BookExtraProperties;
import com.xy.optigui_reforged.mixin.accessor.BeaconBlockEntityAccessor;
import com.xy.optigui_reforged.mixin.accessor.BookViewScreenAccessor;
import com.xy.optigui_reforged.util.RedstoneComparatorUtil;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

/**
 * Selectors matching a number against a list of numbers and ranges: beacon level, book pages, height and comparator
 * output.
 */
final class NumberSelectors {
    private NumberSelectors() {
    }

    static final class BeaconLevelSelector extends AbstractListSelector.NumberList {
        BeaconLevelSelector() {
            super("Invalid beacon levels: ", "Get beacon level");
        }

        @Override
        protected Integer transformInteraction(Interaction interaction) {
            return interaction.data().blockEntity() instanceof BeaconBlockEntity beacon
                    ? ((BeaconBlockEntityAccessor) beacon).optigui_reforged$getLevels()
                    : null;
        }
    }

    static final class BookPageSelector extends AbstractListSelector.NumberList {
        BookPageSelector() {
            super("Invalid page numbers: ", "Get book current page");
        }

        @Override
        protected Integer transformInteraction(Interaction interaction) {
            if (interaction.data().extra() instanceof BookExtraProperties book) return book.currentPage;
            if (interaction.screen() instanceof LecternScreen lectern) {
                return ((BookViewScreenAccessor) lectern).optigui_reforged$getCurrentPage() + 1;
            }
            return null;
        }
    }

    static final class BookPageCountSelector extends AbstractListSelector.NumberList {
        BookPageCountSelector() {
            super("Invalid page count: ", "Get book page count");
        }

        @Override
        protected Integer transformInteraction(Interaction interaction) {
            if (interaction.data().extra() instanceof BookExtraProperties book) return book.pageCount;
            if (interaction.screen() instanceof LecternScreen lectern) {
                return ((BookViewScreenAccessor) lectern).optigui_reforged$getNumPages();
            }
            return null;
        }
    }

    static class HeightSelector extends AbstractListSelector.NumberList {
        HeightSelector() {
            super("Invalid height values: ", "Get interaction height");
        }

        @Override
        protected Integer transformInteraction(Interaction interaction) {
            BlockPos pos = targetPos(interaction.data());
            return pos == null ? null : pos.getY();
        }
    }

    static final class RedstoneComparatorOutputSelector extends AbstractListSelector.NumberList {
        RedstoneComparatorOutputSelector() {
            super("Invalid redstone comparator output values: ", "Get redstone comparator output");
        }

        @Override
        protected Integer transformInteraction(Interaction interaction) {
            if (interaction.screen() instanceof AbstractContainerScreen<?> screen) {
                Integer output = RedstoneComparatorUtil.getRedstoneComparatorOutput(screen.getMenu());
                if (output != null) return output;
            }
            if (interaction.screen() instanceof LecternScreen lectern) {
                return RedstoneComparatorUtil.getRedstoneComparatorOutput(lectern);
            }
            return null;
        }
    }

    /**
     * The position of the block entity or (ridden) entity interacted with, or {@code null}.
     */
    static BlockPos targetPos(Interaction.Data data) {
        if (data.blockEntity() != null) return data.blockEntity().getBlockPos();
        Entity entity = data.entityOrRiddenEntity();
        return entity == null ? null : entity.blockPosition();
    }
}
