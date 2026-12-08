package de.pasuki.colorful_redstone;

import net.minecraft.resources.Identifier;

public final class ColorfulRedstone {
    public static final String MOD_ID = "colorful_redstone";

    private ColorfulRedstone() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
