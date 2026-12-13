package dev.dmendio.copper_ledgers.client;

import java.util.ArrayList;
import java.util.List;

import dev.dmendio.copper_ledgers.CopperLedgers;
import dev.dmendio.copper_ledgers.component.LedgerContents;
import dev.dmendio.copper_ledgers.screen.custom.CopperLedgerMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side screen for the Copper Ledger.
 * Renders a 54-slot grid with ghost items (semi-transparent) and the player inventory below.
 */
public class CopperLedgerScreen extends AbstractContainerScreen<CopperLedgerMenu> {

    private CopperLedgerMenu menu;

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        CopperLedgers.MOD_ID, "textures/gui/ledger/ledger_gui.png"
    );


    public CopperLedgerScreen(CopperLedgerMenu menu, Inventory playerInventory, Component title) {
        final int IMAGE_WIDTH = 176;
        final int IMAGE_HEIGHT = 222;
        super(menu, playerInventory, title, IMAGE_WIDTH, IMAGE_HEIGHT);
        // Position the inventory label to match the gap between ledger grid and player inventory
        this.inventoryLabelY = this.imageHeight - 94;
        this.menu = menu;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        graphics.blit(
            GuiPipeline.TEXTURED,
            TEXTURE,
            this.leftPos,
            this.topPos,
            0.0F, 0.0F,
            this.imageWidth,
            this.imageHeight,
            256, 256
        );
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>(this.menu.slots.size());
        SlotWidget.TooltipProvider tooltipProvider = (slot, stack) -> {
            List<Component> base = Screen.getTooltipFromItem(this.minecraft, stack);
            List<Component> lines = new ArrayList<>(base.isEmpty() ? List.of() : base.subList(0, 1));

            if (slot.index < CopperLedgerMenu.LEDGER_SLOTS) {
                lines.add(Component.literal(""));
                lines.add(Component.translatable("Ledger entry")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
                lines.add(Component.translatable("(Click to remove)")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            } else {
                LedgerContents contents = menu.getLedgerContents();
                boolean hasItemType = contents.hasItem(slot.getItem().getItem());

                if (hasItemType) {
                    lines.add(Component.translatable("(Already in ledger)")
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
                } else {
                    lines.add(Component.translatable("(Click to add to ledger)")
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
                }
            }

            return Tooltip.createForItem(lines, stack);
        };

        for (Slot slot : this.menu.slots) {
            if (slot.index < CopperLedgerMenu.LEDGER_SLOTS) {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, tooltipProvider) {
                    @Override
                    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
                        int x = this.getX() + 1;
                        int y = this.getY() + 1;

                        graphics.fill(x, y, x + 16, y + 16, 0x33d66d48);
                        super.extractWidgetRenderState(graphics);
                        graphics.outline(x, y, 16, 16, 0x66803921);
                    }
                });
            } else {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, tooltipProvider));
            }
        }
        this.setSlotWidgets(widgets);
    }
}
