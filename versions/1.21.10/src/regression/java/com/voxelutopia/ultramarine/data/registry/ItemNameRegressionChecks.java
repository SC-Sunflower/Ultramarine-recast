package com.voxelutopia.ultramarine.data.registry;

import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Objects;

public final class ItemNameRegressionChecks {
    private ItemNameRegressionChecks() {
    }

    public static int run() throws IOException {
        var stream = ItemRegistry.class.getResourceAsStream("/assets/ultramarine/lang/zh_cn.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(stream, "Missing zh_cn.json"), StandardCharsets.UTF_8)) {
            var names = JsonParser.parseReader(reader).getAsJsonObject();
            var missing = new ArrayList<String>();
            var entries = ItemRegistry.ITEMS.getEntries();
            for (var holder : entries) {
                String key = holder.get().getDescriptionId();
                if (!names.has(key) || names.get(key).getAsString().codePoints()
                        .noneMatch(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN)) {
                    missing.add(key);
                }
            }
            if (!missing.isEmpty()) {
                throw new AssertionError(missing.size() + " registered items lack Chinese names, first key " + missing.getFirst());
            }
            return entries.size();
        }
    }
}
