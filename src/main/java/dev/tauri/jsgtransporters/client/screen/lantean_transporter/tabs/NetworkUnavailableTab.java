package dev.tauri.jsgtransporters.client.screen.lantean_transporter.tabs;

import java.util.function.Consumer;

import dev.tauri.jsgcore.common.registry.CoreFonts;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.LanteanTransporterGUI;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class NetworkUnavailableTab implements INetworkTab {

    protected final GridLayout layout;
    protected final Component title;
    protected final LanteanTransporterGUI baseGUI;

    public NetworkUnavailableTab(LanteanTransporterGUI baseGUI) {
        this.baseGUI = baseGUI;
        this.title = Component.translatable("gui.lantean_transporter.tab.network.unavailable")
                .withStyle(baseGUI.data.translated ? Style.EMPTY.withFont(Style.DEFAULT_FONT) : Style.EMPTY.withFont(CoreFonts.ANCIENT_FONT));
        this.layout = new GridLayout();
        createLayout();
    }

    private void createLayout() {
    }

    public LanteanTransporterGUI getBaseGUI() {
        return baseGUI;
    }

    @Override
    public Component getTabTitle() {
        return title;
    }

    @Override
    public void visitChildren(Consumer<AbstractWidget> pConsumer) {
        layout.visitWidgets(pConsumer);
    }

    @Override
    public void doLayout(ScreenRectangle pRectangle) {
        layout.arrangeElements();
        FrameLayout.alignInRectangle(layout, pRectangle, 0.5F, 0.16666667F);
    }

    @Override
    public void reloadNetwork() {
    }
}
