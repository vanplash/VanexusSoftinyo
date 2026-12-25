package com.vanexus.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.List;

public class VanexusMenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("vanexus", "textures/logo.png");

    private static final int PANEL     = 0xCC12121A;
    private static final int PANEL_HDR = 0xCC1A1A24;
    private static final int ACCENT    = 0xFFFF8A3D;
    private static final int TEXT      = 0xFFE6E6F0;
    private static final int TEXT_DIM  = 0xFF8A8A9A;
    private static final int PURPLE    = 0xFF7B3FE4;

    private static final List<String> COMBAT = List.of(
        "KillAura","Reach","AutoClicker","SmoothAim","SuperKnockback",
        "SuperHit","BowAimbot","FastBow","AutoSoup");
    private static final List<String> MOVEMENT = List.of(
        "Sprint","Speed","Step","Spider","Fly","FastLadder",
        "HighJump","LongJump","Jesus","AutoParkour");
    private static final List<String> RENDER = List.of(
        "HitFX","Trails","ChinaHat","SkyFall","Sky","JumpRing",
        "HUD","ClientColor","Fullbright","ESP");
    private static final List<String> PLAYER = List.of(
        "NoFall","AntiFire","Velocity","FastConsume","InstantPickUp",
        "InvMove","AntiCactus","Teleport","AutoArmor","PotionSaver");

    public VanexusMenuScreen() { super(Text.literal("VANEXUS")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int W = this.width, H = this.height;
        ctx.fill(0, 0, W, H, 0xB3000000);

        int margin = 12, topBar = 34, bottomBar = 40;
        ctx.drawTextWithShadow(this.textRenderer, "TOP 228", margin + 8, 12, ACCENT);
        ctx.drawTextWithShadow(this.textRenderer, "SOLO  /  1 ON", margin + 130, 12, TEXT);
        ctx.drawTextWithShadow(this.textRenderer, "LMB  On / off", W - 320, 12, TEXT_DIM);
        ctx.drawTextWithShadow(this.textRenderer, "RMB  Settings", W - 170, 12, TEXT_DIM);

        int gap = 6, previewW = 150, colW = 170;
        int panelH = H - topBar - bottomBar - 16, py = topBar;

        // PREVIEW: фиолетовый логотип-заглушка (V) в рамке
        drawPanel(ctx, margin, py, previewW, panelH, "PREVIEW");
        int logoSize = 96;
        int lx = margin + (previewW - logoSize) / 2;
        int ly = py + 46;
        drawBox(ctx, lx - 6, ly - 6, logoSize + 12, logoSize + 12, ACCENT);
        ctx.fill(lx, ly, lx + logoSize, ly + logoSize, PURPLE);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "V", lx + logoSize / 2, ly + logoSize / 2 - 8, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Vanexus", margin + previewW / 2, py + panelH - 28, ACCENT);

        int x = margin + previewW + gap;
        x = drawColumn(ctx, x, py, colW, panelH, "Combat", COMBAT) + gap;
        x = drawColumn(ctx, x, py, colW, panelH, "Movement", MOVEMENT) + gap;
        x = drawColumn(ctx, x, py, colW, panelH, "Render", RENDER) + gap;
        x = drawColumn(ctx, x, py, colW, panelH, "Player", PLAYER);

        // нижняя панель
        int by = H - bottomBar + 4;
        ctx.fill(margin, by, margin + 190, by + 28, PANEL);
        drawBox(ctx, margin, by, 190, 28, 0x33FFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, "Search...", margin + 10, by + 9, TEXT_DIM);

        int[] palette = {0xFFFF4D4D,0xFFFF8A3D,0xFFFFE14D,0xFF4DFF7A,0xFF3DE0FF,0xFF3D7BFF,0xFFB44DFF,0xFFFFFFFF};
        int px = margin + 210;
        for (int c : palette) { ctx.fill(px, by + 6, px + 16, by + 22, c); px += 20; }

        ctx.fill(px + 6, by, px + 120, by + 28, PANEL);
        drawBox(ctx, px + 6, by, 114, 28, ACCENT);
        ctx.drawTextWithShadow(this.textRenderer, "#FF8A3D", px + 16, by + 9, ACCENT);

        ctx.fill(W - 140, by, W - 78, by + 28, PANEL);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "RGB", W - 109, by + 9, TEXT);
        ctx.fill(W - 68, by, W - 12, by + 28, PANEL);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "HUD >", W - 40, by + 9, TEXT);

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawPanel(DrawContext ctx, int x, int y, int w, int h, String title) {
        ctx.fill(x, y, x + w, y + h, PANEL);
        ctx.fill(x, y, x + w, y + 30, PANEL_HDR);
        ctx.fill(x, y, x + 3, y + h, ACCENT);
        ctx.drawTextWithShadow(this.textRenderer, title, x + 12, y + 10, TEXT);
    }

    private int drawColumn(DrawContext ctx, int x, int y, int w, int h, String title, List<String> items) {
        drawPanel(ctx, x, y, w, h, title);
        int iy = y + 38;
        for (String it : items) {
            ctx.fill(x + 6, iy, x + w - 6, iy + 22, 0x22FFFFFF);
            ctx.drawTextWithShadow(this.textRenderer, it, x + 12, iy + 6, TEXT);
            ctx.drawTextWithShadow(this.textRenderer, ">", x + w - 18, iy + 6, ACCENT);
            iy += 26;
        }
        return x + w;
    }

    private void drawBox(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override public boolean shouldPause() { return false; }
}