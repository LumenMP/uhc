package dev.lumenmp.uhc;

import dev.kurai.i18n4j.TranslationKey;

import static dev.kurai.i18n4j.TranslationKey.translationKey;

public final class UltraHardcoreTranslationKeys {

    public static final TranslationKey BASE_KEY = translationKey("uhc");
    public static final TranslationKey COMMAND_KEY = BASE_KEY.append("command");
    public static final TranslationKey DEATH_KEY = BASE_KEY.append("death");
    public static final TranslationKey ITEM_KEY = BASE_KEY.append("item");
    public static final TranslationKey MENU_KEY = BASE_KEY.append("menu");
    public static final TranslationKey SCENARIO_KEY = BASE_KEY.append("scenario");
    public static final TranslationKey SIDEBAR_KEY = BASE_KEY.append("sidebar");
    public static final TranslationKey TEAM_KEY = BASE_KEY.append("team");
    public static final TranslationKey TIMER_KEY = BASE_KEY.append("timer");
    public static final TranslationKey WHITELIST_KEY = BASE_KEY.append("whitelist");

    private UltraHardcoreTranslationKeys() {}
}
