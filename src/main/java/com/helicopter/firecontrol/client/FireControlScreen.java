package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.control.UiBindingGeometry;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;






























public class FireControlScreen extends Screen {

    
    private static final int C_BG = 0xFF0E1218;
    private static final int C_PANEL = 0xFF1A2230;
    private static final int C_PANEL_HI = 0xFF232D3D;
    private static final int C_SELECT = 0xFF2E4A6E;
    private static final int C_BORDER = 0xFF3A4A5E;
    private static final int C_BORDER_HI = 0xFF5A7A9A;
    private static final int C_TITLE = 0xFF7FD4FF;
    private static final int C_LABEL = 0xFF7A8A9A;
    private static final int C_VALUE = 0xFFE8F0F8;
    private static final int C_OK = 0xFF4AE04A;
    private static final int C_WARN = 0xFFFFB020;
    private static final int C_ERR = 0xFFFF5555;
    private static final int C_ACCENT = 0xFF3D8BFD;

    
    private static final int LEFT_W = 190;
    private static final int RIGHT_W = 250;
    private static final int GAP = 6;
    private static final int PAD = 6;
    private static final int ROW_H = 13;

    





    private static final int MAX_VISIBLE_ROWS = 8;
    private static final int BTN_H = 13;
    private static final int HEADER_H = 20;

    private final FireControlBlockEntity controller;

    
    private int selected = -1;

    
    private int capturing = -1;

    
    private String hint = "";

    public FireControlScreen(FireControlBlockEntity controller) {
        super(Component.literal("直升机火控核心"));
        this.controller = controller;
        this.selected = controller.getBindings().isEmpty() ? -1 : 0;
    }

    

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xC0000000);

        List<BindTarget> bindings = controller.getBindings();

        Layout L = layout();
        int panelH = L.panelH();
        int totalW = L.totalW();
        int x0 = L.x0();
        int y0 = L.y0();

        
        g.fill(x0 - 2, y0 - 2, x0 + totalW + 2, y0 + panelH + 2, C_BORDER_HI);
        g.fill(x0, y0, x0 + totalW, y0 + panelH, C_BG);

        
        g.fill(x0, y0, x0 + totalW, y0 + HEADER_H, C_PANEL_HI);
        g.drawString(this.font, "直升机火控核心", x0 + PAD, y0 + 6, C_TITLE, false);

        
        String pilot = controller.pilotSession().hasUser() ? "已接管" : "无人接管";
        int pilotColor = controller.pilotSession().hasUser() ? C_OK : C_LABEL;
        g.drawString(this.font, "操控: " + pilot,
                x0 + totalW - 150, y0 + 6, pilotColor, false);

        int cy = y0 + HEADER_H + 4;

        
        int lx = x0 + PAD;
        int rx = x0 + LEFT_W + GAP;
        cy = sectionHeader(g, lx, cy, LEFT_W, "① 已绑定 · " + bindings.size());

        if (bindings.isEmpty()) {
            g.fill(lx, cy, lx + LEFT_W, cy + 22, C_PANEL);
            g.drawString(this.font, "尚无绑定目标", lx + 6, cy + 3, C_LABEL, false);
            g.drawString(this.font, "用扳手右键目标方块绑定", lx + 6, cy + 12, 0xFF5A6A7A, false);
            
        } else {
            int maxRows = MAX_VISIBLE_ROWS;
            int shown = Math.min(bindings.size(), maxRows);
            for (int i = 0; i < shown; i++) {
                boolean sel = i == selected;
                boolean hover = mouseX >= lx && mouseX < lx + LEFT_W
                        && mouseY >= cy && mouseY < cy + ROW_H;
                boolean hoverX = inBox(mouseX, mouseY, lx + LEFT_W - 14, cy + 1, 12, ROW_H - 2);
                g.fill(lx, cy, lx + LEFT_W, cy + ROW_H,
                        sel ? C_SELECT : (hover ? C_PANEL_HI : (i % 2 == 0 ? C_PANEL : C_BG)));
                drawKindStripe(g, bindings.get(i), lx, cy);
                g.drawString(this.font, (i + 1) + ". " + bindings.get(i).kind().displayName(),
                        lx + 8, cy + 3, C_VALUE, false);
                g.drawString(this.font, axisHint(bindings.get(i)), lx + LEFT_W - 52, cy + 3,
                        C_ACCENT, false);
                
                g.drawString(this.font, "×", lx + LEFT_W - 11, cy + 3,
                        hoverX ? C_ERR : 0xFF6A7080, false);
                cy += ROW_H;
            }
            if (bindings.size() > maxRows) {
                g.drawString(this.font, "... 还有 " + (bindings.size() - maxRows) + " 个",
                        lx + 8, cy, C_LABEL, false);
                
            }
        }

        
        
        
        
        List<com.helicopter.firecontrol.binding.BindingCandidate> candidates =
                ClientBindingState.isActive() ? ClientBindingState.getCandidates() : List.of();
        List<com.helicopter.firecontrol.binding.BindingCandidate> unboundCandidates =
                new ArrayList<>();
        for (var c : candidates) {
            if (!c.bound()) {
                unboundCandidates.add(c);
            }
        }

        
        cy = y0 + UiBindingGeometry.bindingBlockEndOffset(HEADER_H, bindings.size()) + UiBindingGeometry.CANDIDATE_GAP;
        cy = sectionHeader(g, lx, cy, LEFT_W, "可绑定 · " + unboundCandidates.size());

        if (!ClientBindingState.isActive()) {
            g.fill(lx, cy, lx + LEFT_W, cy + 22, C_PANEL);
            g.drawString(this.font, "未进入绑定模式", lx + 6, cy + 3, C_LABEL, false);
            g.drawString(this.font, "点下面按钮 或 拿扳手右键方块",
                    lx + 6, cy + 12, 0xFF5A6A7A, false);
            cy += 26;
        } else if (unboundCandidates.isEmpty()) {
            g.fill(lx, cy, lx + LEFT_W, cy + 16, C_PANEL);
            g.drawString(this.font, "附近没有可绑定的方块", lx + 6, cy + 4, C_LABEL, false);
            cy += 20;
        } else {
            int maxRows = UiBindingGeometry.MAX_CANDIDATE_ROWS;
            int shown = Math.min(unboundCandidates.size(), maxRows);
            for (int i = 0; i < shown; i++) {
                var c = unboundCandidates.get(i);
                boolean hover = inBox(mouseX, mouseY, lx, cy, LEFT_W, ROW_H);
                g.fill(lx, cy, lx + LEFT_W, cy + ROW_H,
                        hover ? C_SELECT : (i % 2 == 0 ? C_PANEL : C_BG));
                g.drawString(this.font,
                        "+ " + shortCoord(c.pos()), lx + 8, cy + 3,
                        hover ? 0xFFFFFFFF : C_VALUE, false);
                
                g.drawString(this.font, "绑定", lx + LEFT_W - 30, cy + 3,
                        hover ? C_OK : 0xFF4A6A4A, false);
                cy += ROW_H;
            }
            if (unboundCandidates.size() > maxRows) {
                g.drawString(this.font, "... 还有 " + (unboundCandidates.size() - maxRows) + " 个",
                        lx + 8, cy, C_LABEL, false);
                cy += 11;
            }
        }

        
        int ry = y0 + HEADER_H + 4;
        ry = sectionHeader(g, rx, ry, RIGHT_W, "② 调整数值");

        if (selected < 0 || selected >= bindings.size()) {
            g.drawString(this.font, "左侧点选一个绑定目标", rx + 4, ry + 2, C_LABEL, false);
            ry += 40;
        } else {
            ry = drawBindingDetail(g, rx, ry, bindings.get(selected), mouseX, mouseY);
        }

        ry += 6;

        
        ry = sectionHeader(g, rx, ry, RIGHT_W, "③ 按键映射");
        guardCapturing();
        ry = drawKeys(g, rx, ry, mouseX, mouseY);

        
        String footer = capturing >= 0
                ? "§e按下要绑定的键…（ESC 取消）"
                : (hint.isEmpty()
                ? "左键点选 · × 解绑 · 绑定模式用扳手右键方块开启 · ESC 关闭"
                : hint);
        g.drawCenteredString(this.font, footer, x0 + totalW / 2, y0 + panelH - 11, 0xFF8899AA);

        
        
        
        
        
        
        
        
        
        int noseBtnW = 64;
        int noseBtnH = 12;
        int noseBtnX = x0 + totalW - noseBtnW - PAD;
        int noseBtnY = y0 + panelH - 26;

        boolean noseHover = inBox(mouseX, mouseY, noseBtnX, noseBtnY, noseBtnW, noseBtnH);
        boolean noseActive = ClientNoseConfig.isConfiguring();
        g.fill(noseBtnX, noseBtnY, noseBtnX + noseBtnW, noseBtnY + noseBtnH,
                noseActive ? 0xCC881818 : (noseHover ? C_PANEL_HI : C_PANEL));
        g.drawString(this.font,
                noseActive ? "完成配置" : "配置机头",
                noseBtnX + 4, noseBtnY + 2,
                noseActive ? 0xFFFF8888 : C_VALUE, false);

        
        if (noseActive) {
            String nHint = ClientNoseConfig.hint();
            g.drawString(this.font, nHint,
                    x0 + PAD, y0 + panelH - 11 - 14, 0xFFE0E0A0, false);
        }

        if (capturing >= 0) {
            
            int bx = rx + PAD;
            int by = y0 + panelH - 26;
            int boxRight = noseBtnX - 4;
            if (boxRight > bx) {
                g.fill(bx, by, boxRight, by + 14, 0x44FFB020);
            }
        }
    }

    
    private int drawBindingDetail(GuiGraphics g, int x, int y, BindTarget t, int mouseX, int mouseY) {
        y = row(g, x, y, "类型", t.kind().displayName(), C_VALUE);
        y = row(g, x, y, "坐标", t.pos().getX() + ", " + t.pos().getY() + ", " + t.pos().getZ(), C_LABEL);
        y = row(g, x, y, "所在", t.isOnSubLevel() ? "飞行器（plot 坐标）" : "世界", C_ACCENT);

        
        
        BindTarget.ThrustAxis axis = t.resolvedThrustAxis();
        String axisText = axis == null ? "未知（自动）" : axis.displayName();
        y = row(g, x, y, "推力轴", axisText, C_ACCENT);

        
        String capability = capabilityOf(t);
        y = row(g, x, y, "实际能力", capability, C_OK);

        
        g.drawString(this.font, "§8方向由方块朝向自动判定（固定）", x + 4, y + 1, 0xFF55667A, false);
        return y + 12;
    }

    
    private int drawKeys(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        String[] names = {"上升", "下降", "前进", "后退", "左移", "右移", "左偏航", "右偏航"};
        String[] keys = ClientInputHandler.currentKeyNames();
        for (int i = 0; i < names.length; i++) {
            boolean sel = i == capturing;
            boolean hover = mouseX >= x + 70 && mouseX < x + RIGHT_W - PAD
                    && mouseY >= y && mouseY < y + BTN_H;
            g.fill(x + 70, y, x + RIGHT_W - PAD, y + BTN_H,
                    sel ? 0x66FFB020 : (hover ? C_PANEL_HI : C_PANEL));
            g.drawString(this.font, names[i], x + 4, y + 3, C_LABEL, false);
            g.drawString(this.font, sel ? "按下键…" : keys[i],
                    x + 74, y + 3, sel ? C_WARN : C_VALUE, false);
            y += BTN_H + 1;
        }
        return y + 2;
    }

    

    
    private record Layout(int x0, int y0, int totalW, int panelH) {
    }

    






    private Layout layout() {
        List<BindTarget> bindings = controller.getBindings();

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        int leftH = UiBindingGeometry.leftColumnHeight(HEADER_H, bindings.size(),
                ClientBindingState.isActive(), unboundCandidateCount());
        int rightH = rightColumnHeight(bindings.size());
        int panelH = Math.max(leftH, rightH);

        int totalW = LEFT_W + GAP + RIGHT_W;
        int x0 = (this.width - totalW) / 2;
        int y0 = (this.height - panelH) / 2;
        return new Layout(x0, y0, totalW, panelH);
    }

    
    private static int unboundCandidateCount() {
        int n = 0;
        if (ClientBindingState.isActive()) {
            for (var c : ClientBindingState.getCandidates()) {
                if (!c.bound()) {
                    n++;
                }
            }
        }
        return n;
    }

    






    private int rightColumnHeight(int bindingCount) {
        
        int h = 4 + 16;

        if (bindingCount <= 0) {
            h += 40;                       
        } else {
            h += 11 * 3;                   
            h += 11;                       
            h += 11;                       
            h += 12;                       
            h += 6;                        
        }
        h += 16;                           
        h += FlightKeyRowCount * (BTN_H + 1);   
        h += 14;                           
        return h;
    }

    
    private static final int FlightKeyRowCount = 8;

    

    private int sectionHeader(GuiGraphics g, int x, int y, int w, String title) {
        g.fill(x, y, x + w, y + 1, C_BORDER);
        g.drawString(this.font, title, x, y + 3, C_TITLE, false);
        g.fill(x, y + 13, x + w, y + 14, C_BORDER);
        return y + 16;
    }

    private int row(GuiGraphics g, int x, int y, String label, String value, int valueColor) {
        g.drawString(this.font, label, x + 4, y + 1, C_LABEL, false);
        g.drawString(this.font, value, x + 70, y + 1, valueColor, false);
        return y + 11;
    }

    private void drawKindStripe(GuiGraphics g, BindTarget t, int x, int y) {
        g.fill(x, y, x + 3, y + ROW_H, kindColor(t.kind()));
    }

    private static int kindColor(BindTarget.Kind kind) {
        return switch (kind) {
            case PROPELLER_UP -> C_OK;
            case PROPELLER_TILTED -> C_ACCENT;
            case GYROSCOPE -> 0xFFB060FF;
            case GYROSCOPE_STABILIZER -> 0xFF70E0FF;
            case REMOTE_TERMINAL -> 0xFFFFD24A;
            case HOT_AIR -> 0xFFFF8040;
            case STEAM_VENT -> 0xFFC0C8D0;
            case RCS_THRUSTER -> 0xFFFF40A0;
            case SWIVEL_BEARING -> 0xFF40D0C0;
            case THRUSTER -> 0xFF90B0D0;
            case SEAT -> C_WARN;
            
            case NOSE_MARKER -> 0xFF44FFEE;
            case UNKNOWN -> C_ERR;
        };
    }

    
    private static String shortCoord(net.minecraft.core.BlockPos p) {
        return (p.getX() & 0xFFF) + ", " + p.getY() + ", " + (p.getZ() & 0xFFF);
    }

    
    private static String axisHint(BindTarget t) {
        BindTarget.ThrustAxis axis = t.resolvedThrustAxis();
        if (axis == null) {
            return "自动";
        }
        return switch (axis) {
            case LIFT -> "上下";
            case LATERAL -> "左右";
            case LONGITUDINAL -> "前后";
            case STABILIZER -> "平衡";
        };
    }

    
    private String capabilityOf(BindTarget t) {
        if (!BindTarget.isThrusterKind(t.kind())) {
            return t.kind() == BindTarget.Kind.GYROSCOPE_STABILIZER ? "稳定姿态" : "不产生推力";
        }
        var profiles = controller.runtime().profiles();
        var bindings = controller.getBindings();
        int idx = bindings.indexOf(t);
        if (idx < 0 || idx >= profiles.size()) {
            return "未计算（飞行中才更新）";
        }
        return com.helicopter.firecontrol.control.ManeuverMixer.describe(profiles.get(idx));
    }

    

    
    private void guardCapturing() {
        if (capturing >= 0 && ClientInputHandler.currentKeyNames() == null) {
            capturing = -1;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        
        if (capturing >= 0) {
            return true;
        }
        
        
        
        {
            int totalW = LEFT_W + GAP + RIGHT_W;
            int x0 = (this.width - totalW) / 2;
            int panelH = layout().panelH();
            int y0 = (this.height - panelH) / 2;
            int noseBtnW = 64;
            int noseBtnH = 12;
            int noseBtnX = x0 + totalW - noseBtnW - PAD;
            int noseBtnY = y0 + panelH - 26;

            if (inBox(mouseX, mouseY, noseBtnX, noseBtnY, noseBtnW, noseBtnH)) {
                if (ClientNoseConfig.isConfiguring()) {
                    
                    ClientNoseConfig.end();
                    this.hint = "§a机头配置已结束";
                } else {
                    
                    
                    
                    
                    
                    
                    
                    
                    
                    
                    
                    
                    if (com.helicopter.firecontrol.client.ClientBindingState.isActive()) {
                        this.hint = "§e注意：绑定模式仍开着。机头配置优先，右键方块是【记机头】";
                    } else {
                        this.hint = ClientNoseConfig.hint();
                    }
                    ClientNoseConfig.begin(controller.getBlockPos());
                }
                return true;
            }
        }

        List<BindTarget> bindings = controller.getBindings();
        Layout L = layout();
        int panelH = L.panelH();
        int totalW = L.totalW();
        int x0 = L.x0();
        int y0 = L.y0();
        int lx = x0 + PAD;
        int rx = x0 + LEFT_W + GAP;

        
        int cy = y0 + UiBindingGeometry.bindingBlockTopOffset(HEADER_H);
        for (int i = 0; i < Math.min(bindings.size(), MAX_VISIBLE_ROWS); i++) {
            
            if (inBox(mouseX, mouseY, lx + LEFT_W - 14, cy + 1, 12, ROW_H - 2)) {
                BindTarget t = bindings.get(i);
                com.helicopter.firecontrol.network.FireControlConfigPayload.sendUnbind(
                        controller.getBlockPos(), t.pos());
                this.hint = "已解除绑定：" + t.kind().displayName();
                if (selected >= bindings.size() - 1) {
                    selected = Math.max(0, bindings.size() - 2);
                }
                return true;
            }
            if (inBox(mouseX, mouseY, lx, cy, LEFT_W, ROW_H)) {
                this.selected = i;
                this.hint = "";
                return true;
            }
            cy += ROW_H;
        }

        
        
        
        int unboundCy = y0 + UiBindingGeometry.candidateBlockTopOffset(HEADER_H, bindings.size());
        if (ClientBindingState.isActive()) {
            List<com.helicopter.firecontrol.binding.BindingCandidate> unbound = new ArrayList<>();
            for (var c : ClientBindingState.getCandidates()) {
                if (!c.bound()) {
                    unbound.add(c);
                }
            }
            for (int i = 0; i < Math.min(unbound.size(), UiBindingGeometry.MAX_CANDIDATE_ROWS); i++) {
                if (inBox(mouseX, mouseY, lx, unboundCy, LEFT_W, ROW_H)) {
                    var c = unbound.get(i);
                    
                    
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                            new com.helicopter.firecontrol.network.BindRequestPayload(
                                    controller.getBlockPos(), c.pos()));
                    this.hint = "已请求绑定 " + shortCoord(c.pos());
                    return true;
                }
                unboundCy += ROW_H;
            }
        }

        
        int ry = y0 + HEADER_H + 4 + 16;
        if (selected >= 0 && selected < bindings.size()) {
            
            ry = ry + 11 * 3 + 11 + 11 + 12 + 6;
        } else {
            ry = y0 + HEADER_H + 4 + 16 + 40 + 6;
        }

        
        int keysY = ry + 16;
        for (int i = 0; i < 8; i++) {
            if (inBox(mouseX, mouseY, rx + 70, keysY, RIGHT_W - PAD - 70, BTN_H)) {
                capturing = (capturing == i) ? -1 : i;
                return true;
            }
            keysY += BTN_H + 1;
        }

        
        
        

        return super.mouseClicked(mouseX, mouseY, button);
    }

    

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (capturing >= 0) {
            
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                capturing = -1;
                return true;
            }
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN) {
                return true;
            }
            String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(keyCode, scanCode);
            if (name == null || name.isEmpty()) {
                
                name = fallbackKeyName(keyCode);
            }
            if (name != null) {
                com.helicopter.firecontrol.network.FireControlConfigPayload.sendSetKey(
                        controller.getBlockPos(), capturing, keyCode, name.toUpperCase());
                this.hint = "已请求绑定为「" + name.toUpperCase() + "」";
                capturing = -1;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    
    private static String fallbackKeyName(int keyCode) {
        return switch (keyCode) {
            case org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE -> "空格";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_SHIFT -> "左Shift";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT -> "右Shift";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL -> "左Ctrl";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_CONTROL -> "右Ctrl";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT -> "左Alt";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_ALT -> "右Alt";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_TAB -> "Tab";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER -> "回车";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_UP -> "↑";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN -> "↓";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT -> "←";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT -> "→";
            default -> null;
        };
    }

    
    @Override
    public void onClose() {
        capturing = -1;
        super.onClose();
    }

    @Override
    public void removed() {
        capturing = -1;
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        
        return false;
    }

    private static boolean inBox(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
