package ru.example.targetesp;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Окно настроек из стандартных кнопок и ползунков (без собственной отрисовки). */
public class SettingsScreen extends Screen {

    public SettingsScreen() {
        super(Component.literal("Target ESP"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 96;
        int step = 24;

        Button title = Button.builder(Component.literal("Target ESP - TriangleStipple"), b -> {})
                .bounds(cx - 154, y, 308, 20).build();
        title.active = false;
        this.addRenderableWidget(title);
        y += step;

        this.addRenderableWidget(Button.builder(enabledText(), b -> {
            Config.enabled = !Config.enabled;
            b.setMessage(enabledText());
        }).bounds(cx - 154, y, 308, 20).build());
        y += step;

        this.addRenderableWidget(Button.builder(modeText(), b -> {
            Config.colorMode = (Config.colorMode + 1) % Config.MODES.length;
            b.setMessage(modeText());
        }).bounds(cx - 154, y, 308, 20).build());
        y += step;

        this.addRenderableWidget(new Sl(cx - 154, y, 308, "Show time (sec)", 0.5, 10.0,
                Config.showSeconds, v -> Config.showSeconds = (float) (Math.round(v * 2) / 2.0), true));
        y += step;

        String[] ch = {"R", "G", "B"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            this.addRenderableWidget(new Sl(cx - 154, y, 152, "Normal " + ch[i], 0, 255,
                    Config.normal[i], v -> Config.normal[idx] = (int) Math.round(v), false));
            this.addRenderableWidget(new Sl(cx + 2, y, 152, "Hurt " + ch[i], 0, 255,
                    Config.hurt[i], v -> Config.hurt[idx] = (int) Math.round(v), false));
            y += step;
        }

        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .bounds(cx - 100, y + 6, 200, 20).build());
    }

    private static Component enabledText() {
        return Component.literal("Target ESP: " + (Config.enabled ? "ON" : "OFF"));
    }

    private static Component modeText() {
        return Component.literal("Target color: " + Config.MODES[Config.colorMode]);
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static class Sl extends AbstractSliderButton {
        private final String label;
        private final double min, max;
        private final Consumer<Double> setter;
        private final boolean decimal;

        Sl(int x, int y, int w, String label, double min, double max, double cur,
           Consumer<Double> setter, boolean decimal) {
            super(x, y, w, 20, Component.empty(), (cur - min) / (max - min));
            this.label = label; this.min = min; this.max = max;
            this.setter = setter; this.decimal = decimal;
            this.updateMessage();
        }

        private double real() {
            return min + (max - min) * this.value;
        }

        @Override
        protected void updateMessage() {
            if (label == null) return;
            double v = real();
            String s = decimal ? String.valueOf(Math.round(v * 2) / 2.0) : String.valueOf((int) Math.round(v));
            this.setMessage(Component.literal(label + ": " + s));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
