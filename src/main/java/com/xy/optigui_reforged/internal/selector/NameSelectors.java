package com.xy.optigui_reforged.internal.selector;

import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.PreProcessorFilter;
import com.xy.optigui_reforged.filter.RegularExpressionFilter;
import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.selector.ISelector;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;

import java.util.regex.Pattern;

/**
 * Selectors matching the custom name of the interaction target (or the player's name): literal, wildcard and regex.
 */
final class NameSelectors {
    private NameSelectors() {
    }

    private static int regexOptions(boolean ignoreCase) {
        return ignoreCase ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0;
    }

    abstract static class AbstractNameSelector implements ISelector {
        @Override
        public IFilter<Interaction, ?> createFilter(String selector) {
            return new PreProcessorFilter<>(
                    this::getInteractionTargetCustomName,
                    "Get custom name of interaction target",
                    new RegularExpressionFilter(createRegex(selector))
            );
        }

        abstract Pattern createRegex(String selector);

        protected String getInteractionTargetCustomName(Interaction interaction) {
            Interaction.Data data = interaction.data();
            Nameable target = data.blockEntity() instanceof Nameable nameable ? nameable : data.entityOrRiddenEntity();
            Component customName = target == null ? null : target.getCustomName();
            return customName != null ? customName.getString() : interaction.screen().getTitle().getString();
        }

        @Override
        public String getRawSelector(Interaction interaction) {
            return null;
        }
    }

    static class LiteralNameSelector extends AbstractNameSelector {
        @Override
        Pattern createRegex(String selector) {
            return Pattern.compile(selector, Pattern.LITERAL);
        }

        @Override
        public String getRawSelector(Interaction interaction) {
            return getInteractionTargetCustomName(interaction);
        }
    }

    static class WildcardNameSelector extends AbstractNameSelector {
        private final boolean ignoreCase;

        WildcardNameSelector(boolean ignoreCase) {
            this.ignoreCase = ignoreCase;
        }

        @Override
        Pattern createRegex(String selector) {
            return Pattern.compile(wildcardToRegex(Util.unescapeJava(selector)), regexOptions(ignoreCase));
        }

        private static String wildcardToRegex(String wildcard) {
            StringBuilder builder = new StringBuilder("^");
            for (int i = 0; i < wildcard.length(); i++) {
                char c = wildcard.charAt(i);
                switch (c) {
                    case '*' -> builder.append(".+");
                    case '?' -> builder.append(".*");
                    case '.', '\\', '+', '^', '$', '[', ']', '{', '}', '(', ')', '|', '/' -> builder.append('\\').append(c);
                    default -> builder.append(c);
                }
            }
            return builder.append('$').toString();
        }
    }

    static class RegexNameSelector extends AbstractNameSelector {
        private final boolean ignoreCase;

        RegexNameSelector(boolean ignoreCase) {
            this.ignoreCase = ignoreCase;
        }

        @Override
        Pattern createRegex(String selector) {
            return Pattern.compile(Util.unescapeJava(selector), regexOptions(ignoreCase));
        }
    }

    static final class LiteralPlayerNameSelector extends LiteralNameSelector {
        @Override
        protected String getInteractionTargetCustomName(Interaction interaction) {
            return interaction.data().player().getName().getString();
        }
    }

    static final class WildcardPlayerNameSelector extends WildcardNameSelector {
        WildcardPlayerNameSelector(boolean ignoreCase) {
            super(ignoreCase);
        }

        @Override
        protected String getInteractionTargetCustomName(Interaction interaction) {
            return interaction.data().player().getName().getString();
        }
    }

    static final class RegexPlayerNameSelector extends RegexNameSelector {
        RegexPlayerNameSelector(boolean ignoreCase) {
            super(ignoreCase);
        }

        @Override
        protected String getInteractionTargetCustomName(Interaction interaction) {
            return interaction.data().player().getName().getString();
        }
    }
}
