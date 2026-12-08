package com.mahghuuuls.mainhandwizardry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MixinConfigTest {

    private static final Path RESOURCES_ROOT = Paths.get("src", "main", "resources");
    private static final Path CLIENT_MIXIN_JAVA_ROOT =
            Paths.get("src", "main", "java", "com", "mahghuuuls", "mainhandwizardry", "mixin", "client");

    @Test
    void coreMixinConfigIsolatesAllClientMixins() throws IOException {
        JsonObject root = readJson(RESOURCES_ROOT.resolve("mixins.mainhandwizardry.json"));
        assertTrue(root.get("required").getAsBoolean());

        Set<String> commonMixins = readStringSet(root.getAsJsonArray("mixins"));
        Set<String> serverMixins = readStringSet(root.getAsJsonArray("server"));
        Set<String> clientMixins = readStringSet(root.getAsJsonArray("client"));

        assertTrue(commonMixins.contains("ItemWandMixin"));
        assertTrue(commonMixins.contains("PacketControlInputMixin"));
        assertTrue(commonMixins.contains("PacketSpellQuickAccessMixin"));

        int clientFiles = 0;
        try (Stream<Path> files = Files.list(CLIENT_MIXIN_JAVA_ROOT)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                clientFiles++;
                String className = file.getFileName().toString().replace(".java", "");
                String entry = "client." + className;
                assertTrue(clientMixins.contains(entry), "Missing client mixin entry: " + entry);
            }
        }
        assertTrue(clientFiles >= 2, "Expected at least 2 client mixin classes");

        for (String name : commonMixins) {
            assertFalse(name.startsWith("client."), "Client mixin found in common mixins: " + name);
        }
        for (String name : serverMixins) {
            assertFalse(name.startsWith("client."), "Client mixin found in server mixins: " + name);
        }
    }

    @Test
    void ancientSpellcraftMixinConfigIsOptionalAndWiredInLoader() throws IOException {
        JsonObject root = readJson(RESOURCES_ROOT.resolve("mixins.mainhandwizardry.ancientspellcraft.json"));
        assertFalse(root.get("required").getAsBoolean(), "Optional Ancient Spellcraft mixin config must not be required");

        Set<String> mixins = readStringSet(root.getAsJsonArray("mixins"));
        assertTrue(mixins.contains("PacketSelectRadialItemSpellMixin"));

        List<String> loaderConfigs = new MainHandWizardryLateMixinLoader().getMixinConfigs();
        assertTrue(loaderConfigs.contains(MainHandWizardryLateMixinLoader.CORE_MIXIN_CONFIG));
        assertTrue(loaderConfigs.contains(MainHandWizardryLateMixinLoader.ANCIENT_SPELLCRAFT_MIXIN_CONFIG));
    }

    private static JsonObject readJson(Path path) throws IOException {
        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        return new JsonParser().parse(content).getAsJsonObject();
    }

    private static Set<String> readStringSet(JsonArray array) {
        Set<String> values = new HashSet<>();
        if (array != null) {
            for (JsonElement element : array) {
                values.add(element.getAsString());
            }
        }
        return values;
    }
}
