package com.coolerpromc.easybrewing.screen;

import com.coolerpromc.easybrewing.Constants;
import com.coolerpromc.easybrewing.block.entity.ItemBrewingStationBE;
import com.coolerpromc.easybrewing.network.packet.CapabilityChangeSyncC2SPacket;
import com.coolerpromc.easybrewing.platform.Services;
import com.coolerpromc.easybrewing.screen.widget.ChangeCapabilityButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemBrewingStationScreen extends AbstractContainerScreen<ItemBrewingStationMenu> {
    private static final Identifier FUEL_LENGTH_SPRITE = Identifier.withDefaultNamespace("container/brewing_stand/fuel_length");
    private static final Identifier ITEM_BREWING_STATION = Constants.id("textures/gui/item_brewing_station.png");
    private static final Identifier BREW_PROGRESS_SPRITE = Constants.id("brew_progress");

    private final CyclingSlotBackground potionIcon = new CyclingSlotBackground(37);
    private final List<ChangeCapabilityButton> capabilityButtons = new ArrayList<>();
    private boolean hasShift = false;

    public ItemBrewingStationScreen(ItemBrewingStationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        createCapabilityButtons();
    }

    private void createCapabilityButtons() {
        capabilityButtons.clear();
        capabilityButtons.add(new ChangeCapabilityButton(leftPos + 152, topPos + 49, 8, 8, Component.empty(), this::onPress, ItemBrewingStationBE.RelativeSide.TOP, this.menu.getBlockEntity().getCapabilityBySide(ItemBrewingStationBE.RelativeSide.TOP)));
        capabilityButtons.add(new ChangeCapabilityButton(leftPos + 144, topPos + 57, 8, 8, Component.empty(), this::onPress, ItemBrewingStationBE.RelativeSide.LEFT, this.menu.getBlockEntity().getCapabilityBySide(ItemBrewingStationBE.RelativeSide.LEFT)));
        capabilityButtons.add(new ChangeCapabilityButton(leftPos + 152, topPos + 57, 8, 8, Component.empty(), this::onPress, ItemBrewingStationBE.RelativeSide.FRONT, this.menu.getBlockEntity().getCapabilityBySide(ItemBrewingStationBE.RelativeSide.FRONT)));
        capabilityButtons.add(new ChangeCapabilityButton(leftPos + 160, topPos + 57, 8, 8, Component.empty(), this::onPress, ItemBrewingStationBE.RelativeSide.RIGHT, this.menu.getBlockEntity().getCapabilityBySide(ItemBrewingStationBE.RelativeSide.RIGHT)));
        capabilityButtons.add(new ChangeCapabilityButton(leftPos + 144, topPos + 65, 8, 8, Component.empty(), this::onPress, ItemBrewingStationBE.RelativeSide.BACK, this.menu.getBlockEntity().getCapabilityBySide(ItemBrewingStationBE.RelativeSide.BACK)));
        capabilityButtons.add(new ChangeCapabilityButton(leftPos + 152, topPos + 65, 8, 8, Component.empty(), this::onPress, ItemBrewingStationBE.RelativeSide.BOTTOM, this.menu.getBlockEntity().getCapabilityBySide(ItemBrewingStationBE.RelativeSide.BOTTOM)));

        for (ChangeCapabilityButton btn : capabilityButtons) {
            this.addRenderableWidget(btn);
        }
    }

    private void onPress(Button button) {
        if (button instanceof ChangeCapabilityButton btn) {
            btn.setSlot(btn.getSlot().next());
            Services.NETWORK.sendToServer(new CapabilityChangeSyncC2SPacket(this.menu.getBlockEntity().getBlockPos(), btn.getDirection(), btn.getSlot()));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.potionIcon.tick(List.of(Constants.id("empty_slot_potion"), Constants.id("empty_slot_splash_potion"), Constants.id("empty_slot_lingering_potion")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, ITEM_BREWING_STATION, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        this.potionIcon.extractRenderState(this.menu, graphics, a, leftPos, topPos);

        int l = Mth.clamp((18 * this.menu.getFuel() + 20 - 1) / 20, 0, 18);

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FUEL_LENGTH_SPRITE, 18, 4, 0, 0, leftPos + 16, topPos + 37, l, 4);

        int progress = this.menu.getProgress();
        int maxProgress = this.menu.getMaxProgress();

        int progressHeight = (int) (28f * (1f - (float) progress / maxProgress));
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BREW_PROGRESS_SPRITE, 9, 28, 0, 0, leftPos + 97, topPos + 16, 9, 28 - progressHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        renderArrowTooltip(guiGraphics, mouseX, mouseY);
        renderSlotOutline(guiGraphics);
    }

    private void renderArrowTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        int arrowX = leftPos + 97;
        int arrowY = topPos + 16;

        if (mouseX >= arrowX && mouseX <= arrowX + 9 && mouseY >= arrowY && mouseY <= arrowY + 28) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable("screen.easybrewing.arrow_tooltip", this.menu.getProgress(), this.menu.getMaxProgress()));
            tooltip.add(Component.translatable("screen.easybrewing.speed_multiplier_tooltip", String.format("%.2f", this.menu.getSpeedMultiplier())).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("screen.easybrewing.crafting_amount", this.menu.getAdditionalUpgrade()).withStyle(ChatFormatting.GRAY));
            if (hasShift) {
                tooltip.add(Component.translatable("screen.easybrewing.max_speed_upgrade", this.menu.getMaxUpgrade()).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("screen.easybrewing.max_amount_upgrade", this.menu.getMaxAmountUpgrade()).withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(Component.translatable("screen.easybrewing.shift_down", this.menu.getAdditionalUpgrade()).withStyle(ChatFormatting.DARK_GRAY));
            }
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    private void renderSlotOutline(GuiGraphicsExtractor guiGraphics) {
        for (ChangeCapabilityButton btn : capabilityButtons) {
            if (btn.isHovered()) {
                for (int slotIndex : btn.getSlot().slotIndexes) {
                    Slot slot = this.menu.getSlot(slotIndex);

                    int baseX = slot.x + leftPos - 1;
                    int baseY = slot.y + topPos - 1;

                    guiGraphics.fill(baseX, baseY, baseX + 18, baseY + 1, btn.getSlot().color);
                    guiGraphics.fill(baseX, baseY + 18 - 1, baseX + 18, baseY + 18, btn.getSlot().color);
                    guiGraphics.fill(baseX, baseY, baseX + 1, baseY + 18, btn.getSlot().color);
                    guiGraphics.fill(baseX + 18 - 1, baseY, baseX + 18, baseY + 18, btn.getSlot().color);
                }
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        hasShift = event.hasShiftDown();
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        hasShift = event.hasShiftDown();
        return super.keyReleased(event);
    }
}
