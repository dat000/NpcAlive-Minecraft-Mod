package com.devdat.npcalive.client.gui;

import com.devdat.npcalive.inventory.NpcMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class NpcScreen extends AbstractContainerScreen<NpcMenu> {

    // Panel extendido para cubrir tanto el inventario del NPC como el del jugador
    private final int panelHeight = 181;

    public NpcScreen(NpcMenu menu, Inventory playerInventory, Component title) {
        // imageHeight debe cubrir todo el panel: con el valor por defecto (166) los clics en la
        // mitad inferior de la hotbar contaban como "fuera de la ventana" y tiraban el ítem.
        super(menu, playerInventory, title, 176, 181);
        this.inventoryLabelY = 90;
        this.titleLabelY = 3;
    }

    @Override
    protected void init() {
        super.init();
        // Sin botones de testing: la interfaz del inventario queda limpia exclusivamente para ítems.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // 1. Panel de fondo general que abarca toda la interfaz
        graphics.fill(x, y, x + this.imageWidth, y + panelHeight, 0xFFC6C6C6);
        graphics.outline(x, y, this.imageWidth, panelHeight, 0xFF373737);

        // 2. Fondos de los slots del NPC (Armadura, armas y almacenamiento)
        for (int i = 0; i < 4; ++i) {
            drawSlotBackground(graphics, x + 8, y + 14 + (i * 18));
        }

        drawSlotBackground(graphics, x + 26, y + 32);
        drawSlotBackground(graphics, x + 26, y + 50);

        //  Mochila del NPC
        for (int i = 0; i < NpcMenu.BACKPACK_ROWS; ++i) {
            for (int j = 0; j < NpcMenu.BACKPACK_COLUMNS; ++j) {
                drawSlotBackground(graphics, x + 46 + (j * 18), y + 18 + (i * 18));
            }
        }

        // 3. Fondos de los slots del inventario principal del Jugador (3x9)
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                drawSlotBackground(graphics, x + 8 + (j * 18), y + 101 + (i * 18));
            }
        }

        // 4. Fondos de los slots de la barra rápida (Hotbar)
        for (int k = 0; k < 9; ++k) {
            drawSlotBackground(graphics, x + 8 + (k * 18), y + 159);
        }

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    private void drawSlotBackground(GuiGraphicsExtractor graphics, int posX, int posY) {
        int startX = posX - 1;
        int startY = posY - 1;

        graphics.fill(startX, startY, startX + 18, startY + 18, 0xFF8B8B8B);
        graphics.fill(startX, startY, startX + 17, startY + 1, 0xFF373737);
        graphics.fill(startX, startY, startX + 1, startY + 17, 0xFF373737);
        graphics.fill(startX, startY + 17, startX + 18, startY + 18, 0xFFFFFFFF);
        graphics.fill(startX + 17, startY, startX + 18, startY + 18, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}