package com.example.michaelpower;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

/** Radial skill picker. Hold R, move the mouse, release (or click) to choose. */
public class SkillWheelScreen extends Screen {

    private int hovered;

    public SkillWheelScreen() {
        super(Component.empty());
        this.hovered = ClientSkillState.selected;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        long window = Minecraft.getInstance().getWindow().getWindow();
        if (!InputConstants.isKeyDown(window, ClientKeys.WHEEL.getKey().getValue())) {
            confirm();
        }
    }

    private void confirm() {
        ClientSkillState.selected = hovered;
        ClientSkillState.sendSelection(true);
        this.onClose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        updateHover(mx, my);
        confirm();
        return true;
    }

    private float outerRadius() {
        return Math.min(100.0F, this.height * 0.27F);
    }

    private void updateHover(double mx, double my) {
        double dx = mx - this.width / 2.0;
        double dy = my - this.height / 2.0;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < outerRadius() * 0.2) return; // dead zone in the middle keeps the current choice
        int n = Skill.values().length;
        double slice = Math.PI * 2 / n;
        double angle = Math.atan2(dy, dx) + Math.PI / 2 + slice / 2;
        angle = ((angle % (Math.PI * 2)) + Math.PI * 2) % (Math.PI * 2);
        this.hovered = Math.min(n - 1, (int) (angle / slice));
    }

    /** Filled ring segment between radius r1 and r2. */
    private static void ring(GuiGraphics g, float cx, float cy, float r1, float r2, double a0, double a1, int argb) {
        Matrix4f m = g.pose().last().pose();
        float alpha = ((argb >>> 24) & 255) / 255.0F;
        float red = ((argb >>> 16) & 255) / 255.0F;
        float green = ((argb >>> 8) & 255) / 255.0F;
        float blue = (argb & 255) / 255.0F;
        int steps = Math.max(2, (int) Math.ceil(Math.abs(a1 - a0) / 0.06));
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= steps; i++) {
            double a = a0 + (a1 - a0) * i / steps;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            buf.vertex(m, cx + cos * r1, cy + sin * r1, 0).color(red, green, blue, alpha).endVertex();
            buf.vertex(m, cx + cos * r2, cy + sin * r2, 0).color(red, green, blue, alpha).endVertex();
        }
        Tesselator.getInstance().end();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        this.renderBackground(g);
        updateHover(mx, my);

        float cx = this.width / 2.0F;
        float cy = this.height / 2.0F;
        float outer = outerRadius();
        float inner = outer * 0.38F;
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0;
        double full = Math.PI * 2;
        Skill[] skills = Skill.values();
        int n = skills.length;
        double slice = full / n;
        double gap = 0.035;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        // soft dark backdrop + pulsing gold halo ring
        ring(g, cx, cy, 0, outer + 14, 0, full, 0x66000000);
        int pulse = 90 + (int) (60 * Math.sin(time * 3));
        ring(g, cx, cy, outer + 11, outer + 13, 0, full, (pulse << 24) | 0xFFD34D);
        // rotating gold dashes
        for (int k = 0; k < 24; k++) {
            double a0 = time * 0.6 + k * (full / 24);
            ring(g, cx, cy, outer + 17, outer + 20, a0, a0 + 0.12, 0xAAFFD34D);
        }

        // wedges
        for (int i = 0; i < n; i++) {
            double center = -Math.PI / 2 + i * slice;
            boolean sel = i == hovered;
            float r2 = sel ? outer + 10 : outer;
            int alpha = sel ? 0xE0 : 0x88;
            int argb = (alpha << 24) | skills[i].color;
            ring(g, cx, cy, inner, r2, center - slice / 2 + gap, center + slice / 2 - gap, argb);
            if (sel) {
                ring(g, cx, cy, r2, r2 + 3, center - slice / 2 + gap, center + slice / 2 - gap, 0xFFFFFFFF);
            }
        }
        // centre disc
        ring(g, cx, cy, inner - 4, inner, 0, full, 0xCCFFD34D);
        ring(g, cx, cy, 0, inner - 4, 0, full, 0xBB000000);

        RenderSystem.enableCull();

        // icons + labels
        for (int i = 0; i < n; i++) {
            double center = -Math.PI / 2 + i * slice;
            boolean sel = i == hovered;
            float mid = (inner + (sel ? outer + 10 : outer)) / 2;
            int ix = (int) (cx + Math.cos(center) * mid);
            int iy = (int) (cy + Math.sin(center) * mid);
            g.renderItem(skills[i].iconStack(), ix - 8, iy - 8);

            float lr = outer + (sel ? 40 : 32);
            int lx = (int) (cx + Math.cos(center) * lr);
            int ly = (int) (cy + Math.sin(center) * lr) - 4;
            int color = sel ? 0xFFFFFF : (0xFF000000 | skills[i].color);
            g.drawCenteredString(this.font, skills[i].displayName(), lx, ly, color);
        }

        // info of the highlighted skill
        Skill s = skills[hovered];
        int infoY = (int) Math.min(cy + outer + 56, this.height - 34);
        g.drawCenteredString(this.font, s.displayName(), (int) cx, infoY, 0xFF000000 | s.color);
        g.drawCenteredString(this.font, s.description(), (int) cx, infoY + 11, 0xCCCCCC);
        g.drawCenteredString(this.font, Component.translatable("gui.michael_power.hint"),
                (int) cx, this.height - 12, 0x888888);

        super.render(g, mx, my, partial);
    }
}
