package com.helicopter.firecontrol.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Locale;






























public final class HudWtBlock {

    private HudWtBlock() {
    }

    

    
    private static final int X = 6;
    
    private static final int Y = 6;
    
    private static final int LINE_H = 11;
    
    private static final int COL_W = 104;
    
    private static final int LABEL_GAP = 6;

    

    
    private static final int C_VALUE = 0xFF66FF66;
    
    private static final int C_LABEL = 0xB366FF66;
    
    private static final int C_ACCENT = 0xFF66CCFF;

    













    public record Data(int collectivePct,
                       int powerPct,
                       int leverPct,
                       int leverRatePctPerSec,
                       double altitude,
                       double verticalSpeed,
                       double airspeed,
                       double heading,
                       double pitchDeg,
                       double rollDeg) {

        
        public static Data empty() {
            return new Data(0, 0, 0, 0,
                    Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN);
        }
    }

    






    public static void draw(GuiGraphics g, Minecraft mc, Data data) {
        Data d = data == null ? Data.empty() : data;

        
        
        
        
        
        
        
        
        
        drawPowerLine(g, mc, d);

        
        String[] labels = {"高度", "升降", "空速", "航向", "俯仰", "滚转"};
        String[] values = {
                meters(d.altitude(), 1),
                signed(d.verticalSpeed(), " m/s"),
                meters(d.airspeed(), 1) + " m/s",
                d.heading() == d.heading()
                        ? String.format(Locale.ROOT, "%03d°", wrap360(d.heading()))
                        : "--",
                signed(d.pitchDeg(), "°"),
                signed(d.rollDeg(), "°")
        };

        int labelMax = 0;
        for (String s : labels) {
            labelMax = Math.max(labelMax, mc.font.width(s));
        }
        
        int labelX = X;
        int valueX = labelX + labelMax + LABEL_GAP;
        int col2X = X + COL_W;
        int value2X = col2X + labelMax + LABEL_GAP;
        
        int rowY = Y + LINE_H;

        
        for (int row = 0; row < 3; row++) {
            int left = row * 2;
            drawField(g, mc, labels[left], values[left], labelX, valueX, rowY);
            drawField(g, mc, labels[left + 1], values[left + 1], col2X, value2X, rowY);
            rowY += LINE_H;
        }
    }

    












    private static void drawPowerLine(GuiGraphics g, Minecraft mc, Data d) {
        int x = X;
        int y = Y;

        x = drawSeg(g, mc, "总距", C_LABEL, x, y);
        x = drawSeg(g, mc, " 杆位 " + pct(d.leverPct()), C_VALUE, x, y);
        x = drawSeg(g, mc, " → 输出 " + pct(d.collectivePct()), C_VALUE, x, y);
        drawSeg(g, mc, "   动力 " + pct(d.powerPct()), C_VALUE, x, y);
        if (d.leverRatePctPerSec() != 0) {
            
            String rate = String.format(Locale.ROOT, "%+d%%/s", d.leverRatePctPerSec());
            drawSeg(g, mc, "   空格 " + rate, C_ACCENT, x, y);
        }
    }

    
    private static int drawSeg(GuiGraphics g, Minecraft mc, String text, int color,
                               int x, int y) {
        g.drawString(mc.font, text, x, y, color, true);
        return x + mc.font.width(text);
    }

    
    private static void drawField(GuiGraphics g, Minecraft mc, String label, String value,
                                  int labelX, int valueX, int rowY) {
        g.drawString(mc.font, label, labelX, rowY, C_LABEL, true);
        g.drawString(mc.font, value, valueX, rowY, C_VALUE, true);
    }

    

    private static String pct(int v) {
        return v + "%";
    }

    private static String meters(double v, int decimals) {
        if (!Double.isFinite(v)) {
            return "--";
        }
        return String.format(Locale.ROOT, "%." + decimals + "f", v);
    }

    private static String signed(double v, String unit) {
        if (!Double.isFinite(v)) {
            return "--";
        }
        return String.format(Locale.ROOT, "%+.1f%s", v, unit);
    }

    
    private static int wrap360(double deg) {
        int v = (int) Math.round(deg) % 360;
        return v < 0 ? v + 360 : v;
    }
}
