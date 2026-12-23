package com.errenx.client;

/** True only while the lightmap is being computed, so your saved brightness is never changed. */
public final class Fullbright {
    public static boolean computingLightmap;
    private Fullbright() {}
}
