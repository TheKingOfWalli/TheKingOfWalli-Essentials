package de.walli.essentials;

/** Ein komplettes Design: Hintergrund, Flächen, Text, Schalter, Form und Effekt. */
public record Theme(String name, int top, int bottom, int line, int tile, int hover, int accent, int text, int sub,
        int off, int knob, Theme.Effect effect, boolean round, boolean shadow) {

    public enum Effect { NONE, SNOW, SPARKLE, BUBBLES, EMBERS }

    public static final int XMAS = 2;
    public static final int ROYAL = 3;

    public static final Theme[] ALL = {
        new Theme("Nacht", 0xA0182244, 0xB0080A14, 0x60FFFFFF, 0x1CFFFFFF, 0x38FFFFFF, 0xFFFFC83D,
                0xFFFFFFFF, 0xFFB8BCC8, 0x80555566, 0xFFFFFFFF, Effect.NONE, false, true),
        new Theme("Glas", 0x38FFFFFF, 0x28000000, 0x90FFFFFF, 0x16FFFFFF, 0x34FFFFFF, 0xFF7FD8FF,
                0xFFFFFFFF, 0xFFE0E4EC, 0x60FFFFFF, 0xFFFFFFFF, Effect.NONE, true, true),
        new Theme("Weihnachten", 0xD0801018, 0xD00B4524, 0xFFE8C35A, 0x80062C17, 0xA0A81C24, 0xFFFFD65A,
                0xFFFFFFFF, 0xFFDFF5E2, 0xC0406048, 0xFFFFFFFF, Effect.SNOW, true, true),
        new Theme("Königlich", 0xD0381660, 0xD0100520, 0xFFC9A227, 0x28C9A227, 0x50C9A227, 0xFFFFC83D,
                0xFFFFF3D0, 0xFFCBB7E8, 0xC0584070, 0xFFFFF3D0, Effect.SPARKLE, false, true),
        new Theme("Ozean", 0xB00E6C8C, 0xC0041E33, 0xFF5FD3E8, 0x247FE8FF, 0x4A7FE8FF, 0xFF4DE0F0,
                0xFFFFFFFF, 0xFFB9E9F2, 0xC0205868, 0xFFFFFFFF, Effect.BUBBLES, true, true),
        new Theme("Lava", 0xC8200404, 0xD0842800, 0xFFFF7A29, 0x60000000, 0x70FF5A1F, 0xFFFF9A3A,
                0xFFFFEBD8, 0xFFFFC4A0, 0xC0603020, 0xFFFFEBD8, Effect.EMBERS, false, true),
        new Theme("Hell", 0xE8F6F8FD, 0xE8DCE2F0, 0xFF9AA4BD, 0xB0FFFFFF, 0xFFFFFFFF, 0xFF2F6BFF,
                0xFF1B2030, 0xFF555D73, 0xFFB4BAC8, 0xFF2A3045, Effect.NONE, true, false),
    };

    public static int index() {
        return Math.floorMod(Config.INSTANCE.theme, ALL.length);
    }

    public static Theme current() {
        return ALL[index()];
    }
}
