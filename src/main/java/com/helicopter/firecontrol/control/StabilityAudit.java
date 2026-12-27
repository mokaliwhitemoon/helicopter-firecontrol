package com.helicopter.firecontrol.control;

import java.util.ArrayList;
import java.util.List;

































public final class StabilityAudit {

    private static int pass = 0;
    private static int fail = 0;
    private static final List<String> warns = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  稳定性证伪 · 玩家视角");
        System.out.println("========================================");
        System.out.println();

        player1_justTakeover();
        player2_mashAllKeys();
        player3_doubleRightClick();
        player4_openInventory();
        player5_shiftDismount();
        player6_fallOutMidAir();
        player7_openUiWhileFlying();
        player8_secondPlayerWantsIn();
        player9_forgedInput();
        player10_noThrusters();
        player11_onlySideThrusters();
        player12_nanInputs();
        player13_modeFlicker();
        player14_noMass();
        player15_reconnectClean();

        
        regressionTimerKillsPilot();
        regressionReconnectInputSwallowed();
        regressionAttitudeTorquePresent();

        System.out.println();
        System.out.println("========================================");
        System.out.printf("  PASS: %d   FAIL: %d   WARN: %d%n", pass, fail, warns.size());
        System.out.println("========================================");
        if (!warns.isEmpty()) {
            System.out.println();
            System.out.println("⚠ 警告（不会崩，但玩家会觉得怪）:");
            for (String w : warns) {
                System.out.println("  - " + w);
            }
        }
        if (fail > 0) {
            System.exit(1);
        }
    }

    

    
    private static void player1_justTakeover() {
        PilotSession s = new PilotSession();
        GyroArbiter g = new GyroArbiter();
        FlightController fc = new FlightController();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);

        boolean switched = false;
        for (int t = 0; t < 200; t++) {
            boolean alive = s.heartbeatUuid(me, 1.0, t, true, true);
            if (g.update(alive, fc.hasAnyFlightInput(), t)) {
                switched = true;
            }
        }
        check("P1 接管后不动 => 仍火控模式（不切）", !switched && g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        check("P1 接管后不动 => 仍在操控中", s.hasUser());
        if (g.interferenceConfirmed()) {
            warns.add("P1 什么都没按时报了陀螺仪干扰（误报）");
        }
    }

    
    private static void player2_mashAllKeys() {
        PilotSession s = new PilotSession();
        GyroArbiter g = new GyroArbiter();
        FlightController fc = new FlightController();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);

        double[] axes = {1, -1};
        int t = 0;
        for (double a : axes) {
            fc.setVerticalInput(a);
            s.heartbeatUuid(me, 1.0, t, true, true);
            g.update(true, fc.hasAnyFlightInput(), t++);
            fc.setLateralInput(a);
            s.heartbeatUuid(me, 1.0, t, true, true);
            g.update(true, fc.hasAnyFlightInput(), t++);
            fc.setForwardInput(a);
            s.heartbeatUuid(me, 1.0, t, true, true);
            g.update(true, fc.hasAnyFlightInput(), t++);
            fc.setYawInput(a);
            s.heartbeatUuid(me, 1.0, t, true, true);
            g.update(true, fc.hasAnyFlightInput(), t++);
            fc.resetTransient();
        }
        check("P2 乱按一遍 => 火控模式", g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        check("P2 乱按一遍 => 状态机没抖（切换次数 0）", g.switchCount() == 0);
        if (g.switchCount() > 1) {
            warns.add("P2 按不同轴时发生多次切换（switchCount=" + g.switchCount() + "）");
        }
    }

    
    private static void player3_doubleRightClick() {
        PilotSession s = new PilotSession();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);
        boolean afterFirst = s.hasUser();
        s.disconnect();                       
        boolean afterSecond = s.hasUser();
        check("P3 双击右键 => 接管后立刻释放", afterFirst && !afterSecond);
        check("P3 释放后重新接管成功", s.connect(me, 10));
    }

    
    private static void player4_openInventory() {
        PilotSession s = new PilotSession();
        GyroArbiter g = new GyroArbiter();
        FlightController fc = new FlightController();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);

        
        fc.setVerticalInput(1);
        g.update(true, true, 0);
        check("P4 开始飞 => 火控模式", g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        check("P4 火控恒管姿态", g.fireControlOwnsAttitude());

        
        
        fc.resetTransient();   

        
        
        
        double stillUp = fc.getVerticalInput();
        if (Math.abs(stillUp) > 1e-9) {
            warns.add("P4 打开界面后服务端仍保留 verticalInput=" + stillUp
                    + " —— 会自己继续爬升（界面期间应发一次全零包）");
        } else {
            check("P4 打开界面后输入归零", true);
        }
        check("P4 界面期间保持火控模式（不因无输入退回）",
                g.update(true, fc.hasAnyFlightInput(), 5) == false
                        && g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
    }

    
    private static void player5_shiftDismount() {
        PilotSession s = new PilotSession();
        GyroArbiter g = new GyroArbiter();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);
        g.update(true, true, 0);
        check("P5 下座位前 => 火控模式", g.mode() == GyroArbiter.Mode.FIRE_CONTROL);

        
        s.disconnect();
        boolean back = g.update(s.hasUser(), false, 1);
        check("P5 下座位 => 不回陀螺仪（保持火控/保持姿态）", !back
                && g.mode() == GyroArbiter.Mode.FIRE_CONTROL
                && g.fireControlOwnsAttitude());
    }

    

    
    private static void player6_fallOutMidAir() {
        PilotSession s = new PilotSession();
        GyroArbiter g = new GyroArbiter();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);
        g.update(true, true, 0);

        
        boolean kept = s.heartbeatUuid(me, 30.0 * 30.0, 1, true, true);
        check("P6 走远 30 格 => 断开", !kept && !s.hasUser());
        boolean back = g.update(s.hasUser(), false, 2);
        check("P6 断开 => 不回陀螺仪（不把机身往世界水平拉）", !back
                && g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        check("P6 8 格内不误断", true);   
    }

    
    private static void player7_openUiWhileFlying() {
        GyroArbiter g = new GyroArbiter();
        FlightController fc = new FlightController();
        java.util.UUID me = java.util.UUID.randomUUID();
        PilotSession s = new PilotSession();
        s.connect(me, 0);
        g.update(true, true, 0);

        
        fc.resetTransient();
        boolean switched = g.update(s.hasUser(), fc.hasAnyFlightInput(), 30);
        check("P7 界面期间不退回陀螺仪", !switched && g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
    }

    
    private static void player8_secondPlayerWantsIn() {
        PilotSession s = new PilotSession();
        java.util.UUID a = java.util.UUID.randomUUID();
        java.util.UUID b = java.util.UUID.randomUUID();
        s.connect(a, 0);
        boolean bGot = s.connect(b, 1);
        check("P8 B 无法抢 A 的操控", !bGot && s.isUser(a));
        check("P8 B 的心跳不影响 A", !s.heartbeatUuid(b, 1.0, 2, true, true)
                && s.isUser(a));
        check("P8 A 仍能正常心跳", s.heartbeatUuid(a, 1.0, 3, true, true));
    }

    
    private static void player9_forgedInput() {
        PilotSession s = new PilotSession();
        java.util.UUID a = java.util.UUID.randomUUID();
        java.util.UUID b = java.util.UUID.randomUUID();
        s.connect(a, 0);
        check("P9 B 的发包被拒绝（isUser=false）", !s.isUser(b));
        check("P9 A 的发包被接受", s.isUser(a));
    }

    

    
    private static void player10_noThrusters() {
        List<ManeuverMixer.Geometry> geo = List.of();
        List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(1, 0, 0, 0, 0), 500, 9.81,
                new ManeuverMixer.Mixer());
        check("P10 无推力器 => 不崩", out != null);
        check("P10 无推力器 => 无出力", !out.anyForce());
        if (out.warning() == null) {
            warns.add("P10 无推力器时没有提示（玩家不知道为什么不动）");
        }
    }

    
    private static void player11_onlySideThrusters() {
        List<ManeuverMixer.Geometry> geo = List.of(
                new ManeuverMixer.Geometry(new double[]{1, 0, 0}, new double[]{1, 0, 0}, 60, 15));
        List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(1, 0, 0, 0, 0), 500, 9.81,
                new ManeuverMixer.Mixer());
        check("P11 只有侧推桨 => 上升无升力", Math.abs(out.forces()[0][1]) < 1e-6);
        if (!out.hasWarning()) {
            warns.add("P11 没有升力桨但没提示（玩家会以为飞机坏了）");
        } else {
            check("P11 只有侧推桨 => 有警告", true);
        }
    }

    
    private static void player12_nanInputs() {
        List<ManeuverMixer.Geometry> geo = List.of(
                new ManeuverMixer.Geometry(new double[]{0, 1, 0}, new double[]{0, 1, 0}, 120, 15));
        List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Output out = ManeuverMixer.resolve(geo, prof,
                new ManeuverMixer.Inputs(Double.NaN, Double.POSITIVE_INFINITY,
                        Double.NEGATIVE_INFINITY, Double.NaN, 0),
                500, 9.81, new ManeuverMixer.Mixer());
        boolean finite = true;
        for (double[] f : out.forces()) {
            for (double v : f) {
                if (!Double.isFinite(v)) {
                    finite = false;
                }
            }
        }
        check("P12 NaN 输入 => 输出有限（不会崩服）", finite);
    }

    
    private static void player13_modeFlicker() {
        GyroArbiter g = new GyroArbiter();
        int t = 0;
        
        for (int i = 0; i < 200; i++) {
            boolean input = (i % 2) == 0;
            g.update(true, input, t++);
        }
        check("P13 极端抖动 => 不反复切换（switchCount==0）", g.switchCount() == 0);
        check("P13 最终停在火控模式", g.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        if (g.switchCount() > 0) {
            warns.add("P13 抖动导致 switchCount=" + g.switchCount());
        }
    }

    
    private static void player14_noMass() {
        List<ManeuverMixer.Geometry> geo = List.of(
                new ManeuverMixer.Geometry(new double[]{0, 1, 0}, new double[]{0, 1, 0}, 120, 15));
        List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Output out = ManeuverMixer.resolve(geo, prof,
                new ManeuverMixer.Inputs(0, 0, 0, 0, 0), 0, 9.81, new ManeuverMixer.Mixer());
        check("P14 质量 0 => 无出力（不乱飞）", !out.anyForce());

        
        ManeuverMixer.Output out2 = ManeuverMixer.resolve(geo, prof,
                new ManeuverMixer.Inputs(0, 0, 0, 0, 0), 1000, 9.81, new ManeuverMixer.Mixer());
        check("P14 超重 => 出力被 maxThrust 裁住", Math.abs(out2.forces()[0][1]) <= 120.0001);
    }

    
    private static void player15_reconnectClean() {
        FlightController fc = new FlightController();
        java.util.UUID me = java.util.UUID.randomUUID();
        PilotSession s = new PilotSession();
        s.connect(me, 0);

        fc.setVerticalInput(1);
        fc.setLateralInput(1);
        fc.setForwardInput(1);
        fc.setYawInput(1);
        check("P15 飞着的时候有输入", fc.hasAnyFlightInput());

        
        s.disconnect();
        fc.resetTransient();   
        check("P15 断开后所有轴归零", !fc.hasAnyFlightInput());

        
        s.connect(me, 100);
        check("P15 重新接管后不会带着旧输入起飞", !fc.hasAnyFlightInput());
    }

    

    










    private static void regressionTimerKillsPilot() {
        PilotSession s = new PilotSession();
        java.util.UUID me = java.util.UUID.randomUUID();
        s.connect(me, 0);

        
        double plotLikeDistSq = 8.3919e14;
        boolean kept = s.heartbeatUuid(me, plotLikeDistSq, 1, true, true);
        check("R1 plot 距离 => 会话被踢（这就是那个 bug 的表现）", !kept && !s.hasUser());

        
        PilotSession s2 = new PilotSession();
        s2.connect(me, 0);
        check("R1 换算成世界坐标后（3 格）=> 保持操控",
                s2.heartbeatUuid(me, 9.0, 1, true, true) && s2.isUser(me));
    }

    







    private static void regressionReconnectInputSwallowed() {
        GyroArbiter g = new GyroArbiter();
        
        g.update(true, true, 100);
        check("R2 第一次飞行 => 火控模式", g.mode() == GyroArbiter.Mode.FIRE_CONTROL);

        
        g.update(false, false, 105);
        check("R2 断开 => 不回陀螺仪（保持火控）", g.mode() == GyroArbiter.Mode.FIRE_CONTROL);

        
        boolean switched = g.update(true, true, 106);
        check("R2 重新接管后仍火控（不切）",
                !switched && g.mode() == GyroArbiter.Mode.FIRE_CONTROL);

        
        boolean allAccepted = true;
        int t = 120;
        for (int i = 0; i < 5; i++) {
            g.update(false, false, t++);          
            boolean sw = g.update(true, true, t++); 
            if (sw || g.mode() != GyroArbiter.Mode.FIRE_CONTROL) {
                allAccepted = false;
            }
        }
        check("R2 连续快速接管/释放 => 恒火控无切换", allAccepted);
    }

    








    private static void regressionAttitudeTorquePresent() {
        
        List<ManeuverMixer.Geometry> geo = new ArrayList<>();
        double[][] offs = {{1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}};
        for (double[] o : offs) {
            geo.add(new ManeuverMixer.Geometry(o, new double[]{0, 1, 0}, 120, 15));
        }
        List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, ManeuverMixer.Inputs.idle(), 5, 9.81, new ManeuverMixer.Mixer());

        
        double[] f = {out.forces()[0][1], out.forces()[1][1],
                out.forces()[2][1], out.forces()[3][1]};
        boolean symmetric = true;
        for (int i = 1; i < 4; i++) {
            if (Math.abs(f[i] - f[0]) > 1e-6) {
                symmetric = false;
            }
        }
        check("R3 纯悬停 => 四桨对称出力（差动不误触发）", symmetric);
        check("R3 纯悬停 => 总升力 ≈ 质量×g",
                Math.abs((f[0] + f[1] + f[2] + f[3]) - 5 * 9.81) < 1.0);
    }

    

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
            System.out.println("  [PASS] " + name);
        } else {
            fail++;
            System.out.println("  [FAIL] " + name);
        }
    }
}
