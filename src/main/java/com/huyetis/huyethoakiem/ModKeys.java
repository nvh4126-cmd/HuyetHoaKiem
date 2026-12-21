package com.huyetis.huyethoakiem;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** Phim bam cua mod (chi dung phia client). Doi phim trong Options > Controls. */
public final class ModKeys {
    public static final KeyMapping SKILL = new KeyMapping(
            "key.huyethoakiem.skill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.huyethoakiem");

    public static final KeyMapping GATE_SKILL = new KeyMapping(
            "key.huyethoakiem.gate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.huyethoakiem");

    public static final KeyMapping DOMAIN_SKILL = new KeyMapping(
            "key.huyethoakiem.domain", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.huyethoakiem");

    private ModKeys() {
    }
}
