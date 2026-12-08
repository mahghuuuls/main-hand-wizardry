package com.mahghuuuls.mainhandwizardry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Enforces package dependency boundaries and dedicated-server client-import isolation.
 */
class ArchitectureBoundaryTest {

    private static final Path MAIN_JAVA_ROOT = Paths.get("src", "main", "java", "com", "mahghuuuls", "mainhandwizardry");

    @Test
    void packageImportBoundariesHold() throws IOException {
        List<String> violations = new ArrayList<>();
        int scannedFiles = 0;
        try (Stream<Path> files = Files.walk(MAIN_JAVA_ROOT)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                scannedFiles++;
                String relative = MAIN_JAVA_ROOT.relativize(file).toString().replace('\\', '/');
                List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
                for (String line : lines) {
                    String trimmed = line.trim();
                    checkLine(relative, trimmed, violations);
                }
            }
        }
        assertTrue(scannedFiles > 0, "Expected at least one Java source file under " + MAIN_JAVA_ROOT);
        assertTrue(violations.isEmpty(), "Architecture boundary violations:\n" + String.join("\n", violations));
    }

    private static void checkLine(String relativePath, String trimmedLine, List<String> violations) {
        boolean isClientPackage = relativePath.startsWith("mixin/client/");
        boolean isPolicyPackage = relativePath.startsWith("policy/");
        boolean isEventPackage = relativePath.startsWith("event/");
        boolean isAncientSpellcraftPackage = relativePath.startsWith("mixin/compat/ancientspellcraft/");

        // Detect both imports and fully-qualified client references in non-client code.
        if (!isClientPackage && trimmedLine.contains("net.minecraft.client.")) {
            violations.add(relativePath + ": forbidden client reference: " + trimmedLine);
        }

        if (!trimmedLine.startsWith("import ")) {
            return;
        }
        if (!isClientPackage && trimmedLine.contains(".mixin.client.")) {
            violations.add(relativePath + ": forbidden mixin.client import: " + trimmedLine);
        }
        if (isPolicyPackage && (trimmedLine.contains("org.spongepowered.asm.")
                || trimmedLine.contains("com.llamalad7.mixinextras.")
                || trimmedLine.contains("zone.rong.mixinbooter.")
                || trimmedLine.contains(".event.")
                || trimmedLine.contains(".mixin."))) {
            violations.add(relativePath + ": policy must not depend on Mixin or event packages: " + trimmedLine);
        }
        if (isEventPackage && trimmedLine.contains(".mixin.")) {
            violations.add(relativePath + ": event must not depend on mixin package: " + trimmedLine);
        }
        if (!isAncientSpellcraftPackage && (trimmedLine.contains("com.windanesz.ancientspellcraft.")
                || trimmedLine.contains(".mixin.compat.ancientspellcraft."))) {
            violations.add(relativePath + ": optional Ancient Spellcraft reference outside compat package: " + trimmedLine);
        }
    }
}
