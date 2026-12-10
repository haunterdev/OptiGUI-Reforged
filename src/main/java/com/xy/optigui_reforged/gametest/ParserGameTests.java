package com.xy.optigui_reforged.gametest;

import com.xy.optigui_reforged.filter.IFilter;
import com.xy.optigui_reforged.filter.Unit;
import com.xy.optigui_reforged.internal.selector.LoadSelectors;
import com.xy.optigui_reforged.internal.util.KeyValueFile;
import com.xy.optigui_reforged.internal.util.Util;
import com.xy.optigui_reforged.util.Constants;
import com.xy.optigui_reforged.util.NumberOrRange;
import com.xy.optigui_reforged.util.PathUtil;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * GameTests for the side-independent parts: the properties and ini readers, number ranges, list splitting, path
 * resolution and the mod load predicates. The screen and texture side is covered by the client scenario.
 */
@GameTestHolder(Constants.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ParserGameTests {
    private ParserGameTests() {
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) helper.fail(message);
    }

    private static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private static Unit eval(IFilter<Integer, Unit> filter, int value) {
        return filter.evaluate(value);
    }

    @GameTest(template = "empty")
    public static void propertiesFile(GameTestHelper helper) throws IOException {
        Map<String, String> props = KeyValueFile.readProperties(stream(
                "\uFEFF# comment\n! also a comment\ncontainer=chest\ntexture : ./gui/chest.png\nname=Sto\\\n  rage\nbiomes=plains   desert\nbroken line without separator\n"));
        check(helper, "chest".equals(props.get("container")), "container: " + props.get("container"));
        check(helper, "./gui/chest.png".equals(props.get("texture")), "texture: " + props.get("texture"));
        check(helper, "Storage".equals(props.get("name")), "continued name: " + props.get("name"));
        check(helper, "plains   desert".equals(props.get("biomes")), "biomes: " + props.get("biomes"));
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void iniFile(GameTestHelper helper) throws IOException {
        Map<String, Map<String, String>> ini = KeyValueFile.readIni(stream(
                "; comment\n[minecraft:chest]\nreplacement = optigui:gui/chest.png\nname = Ender\n[minecraft:chest]\nbiomes = minecraft:plains\n"));
        Map<String, String> chest = ini.get("minecraft:chest");
        check(helper, chest != null, "section missing: " + ini.keySet());
        check(helper, "optigui:gui/chest.png".equals(chest.get("replacement")), "replacement: " + chest.get("replacement"));
        check(helper, "minecraft:plains".equals(chest.get("biomes")), "merged section: " + chest);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void numberRanges(GameTestHelper helper) {
        NumberOrRange three = NumberOrRange.tryParse("3");
        NumberOrRange range = NumberOrRange.tryParse("2-4");
        NumberOrRange open = NumberOrRange.tryParse("5-");
        NumberOrRange negative = NumberOrRange.tryParse("(-10)-(-2)");
        check(helper, three != null && eval(three.toFilter(), 3) != null && eval(three.toFilter(), 4) == null, "3");
        check(helper, range != null && eval(range.toFilter(), 2) != null && eval(range.toFilter(), 4) != null
                && eval(range.toFilter(), 5) == null, "2-4");
        check(helper, open != null && eval(open.toFilter(), 500) != null && eval(open.toFilter(), 4) == null, "5-");
        check(helper, negative != null && eval(negative.toFilter(), -5) != null && eval(negative.toFilter(), 0) == null, "(-10)-(-2)");
        check(helper, NumberOrRange.tryParse("abc") == null, "abc should not parse");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void listSplitting(GameTestHelper helper) {
        List<String> parts = Util.splitIgnoreEmpty("  a \tb  c ", ' ', '\t');
        check(helper, Objects.equals(parts, List.of("a", "b", "c")), "split: " + parts);
        check(helper, Util.splitIgnoreEmpty(" \t ", ' ', '\t') == null, "blank list should be null");
        check(helper, Util.toBooleanStrict("true") && !Util.toBooleanStrict("false"), "booleans");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void pathResolution(GameTestHelper helper) {
        ResourceLocation resource = new ResourceLocation("minecraft", "optifine/gui/container/chest/chest.properties");
        ResourceLocation sibling = PathUtil.resolvePath("./chest.png", resource);
        ResourceLocation tilde = PathUtil.resolvePath("~/gui/chest.png", resource, Constants.OPTIFINE_TILDE_PATH);
        ResourceLocation absolute = PathUtil.resolvePath("minecraft:textures/gui/chest.png", resource);
        ResourceLocation relative = PathUtil.resolvePath("textures/chest.png", resource);
        ResourceLocation escape = PathUtil.resolvePath("../../../../../x.png", resource);
        check(helper, sibling != null && sibling.toString().equals("minecraft:optifine/gui/container/chest/chest.png"), "sibling: " + sibling);
        check(helper, tilde != null && tilde.toString().equals("minecraft:optifine/gui/chest.png"), "tilde: " + tilde);
        check(helper, absolute != null && absolute.toString().equals("minecraft:textures/gui/chest.png"), "absolute: " + absolute);
        check(helper, relative != null && relative.toString().equals("minecraft:optifine/gui/container/chest/textures/chest.png"), "relative: " + relative);
        check(helper, escape == null, "a path above the root must not resolve: " + escape);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void modPredicates(GameTestHelper helper) {
        LoadSelectors.ModsLoadSelector mods = new LoadSelectors.ModsLoadSelector();
        check(helper, mods.test("minecraft"), "minecraft is loaded");
        check(helper, mods.test("minecraft>=1.20 forge"), "minecraft>=1.20 and forge");
        check(helper, mods.test("minecraft=1.20.x"), "minecraft=1.20.x");
        check(helper, mods.test("minecraft~1.20.0"), "minecraft~1.20.0");
        check(helper, !mods.test("minecraft<1.20"), "minecraft<1.20 must not match");
        check(helper, !mods.test("not_a_real_mod_id"), "missing mod must not match");
        String error = null;
        try {
            mods.test("minecraft>=");
        } catch (RuntimeException e) {
            error = e.getMessage();
        }
        check(helper, error != null && error.startsWith("Invalid mod predicates: "),
                "an operator with no version is an invalid predicate: " + error);
        helper.succeed();
    }
}
