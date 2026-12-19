package ru.example.targetesp;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Свой render pipeline с фрагментным шейдером фона главного меню. */
public final class MenuShader {
    public static final RenderPipeline PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath(TargetEspClient.MOD_ID, "pipeline/title_shader"))
                    .withVertexShader(Identifier.fromNamespaceAndPath(TargetEspClient.MOD_ID, "core/title_shader"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath(TargetEspClient.MOD_ID, "core/title_shader"))
                    .build());

    private static final long START = System.nanoTime();

    private MenuShader() {}

    /** Просто загружает класс, чтобы pipeline зарегистрировался при старте. */
    public static void init() {}

    /** Рисует шейдер на весь экран. Время кодируется в цвете: t = R + G/255 + B*256. */
    public static void draw(GuiGraphicsExtractor g, int width, int height) {
        double t = (System.nanoTime() - START) / 1.0e9;
        int whole = (int) t;
        int r = whole & 255;
        int gr = (int) ((t - whole) * 255.0);
        int b = (whole >> 8) & 255;
        int color = (255 << 24) | (r << 16) | (gr << 8) | b;
        g.fill(PIPELINE, 0, 0, width, height, color);
    }
}
