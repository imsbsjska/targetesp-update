package ru.example.targetesp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;

/** Главное меню, у которого вместо панорамы рисуется шейдер. */
public class ShaderTitleScreen extends TitleScreen {

    public ShaderTitleScreen() {
        super(false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        MenuShader.draw(graphics, this.width, this.height);
    }
}
