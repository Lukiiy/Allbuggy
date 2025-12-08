package me.lukiiy.allbuggy.client;

import com.google.common.collect.Lists;
import me.lukiiy.allbuggy.Allbuggy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

@Environment(EnvType.CLIENT)
public class AllbuggyIngameConfScreen extends Screen {
    private static final Component TITLE = Component.translatable("debug.flags.title");
    private static final Component SEARCH = Component.translatable("debug.options.search").withStyle(EditBox.SEARCH_HINT_STYLE);

    private final HeaderAndFooterLayout LAYOUT = new HeaderAndFooterLayout(this, 61, 33);
    private AllbuggyIngameConfScreen.FlagList flagList;
    private EditBox searchBox;

    public AllbuggyIngameConfScreen() {
        super(TITLE);
    }

    @Override
    protected void init() {
        LinearLayout linearL = LAYOUT.addToHeader(LinearLayout.vertical().spacing(8));

        flagList = new AllbuggyIngameConfScreen.FlagList();
        int rowWidth = flagList.getRowWidth();

        LinearLayout linearL2 = LinearLayout.horizontal().spacing(8);
        linearL2.addChild(new SpacerElement(rowWidth / 3, 1));
        linearL2.addChild(new StringWidget(TITLE, font), linearL2.newCellSettings().alignVerticallyMiddle());

        searchBox = new EditBox(font, 0, 0, rowWidth / 3, 20, searchBox, SEARCH);
        searchBox.setResponder(string -> flagList.updateSearch(string));
        searchBox.setHint(SEARCH);

        linearL2.addChild(searchBox);
        linearL.addChild(linearL2, LayoutSettings::alignHorizontallyCenter);
        linearL.addChild(new MultiLineTextWidget(Component.translatable("debug.options.warning"), this.font).setMaxWidth(rowWidth).setCentered(true).setColor(-2142128), LayoutSettings::alignHorizontallyCenter);
        LAYOUT.addToContents(flagList);

        LinearLayout linearL3 = LAYOUT.addToFooter(LinearLayout.horizontal().spacing(8));
        linearL3.addChild(new StringWidget(Component.translatable("debug.flags.restart"), font), linearL2.newCellSettings().alignVerticallyMiddle());
        linearL3.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(60).build());

        LAYOUT.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(new DebugOptionsScreen());
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(searchBox);
    }

    @Override
    protected void repositionElements() {
        LAYOUT.arrangeElements();
        if (flagList != null) flagList.updateSize(width, LAYOUT);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
    }

    @Environment(EnvType.CLIENT)
    private class FlagEntry extends ContainerObjectSelectionList.Entry<AllbuggyIngameConfScreen.FlagEntry> {
        private final String flag;
        private final Component display;
        protected final List<AbstractWidget> children = Lists.newArrayList();
        private final CycleButton<Boolean> onButton;
        private final CycleButton<Boolean> offButton;

        public FlagEntry(final String flag) {
            this.flag = flag;
            this.display = Component.literal(Allbuggy.confFormat(flag));

            onButton = CycleButton.booleanBuilder(CommonComponents.OPTION_ON.copy().withColor(-2142128), CommonComponents.OPTION_ON.copy().withColor(-4539718)).displayOnlyValue().create(10, 5, 44, 16, Component.literal(flag), (cycleButton, ignored) -> this.setValue(false));
            offButton = CycleButton.booleanBuilder(CommonComponents.OPTION_OFF.copy().withColor(-1), CommonComponents.OPTION_OFF.copy().withColor(-4539718)).displayOnlyValue().create(10, 5, 44, 16, Component.literal(flag), (cycleButton, ignored) -> this.setValue(true));

            children.add(onButton);
            children.add(offButton);
            refreshEntry(Allbuggy.isFlagConfigDisabled(flag));
        }

        private void setValue(boolean disable) {
            Allbuggy.setFlagConfigDisabled(flag, disable);
            refreshEntry(disable);
        }

        private void refreshEntry(boolean isDisabled) {
            onButton.setValue(!isDisabled);
            offButton.setValue(isDisabled);
            onButton.active = isDisabled;
            offButton.active = !isDisabled;
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return children;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return children;
        }

        @Override
        public void renderContent(GuiGraphics guiGraphics, int i, int j, boolean bl, float f) {
            guiGraphics.drawString(AllbuggyIngameConfScreen.this.getFont(), display, getContentX(), getContentY() + 5, -1);

            onButton.setX(getContentX() + getContentWidth() - onButton.getWidth() - offButton.getWidth());
            offButton.setX(onButton.getX() + onButton.getWidth());
            onButton.setY(getContentY());
            offButton.setY(getContentY());

            onButton.render(guiGraphics, i, j, f);
            offButton.render(guiGraphics, i, j, f);
        }
    }

    @Environment(EnvType.CLIENT)
    private class FlagList extends ContainerObjectSelectionList<AllbuggyIngameConfScreen.FlagEntry> {
        public FlagList() {
            super(AllbuggyIngameConfScreen.this.minecraft, AllbuggyIngameConfScreen.this.width, AllbuggyIngameConfScreen.this.LAYOUT.getContentHeight(), AllbuggyIngameConfScreen.this.LAYOUT.getHeaderHeight(), 20);
            this.updateSearch("");
        }

        @Override
        public int getRowWidth() {
            return 310;
        }

        public void updateSearch(String string) {
            this.clearEntries();
            List<String> flags = Allbuggy.DEBUG_FLAGS;

            for (String flag : flags) if (flag.toLowerCase().contains(string.toLowerCase())) this.addEntry(new FlagEntry(flag));
            this.refreshScrollAmount();
        }
    }
}