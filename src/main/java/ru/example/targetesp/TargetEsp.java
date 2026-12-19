package ru.example.targetesp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;

/** Порт drawTargetESP / targetESPSPos / ColVecsWithEnt из ESP.java (режим Shape, текстура TriangleStipple). */
public final class TargetEsp {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(TargetEspClient.MOD_ID, "textures/gui/trianglestipple.png");

    private static final int CLIENT_1 = argb(255, 62, 139, 255);
    private static final int CLIENT_2 = argb(255, 170, 80, 255);

    private static LivingEntity target;
    private static long lastHitMs;
    private static float alpha;
    private static long lastFrameNs = System.nanoTime();
    private static final int randomIndex = (int) (50000 * Math.random());

    private TargetEsp() {}

    public static void setTarget(LivingEntity e) {
        if (e != Minecraft.getInstance().player) {
            target = e;
            lastHitMs = System.currentTimeMillis();
        }
    }

    public static void tick() {
        if (target != null && !active() && alpha < 0.01f) target = null;
    }

    private static boolean active() {
        return Config.enabled && target != null && target.isAlive() && !target.isRemoved()
                && System.currentTimeMillis() - lastHitMs <= (long) (Config.showSeconds * 1000f);
    }

    public static void render(GuiGraphicsExtractor g, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        float dt = Math.min((now - lastFrameNs) / 1.0e9f, 0.1f);
        lastFrameNs = now;

        float to = active() ? 1f : 0f;
        alpha += (to - alpha) * (1f - (float) Math.exp(-dt * 6f));
        if (target == null || mc.player == null || alpha < 0.02f) return;

        Vec3 p = target.getPosition(partialTick);
        double height = target.getBbHeight() / (target.isBaby() ? 1.75 : 1.0) / 2.0;
        float[] s = Projection.toScreen(new Vec3(p.x, p.y + height, p.z), partialTick);
        if (s == null) return;

        float dst = mc.player.distanceTo(target);
        float scale = (1f - clamp(Math.abs(dst - 6f) / 60f, 0f, 0.75f)) * alpha;

        long millis = System.currentTimeMillis() + randomIndex * 400L;
        double angle = clamp((Math.sin(millis / 150.0) + 1.0) / 2.0 * 30.0, 0, 30);
        double scaled = clamp((Math.sin(millis / 500.0) + 1.0) / 2.0, 0.8, 1.0);
        double rotate = clamp((Math.sin(millis / 1000.0) + 1.0) / 2.0 * 360.0, 0, 360);
        rotate = 0 - (angle - 15.0) + rotate;

        float size = 128f * scale * (float) scaled;
        int color = withAlpha(targetColor(randomIndex), alpha);

        Matrix3x2fStack m = g.pose();
        m.pushMatrix();
        m.translate(s[0], s[1]);
        m.rotate((float) Math.toRadians(rotate));
        m.scale(size / 256f, size / 256f);
        m.translate(-128f, -128f);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0f, 0f, 256, 256, 256, 256, color);
        m.popMatrix();
    }

    private static int targetColor(int index) {
        int normal = argb(240, Config.normal[0], Config.normal[1], Config.normal[2]);
        int hurt = argb(255, Config.hurt[0], Config.hurt[1], Config.hurt[2]);
        double t = (Math.sin((System.currentTimeMillis() + index) / 700.0) + 1) / 2;
        return switch (Config.colorMode) {
            case 0 -> mix(CLIENT_1, CLIENT_2, (float) t);
            case 1 -> normal;
            default -> mix(normal, hurt, target.hurtTime / 10f);
        };
    }

    private static double clamp(double v, double a, double b) { return Math.max(a, Math.min(b, v)); }
    private static float clamp(float v, float a, float b) { return Math.max(a, Math.min(b, v)); }
    static int argb(int a, int r, int g, int b) { return (a << 24) | (r << 16) | (g << 8) | b; }
    private static int withAlpha(int c, float mul) {
        int a = (int) (((c >>> 24) & 255) * clamp(mul, 0f, 1f));
        return (a << 24) | (c & 0xFFFFFF);
    }
    private static int mix(int c1, int c2, float t) {
        t = clamp(t, 0f, 1f);
        int a = (int) (((c1 >>> 24) & 255) * (1 - t) + ((c2 >>> 24) & 255) * t);
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return argb(a, r, g, b);
    }
}
