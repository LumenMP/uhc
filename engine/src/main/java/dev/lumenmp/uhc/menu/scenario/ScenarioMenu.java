package dev.lumenmp.uhc.menu.scenario;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.menu.PagedWindows;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.MenuIcons;
import dev.lumenmp.uhc.scenario.Scenario;
import dev.lumenmp.uhc.scenario.ScenarioService;
import org.bukkit.Material;
import xyz.xenondevs.invui.gui.Markers;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemProvider;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ScenarioMenu {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.MENU_KEY.append("scenario");
    private static final TranslationKey EMPTY_KEY = KEY.append("empty");
    private static final TranslationKey FILTER_KEY = KEY.append("filter");
    private static final TranslationKey STATUS_KEY = KEY.append("status");
    private static final int CENTER_CONTENT_INDEX = 10;

    private final LumenPlayer player;
    private final ScenarioService scenarioService;
    private final PagedGui<Item> gui;

    private boolean enabledOnly;

    public ScenarioMenu(
            final LumenPlayer player, final ScenarioService scenarioService, final Runnable openPreviousMenu) {
        this.player = player;
        this.scenarioService = scenarioService;
        final ItemProvider filler = MenuIcons.filler(Material.GRAY_STAINED_GLASS_PANE);
        this.gui = PagedGui.itemsBuilder()
                .setStructure(
                        "# # @ @ f @ @ # #",
                        "# x x x x x x x #",
                        "@ x x x x x x x @",
                        "# x x x x x x x #",
                        "# # < @ b @ > # #")
                .addIngredient('#', MenuIcons.filler(Material.LIME_STAINED_GLASS_PANE))
                .addIngredient('@', filler)
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('f', this.filterItem())
                .addIngredient('b', MenuButtons.previousMenu(openPreviousMenu))
                .applyPreset(MenuButtons.pagination(filler))
                .setContent(this.content())
                .build();
    }

    public void open() {
        PagedWindows.create(this.player, KEY.append("title"), this.gui).open();
    }

    private List<Item> content() {
        final Collection<Scenario> scenarios =
                this.enabledOnly ? this.scenarioService.enabledScenarios() : this.scenarioService.scenarios();
        if (scenarios.isEmpty()) {
            return this.emptyContent();
        }

        return scenarios.stream()
                .sorted(Comparator.comparing(Scenario::id))
                .map(this::scenarioItem)
                .toList();
    }

    private List<Item> emptyContent() {
        final List<Item> items =
                new ArrayList<>(Collections.nCopies(CENTER_CONTENT_INDEX, Item.simple(ItemProvider.EMPTY)));
        items.add(Item.simple(MenuIcons.icon(this.player, Material.RED_DYE, EMPTY_KEY)));
        return items;
    }

    private Item scenarioItem(final Scenario scenario) {
        return Item.builder()
                .setItemProvider(_ -> this.scenarioIcon(scenario))
                .addClickHandler((_, _) -> {
                    if (!this.scenarioService.disable(scenario)) {
                        this.scenarioService.enable(scenario);
                    }
                    this.gui.setContent(this.content());
                })
                .build();
    }

    private ItemProvider scenarioIcon(final Scenario scenario) {
        final boolean enabled = this.scenarioService.enabled(scenario);
        return MenuIcons.icon(
                        this.player,
                        scenario.icon(),
                        scenario.name(),
                        scenario.description(),
                        this.player.render(STATUS_KEY.append(enabled ? "enabled" : "disabled")))
                .setGlint(enabled);
    }

    private Item filterItem() {
        return Item.builder()
                .setItemProvider(_ -> MenuIcons.icon(
                                this.player,
                                Material.HOPPER,
                                FILTER_KEY,
                                this.player.render(FILTER_KEY.append(this.enabledOnly ? "enabled" : "all")))
                        .setGlint(this.enabledOnly))
                .addClickHandler((item, _) -> {
                    this.enabledOnly = !this.enabledOnly;
                    item.notifyWindows();
                    this.gui.setPage(0);
                    this.gui.setContent(this.content());
                })
                .build();
    }
}
