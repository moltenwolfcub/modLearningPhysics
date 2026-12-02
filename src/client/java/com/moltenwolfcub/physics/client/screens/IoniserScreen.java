package com.moltenwolfcub.physics.client.screens;

import com.moltenwolfcub.physics.Physics;
import com.moltenwolfcub.physics.block.IoniserMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public class IoniserScreen extends AbstractContainerScreen<IoniserMenu> {
    private static final Identifier texture = Physics.id("textures/gui/container/ioniser.png");
    private static final Identifier ION_CHARGED_SPRITE = Physics.id("textures/gui/sprites/container/ioniser/charge_store.png");
    private static final Identifier PROGRESS_SPRITE = Physics.id("textures/gui/sprites/container/ioniser/progress_beam.png");

    public IoniserScreen(IoniserMenu containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);
    }

    @Override
    public void init() {
        super.init();
//        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);

        if (this.menu.getCharge()>0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, ION_CHARGED_SPRITE, this.leftPos+61, this.topPos+29, 0.0F, 0.0F, 46, 28, 64, 32);
        }
        if (this.menu.getScaledProgress()>0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, PROGRESS_SPRITE, this.leftPos+64, this.topPos+34, 0.0F, 0.0F, this.menu.getScaledProgress(), 5, 48, 8);
        }
    }
}
