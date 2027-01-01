package dev.tauri.jsgtransporters.client.screen.lantean_transporter.tabs;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import javax.swing.text.StyleConstants;

import com.mojang.blaze3d.systems.RenderSystem;

import dev.tauri.jsgcore.client.screen.widget.ForegroundRenderable;
import dev.tauri.jsgcore.client.screen.widget.SubScreen;
import dev.tauri.jsgcore.common.registry.CoreFonts;
import dev.tauri.jsgcore.common.util.math.MathHelper;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.LanteanTransporterGUI;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import dev.tauri.jsgtransporters.common.packet.JSGTPacketHandler;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTransporterDialRequestToServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class NetworkTab implements INetworkTab {

    protected final GridLayout layout;
    protected final Component title;
    protected final LanteanTransporterGUI baseGUI;

    public Set<LanteanTransporterPos> transporters;

    protected NetworkMap map;
    protected final UUID networkId;

    public NetworkTab(LanteanTransporterGUI baseGUI, UUID networkId, String title) {
        this.baseGUI = baseGUI;
        this.networkId = networkId;
        this.title = Component.literal(title)
                .withStyle(baseGUI.data.translated ? Style.EMPTY : Style.EMPTY.withFont(CoreFonts.ANCIENT_FONT));
        this.layout = new GridLayout();
        createLayout();
        transporters = new HashSet<>();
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
        reloadNetwork();
    }

    @Override
    public void tick() {
        INetworkTab.super.tick();
        if (map != null) {
            map.tick();
        }
    }

    public void reloadNetwork() {
        transporters = baseGUI.data.reachableTransportersByNetwork.get(networkId);
        if (map != null) {
            map.reloadNetworkMap(transporters);
        }
    }

    private void createLayout() {
        if (this.transporters == null) {
            transporters = new HashSet<>();
        }
        map = new NetworkMap(0, 0, baseGUI.xInnerSize, baseGUI.yInnerSize, transporters);
        this.layout.addChild(map, 0, 0);
    }

    public class NetworkMap extends SubScreen {
        public class TransporterWidget extends AbstractWidget implements ForegroundRenderable {
            public LanteanTransporterPos info;

            public TransporterWidget(LanteanTransporterPos info) {
                super(0, 0, 20, 20,
                        Component.literal(info.getName())
                                .withStyle(NetworkTab.this.baseGUI.data.translated ? Style.EMPTY
                                        : Style.EMPTY.withFont(CoreFonts.ANCIENT_FONT)));
                this.info = info;
            }

            public void updatePosition(double scale) {
                var w = (int) (16 * MathHelper.clamp(scale / 2f, 0.5f, 1f));
                setWidth(w);
                setHeight(w);
                setX((int) (info.transporterPos.getX() * scale) - getWidth() / 2);
                setY((int) (info.transporterPos.getZ() * scale) - getHeight() / 2);
            }

            @Override
            protected void renderWidget(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
                var pos = info.transporterPos;
                this.isHovered = ((pMouseX - currentX - NetworkMap.this.getX()) >= this.getX() &&
                        (pMouseX - currentX - NetworkMap.this.getX()) < this.getX() + this.getWidth()
                        &&
                        (pMouseY - currentY - NetworkMap.this.getY()) >= this.getY() &&
                        (pMouseY - currentY - NetworkMap.this.getY()) < this.getY() + this.getHeight()
                        && NetworkMap.this.isMouseInside(pMouseX, pMouseY));
                var wh = getWidth();

                var x = (Math.max(-currentX, Math.min(-currentX + NetworkMap.this.getWidth() - getWidth(), getX())));
                var y = (Math.max(-currentY, Math.min(-currentY + NetworkMap.this.getHeight() - getHeight(), getY())));

                float outsideFactor = (x != getX()
                        || y != getY())
                                ? (float) (0.8f
                                        - (Math.min(1f,
                                                Math.sqrt((float) (x - getX()) * (float) (x - getX())
                                                        + (float) (y - getY()) * (float) (y - getY())) / 10000f)
                                                * 0.7f))
                                : 1f;

                RenderSystem.enableBlend();
                RenderSystem.setShaderColor(1, 1, 1, outsideFactor);
                    if (outsideFactor >= 1f && JSGTConfig.General.lanteanTransporterGUINameDisplayMode.get().map()) {
                    graphics.drawCenteredString(NetworkTab.this.baseGUI.getMinecraft().font, Component.literal(info.getName()).withStyle(Style.EMPTY.withFont(NetworkTab.this.baseGUI.data.translated? Style.DEFAULT_FONT
                    : CoreFonts.ANCIENT_FONT)), (int) (x + (wh / 2f)), (int) y + 3 - 2 - 7, 0xffffff);
                }
                graphics.blit(
                        JSGMapping.rl(JSGTransporters.MOD_ID, "textures/gui/lantean_transporter/transporter_blip.png"),
                        (int) x, (int) y, 0, 0.0F, 0.0F, wh, wh, wh, wh);
                RenderSystem.setShaderColor(1, 1, 1, 1);
                RenderSystem.disableBlend();
            }

            @Override
            protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {
            }

            @Override
            public boolean renderTooltips(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick,
                    boolean otherRendered) {
                if (otherRendered)
                    return false;
                if (isHovered() && JSGTConfig.General.lanteanTransporterGUINameDisplayMode.get().hover()) {
                    graphics.renderComponentTooltip(NetworkTab.this.baseGUI.getMinecraft().font,
                            List.of(
                                    Component.literal(info.getName())
                                            .withStyle(NetworkTab.this.baseGUI.data.translated
                                                    ? Style.EMPTY
                                                    : Style.EMPTY.withFont(CoreFonts.ANCIENT_FONT))),
                            pMouseX, pMouseY);
                    return true;
                }
                return false;
            }

            @Override
            public boolean renderForeground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                    boolean otherRendered) {
                if (otherRendered)
                    return false;
                if (isHovered() && NetworkMap.this.isMouseInside(mouseX, mouseY)) {
                    graphics.renderOutline(getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2, 0xffffffff);
                    return true;
                }
                return false;
            }

            @Override
            protected boolean clicked(double pMouseX, double pMouseY) {
                return isHovered();
            }

            @Override
            public void onClick(double pMouseX, double pMouseY) {
                super.onClick(pMouseX, pMouseY);
                select();
            }

            public void select() {
                NetworkMap.this.select(this.info);
            }
        }

        public double currentX;
        public double currentY;
        public double scale = 1;

        public int minXY = 0;
        public int maxXY = 0;

        public TransporterWidget hereWidget = null;

        public final Map<LanteanTransporterPos, TransporterWidget> transporterWidgets = new HashMap<>();

        public NetworkMap(int x, int y, int width, int height, Set<LanteanTransporterPos> transporters) {
            super(x, y, width, height, NetworkTab.this.title, true);
            reloadNetworkMap(transporters);
        }

        public void reloadNetworkMap(Set<LanteanTransporterPos> transporters) {
            var existing = new HashSet<>(transporterWidgets.keySet());
            existing.remove(NetworkTab.this.baseGUI.data.pos);
            if (existing.equals(transporters))
                return;
            clearWidgets();
            transporterWidgets.clear();
            minXY = Integer.MAX_VALUE;
            maxXY = Integer.MIN_VALUE;
            for (var transporter : transporters) {
                var pos = transporter.transporterPos;
                if (pos.getX() < minXY)
                    minXY = pos.getX();
                if (pos.getX() > maxXY)
                    maxXY = pos.getX();
                if (pos.getZ() < minXY)
                    minXY = pos.getZ();
                if (pos.getZ() > maxXY)
                    maxXY = pos.getZ();
                var widget = new TransporterWidget(transporter);
                widget.updatePosition(scale);
                transporterWidgets.put(transporter, widget);
                addRenderableWidget(widget);
            }
            hereWidget = new TransporterWidget(NetworkTab.this.baseGUI.data.pos);
            hereWidget.updatePosition(scale);
            transporterWidgets.put(NetworkTab.this.baseGUI.data.pos, hereWidget);
            addRenderableWidget(hereWidget);

            minXY -= 100;
            maxXY += 100;
            currentX = (minXY + maxXY) / 2.0f;
            currentY = currentX;

            rescale(0, 0, 0);
            select(NetworkTab.this.baseGUI.data.pos);
            clampPosition();
        }

        protected void clampPosition() {
            if (currentX + (int) ((double) maxXY * scale) < (getWidth() - 50))
                currentX = (getWidth() - 50 - (int) ((double) maxXY * scale));
            if (currentY + (int) ((double) maxXY * scale) < (getHeight() - 50))
                currentY = (getHeight() - 50 - (int) ((double) maxXY * scale));
            if (currentX + (int) ((double) minXY * scale) > 50)
                currentX = (int) (50 - ((double) minXY * scale));
            if (currentY + (int) ((double) minXY * scale) > 50)
                currentY = (int) (50 - ((double) minXY * scale));
        }

        @Override
        public void renderBackground(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
            graphics.pose().translate((currentX) + getX(), (currentY) + getY(), 0);
            graphics.fillGradient((int) (minXY * scale) - 50, (int) (minXY * scale) - 50, (int) (maxXY * scale) + 50,
                    (int) (maxXY * scale) + 50, 0xc52D2D2D, 0xc51D1D1D);
            // graphics.renderOutline((int) (minXY * scale) - 25, (int) (minXY * scale) -
            // 25, (int) (maxXY * scale) - (int) (minXY * scale) + 50, (int) (maxXY * scale)
            // - (int) (minXY * scale) + 50, 0xc5000000);
            renderRaster(graphics, pMouseX, pMouseY, pPartialTick);

            var p = NetworkTab.this.baseGUI.transporterPos;
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 5);
            var xOriginal = (int) (p.transporterPos.getX() * scale) - 4;
            var yOriginal = (int) (p.transporterPos.getZ() * scale) - 4;
            var x = (Math.max(-currentX, Math.min(-currentX + NetworkMap.this.getWidth() - 14, xOriginal)));
            var y = (Math.max(-currentY, Math.min(-currentY + NetworkMap.this.getHeight() - 14, yOriginal)));

            float outsideFactor = (x != xOriginal || y != yOriginal)
                    ? (float) (0.8f
                            - (Math.min(1f,
                                    Math.sqrt((float) (x - xOriginal) * (float) (x - xOriginal)
                                            + (float) (y - yOriginal) * (float) (y - yOriginal)) / 10000f)
                                    * 0.7f))
                    : 1f;
            RenderSystem.setShaderColor(1, 1, 1, 1);
            if (outsideFactor >= 1f)
                graphics.drawCenteredString(NetworkTab.this.baseGUI.getMinecraft().font,
                        Component.translatable("gui.lantean_transporter.tab.network.map.you_are_here")
                            .withStyle(Style.EMPTY.withFont(
                                NetworkTab.this.baseGUI.data.translated ? Style.DEFAULT_FONT : CoreFonts.ANCIENT_FONT
                            )),
                        (int) (p.transporterPos.getX() * scale), (int) (p.transporterPos.getZ() * scale) - 3 + 2 + 7,
                        0xffffff);
            graphics.pose().popPose();
            graphics.pose().pushPose();
            graphics.pose().translate(-(currentX), -(currentY), 0);
            // Debug info
            // var i = 0;
            // graphics.drawString(Minecraft.getInstance().font, "currentX: " + currentX,
            //         10, 10 * (++i), 0xffffff);
            // graphics.drawString(Minecraft.getInstance().font, "currentY: " + currentY,
            //         10, 10 * (++i), 0xffffff);
            // graphics.drawString(Minecraft.getInstance().font, "scale: " + scale, 10, 10 *
            //         (++i), 0xffffff);
            // graphics.drawString(Minecraft.getInstance().font, "mouseX: " + ((pMouseX -
            //         getX() - currentX)) / scale, 10, 10 * (++i), 0xffffff);
            // graphics.drawString(Minecraft.getInstance().font, "mouseY: " + ((pMouseY -
            //         getY() - currentY)) / scale, 10, 10 * (++i), 0xffffff);
            // end debug info
            graphics.pose().popPose();
        }

        public void moveCenterTo(double x, double y, boolean scaleToFit) {
            movePosTo(x, y, getWidth() / 2f, getHeight() / 2f, scaleToFit);
        }

        public void movePosTo(double posX, double posY, double destX, double destY, boolean scaleToFit) {
            currentX = (int) ((-posX * scale) + destX);
            currentY = (int) ((-posY * scale) + destY);
            if (scaleToFit) {
                setScale(Math.max((double) getWidth() / ((double) (maxXY - minXY)),
                        (double) getHeight() / ((double) (maxXY - minXY))), getWidth() / 2f, getHeight() / 2f);
            }
            clampPosition();
        }

        public TransporterWidget selected = null;

        public void select(LanteanTransporterPos transporter) {
            var widget = transporterWidgets.get(transporter);
            if (widget == null) {
                moveCenterTo(0, 0, true);
                return;
            }
            if (selected == widget && widget != hereWidget) {
                JSGTPacketHandler.sendToServer(
                        new LanteanTransporterDialRequestToServer(NetworkTab.this.baseGUI.transporterPos, transporter));
                NetworkTab.this.baseGUI.onClose();
                return;
            }
            selected = widget;
            setScale(4);
            moveCenterTo(transporter.transporterPos.getX(), transporter.transporterPos.getZ(), false);
        }

        protected void renderRaster(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
            // graphics.fill(-5, -1, 5, 1, 0x445A97AE);
            // graphics.fill(-1, -5, 1, 5, 0x445A97AE);
            // TODO: Optimize to render only things visible - this is causing lags when
            // there are gates far apart
            /*
             * for (var i = 0; i < 2; i++) {
             * for (var x = 0; x <= (i == 0 ? maxXY : -minXY); x += 16) {
             * if (x != 0 && scale < 0.25f) continue;
             * var mx = (int) (x * scale);
             * if (i == 1)
             * mx = (int) (-x * scale);
             * graphics.fill(mx - 1, (int) (minXY * scale), mx + 1, (int) (maxXY * scale), x
             * == 0 ? 0x445A97AE : 0x44ABABAB);
             * }
             * for (var y = 0; y <= (i == 0 ? maxXY : -minXY); y += 16) {
             * if (y != 0 && scale < 0.25f) continue;
             * var my = (int) (y * scale);
             * if (i == 1)
             * my = (int) (-y * scale);
             * graphics.fill((int) (minXY * scale), my - 1, (int) (maxXY * scale), my + 1, y
             * == 0 ? 0x445A97AE : 0x44ABABAB);
             * }
             * }
             */
        }

        @Override
        public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
            if (super.mouseClicked(pMouseX, pMouseY, pButton)) {
                return true;
            }
            if (isMouseInside(pMouseX, pMouseY) && this.active && this.visible) {
                if (this.isValidClickButton(pButton)) {
                    boolean flag = this.clicked(pMouseX, pMouseY);
                    if (flag) {
                        this.onClick(pMouseX, pMouseY);
                        return true;
                    }
                }

            }
            return false;
        }

        @Override
        public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
            currentX = (int) (currentX + pDragX);
            currentY = (int) (currentY + pDragY);
            clampPosition();
            return true;
        }

        @Override
        public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
            var oldScale = scale;
            rescale(pDelta, pMouseX, pMouseY);
            if (oldScale == scale)
                return true;
            clampPosition();
            return true;
        }

        public void rescale(double delta, double mouseX, double mouseY) {
            var newScale = scale;
            if (delta > 0)
                newScale *= Math.abs(delta / 4) + 1;
            else
                newScale /= Math.abs(delta / 4) + 1;
            var mouseWorldX = (mouseX - getX() - currentX) / scale;
            var mouseWorldY = (mouseY - getY() - currentX) / scale;
            setScale(newScale, mouseX - getX(), mouseY - getY());
            // movePosTo(mouseWorldX, mouseWorldY, mouseX - getX(), mouseY - getY(), false);
        }

        public void setScale(double newScale, double centerX, double centerY) {
            var oldX = (currentX - (centerX)) / scale;
            var oldY = (currentY - (centerY)) / scale;
            var oldScale = scale;
            setScale(newScale);
            if (oldScale == scale)
                return;
            currentX = (int) (oldX * newScale) + (centerX);
            currentY = (int) (oldY * newScale) + (centerY);
        }

        public void setScale(double newScale) {
            if ((maxXY - minXY) <= 0)
                return;
            if ((maxXY - minXY) * newScale < getWidth())
                newScale = (double) getWidth() / (double) (maxXY - minXY);
            if ((maxXY - minXY) * newScale < getHeight())
                newScale = (double) getHeight() / (double) (maxXY - minXY);
            if (newScale > 4)
                return;
            scale = newScale;
            this.transporterWidgets.values().forEach((g) -> g.updatePosition(scale));
        }

    }

}
