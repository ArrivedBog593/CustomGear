package com.github.arrivedbog593.customgear.config;

/**
 * How effect levels are written in Custom Gear's own tooltips ("Speed II" or
 * "Speed 2"): held effects, piece effects, set bonuses and on-eat effects.
 * <p>
 * The same three choices as Borderless Window's enchantment numerals, so a
 * player who set one finds the other familiar:
 * <ul>
 *   <li>MIXED (default): Roman numerals up to X, as vanilla writes them, and
 *       plain numbers from 11, where vanilla has no numeral left.</li>
 *   <li>ROMAN: Roman numerals at every level (XI, XII … CCLV). Consistent,
 *       but hard to read at high levels.</li>
 *   <li>ARABIC: plain numbers at every level, 1 to 10 included.</li>
 * </ul>
 * Vanilla's own enchantment and potion levels are not touched: those come
 * from the language files, not from here.
 */
public enum LevelNumerals {
    MIXED,
    ROMAN,
    ARABIC;

    /** Highest level vanilla writes as a Roman numeral. */
    private static final int VANILLA_MAX = 10;

    /** Roman numerals are only defined for 1 to 3999. */
    private static final int ROMAN_MAX = 3999;

    private static final int[] ROMAN_VALUES =
            {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS =
            {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    /** A level as this style writes it. */
    public String format(int level) {
        return switch (this) {
            case MIXED -> level <= VANILLA_MAX ? toRoman(level) : Integer.toString(level);
            case ROMAN -> toRoman(level);
            case ARABIC -> Integer.toString(level);
        };
    }

    /**
     * The Roman numeral for a level, or the plain number outside 1-3999: a
     * level of 0 or below is reachable through a careless amplifier, and
     * must not reach the loop.
     */
    private static String toRoman(int level) {
        if (level <= 0 || level > ROMAN_MAX) {
            return Integer.toString(level);
        }
        StringBuilder builder = new StringBuilder();
        int remaining = level;
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (remaining >= ROMAN_VALUES[i]) {
                builder.append(ROMAN_SYMBOLS[i]);
                remaining -= ROMAN_VALUES[i];
            }
        }
        return builder.toString();
    }
}
