package dev.lumenmp.uhc.menu.numeric;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.uhc.util.TimeFormat;
import org.bukkit.Material;

import java.time.Duration;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

public record NumericSetting(
        TranslationKey key,
        Material icon,
        Material border,
        IntSupplier value,
        IntConsumer update,
        IntFunction<String> format,
        int unitsPerItem,
        int smallStep,
        int mediumStep,
        int largeStep) {

    public static NumericSetting duration(
            final TranslationKey key,
            final Material icon,
            final Material border,
            final IntSupplier value,
            final IntConsumer update,
            final int unitsPerItem,
            final int smallStep,
            final int mediumStep,
            final int largeStep) {
        return new NumericSetting(
                key,
                icon,
                border,
                value,
                update,
                seconds -> TimeFormat.format(Duration.ofSeconds(seconds)),
                unitsPerItem,
                smallStep,
                mediumStep,
                largeStep);
    }
}
