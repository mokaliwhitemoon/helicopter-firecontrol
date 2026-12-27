package com.helicopter.firecontrol.control;

import org.joml.Vector3d;






final class ManeuverMixerTest {

    private final java.util.function.BiConsumer<String, Boolean> check;

    ManeuverMixerTest(java.util.function.BiConsumer<String, Boolean> check) {
        this.check = check;
    }

    
    private static java.util.List<ManeuverMixer.Geometry> helicopterLayout() {
        
        ManeuverMixer.Geometry gyro = new ManeuverMixer.Geometry(
                new double[]{0, 1.5, 0}, new double[]{0, 1, 0}, 120.0, 15.0);

        
        ManeuverMixer.Geometry east = new ManeuverMixer.Geometry(
                new double[]{1, 0, 0}, new double[]{1, 0, 0}, 60.0, 15.0);
        ManeuverMixer.Geometry west = new ManeuverMixer.Geometry(
                new double[]{-1, 0, 0}, new double[]{-1, 0, 0}, 60.0, 15.0);
        ManeuverMixer.Geometry south = new ManeuverMixer.Geometry(
                new double[]{0, 0, 1}, new double[]{0, 0, 1}, 60.0, 15.0);
        ManeuverMixer.Geometry north = new ManeuverMixer.Geometry(
                new double[]{0, 0, -1}, new double[]{0, 0, -1}, 60.0, 15.0);

        return java.util.List.of(gyro, east, west, south, north);
    }

    void run() {
        testProfiles();
        testHoverOnlyLift();
        testLiftUp();
        testLateralUsesSideProps();
        testNoSidePropsWarning();
        testYawUsesBothSides();
        testFreshnessBlocksReverse();
        testClampToMaxThrust();
        testNaNInputsIgnored();
    }

    

    private void testProfiles() {
        java.util.List<ManeuverMixer.Geometry> geo = helicopterLayout();
        java.util.List<ManeuverMixer.Profile> p = ManeuverMixer.analyze(geo);

        check.accept("mixer: 陀螺仪螺旋桨能出上下", p.get(0).canLift());
        check.accept("mixer: 陀螺仪螺旋桨不出左右", p.get(0).lateralWeight() < 1.0e-6);
        check.accept("mixer: 东向螺旋桨出左右", p.get(1).lateralWeight() > 0.9);
        check.accept("mixer: 东向螺旋桨不能出上下", p.get(1).liftWeight() < 1.0e-6);
        check.accept("mixer: 南向螺旋桨出前后", p.get(3).longitudinalWeight() > 0.9);
        check.accept("mixer: 描述包含 上下", ManeuverMixer.describe(p.get(0)).contains("上下"));
        check.accept("mixer: 侧推描述不含 上下",
                !ManeuverMixer.describe(p.get(1)).contains("上下"));
    }

    

    private void testHoverOnlyLift() {
        java.util.List<ManeuverMixer.Geometry> geo = helicopterLayout();
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        
        
        
        double mass = 10.0;
        double g = 9.81;
        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, ManeuverMixer.Inputs.idle(), mass, g, m);

        double totalY = 0;
        for (double[] f : out.forces()) {
            totalY += f[1];
        }
        check.accept("mixer: 无输入 = 悬停升力 ≈ 质量×g", Math.abs(totalY - mass * g) < 1.0);
        check.accept("mixer: 无输入 = 只有升力桨出力",
                Math.abs(out.forces()[1][0]) < 1.0e-9 && Math.abs(out.forces()[1][2]) < 1.0e-9);
    }

    

    private void testLiftUp() {
        java.util.List<ManeuverMixer.Geometry> geo = helicopterLayout();
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        double mass = 6.0;   
        double g = 9.81;
        ManeuverMixer.Output idle = ManeuverMixer.resolve(
                geo, prof, ManeuverMixer.Inputs.idle(), mass, g, m);
        ManeuverMixer.Output up = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(1, 0, 0, 0, 0), mass, g, m);

        
        
        check.accept("mixer: 上升 > 悬停", up.forces()[0][1] > idle.forces()[0][1]);
        check.accept("mixer: 上升只有升力桨出力",
                Math.abs(up.forces()[1][0] - idle.forces()[1][0]) < 1.0e-9);
    }

    

    private void testLateralUsesSideProps() {
        java.util.List<ManeuverMixer.Geometry> geo = helicopterLayout();
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        double mass = 1000.0;
        double g = 9.81;
        ManeuverMixer.Output idle = ManeuverMixer.resolve(
                geo, prof, ManeuverMixer.Inputs.idle(), mass, g, m);
        ManeuverMixer.Output right = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(0, 1, 0, 0, 0), mass, g, m);

        double idleLiftX = idle.forces()[0][0];
        double rightLiftX = right.forces()[0][0];
        check.accept("mixer: 向右时升力桨不横向出力", Math.abs(rightLiftX - idleLiftX) < 1.0e-9);

        double sideX = right.forces()[1][0] + right.forces()[2][0];
        check.accept("mixer: 向右时侧推桨有正 X 力", sideX > 1.0);
        check.accept("mixer: 向右时侧推桨不出 Y", Math.abs(right.forces()[1][1]) < 1.0e-9);
        
        check.accept("mixer: 向右时反方向桨不出力", Math.abs(right.forces()[2][0]) < 1.0e-9);

        
        ManeuverMixer.Output left = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(0, -1, 0, 0, 0), mass, g, m);
        check.accept("mixer: 向左时西向桨出负 X", left.forces()[2][0] < -1.0);
        check.accept("mixer: 向左时东向桨不出力", Math.abs(left.forces()[1][0]) < 1.0e-9);
    }

    

    private void testNoSidePropsWarning() {
        
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 1.5, 0}, new double[]{0, 1, 0}, 120, 15));
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(0, 1, 0, 0, 0), 10, 9.81, m);
        check.accept("mixer: 无侧推桨 -> 有警告", out.hasWarning());
        check.accept("mixer: 无侧推桨 -> 侧向力为 0",
                Math.abs(out.forces()[0][0]) < 1.0e-9);
        
        check.accept("mixer: 无侧推桨时升力仍在", out.forces()[0][1] > 90.0);
    }

    

    private void testYawUsesBothSides() {
        
        
        
        
        
        
        
        
        
        
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                
                new ManeuverMixer.Geometry(new double[]{1, 0, 0}, new double[]{0, 0, 1}, 60, 15),
                
                new ManeuverMixer.Geometry(new double[]{-1, 0, 0}, new double[]{0, 0, -1}, 60, 15));
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(0, 0, 0, 1, 0), 5, 9.81, m);
        
        
        check.accept("mixer: 方向相反的桨对正向偏航不出力",
                Math.abs(out.forces()[0][2]) < 1.0e-9
                        && Math.abs(out.forces()[1][2]) < 1.0e-9);

        
        ManeuverMixer.Output neg = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(0, 0, 0, -1, 0), 5, 9.81,
                new ManeuverMixer.Mixer());
        double tauY = 0;
        for (int i = 0; i < 2; i++) {
            double[] r = geo.get(i).offset();
            tauY += r[2] * neg.forces()[i][0] - r[0] * neg.forces()[i][2];
        }
        check.accept("mixer: 侧面法线桨在正确方向产生偏航力矩", tauY < -1.0e-6);

        
        for (int i = 0; i < 2; i++) {
            double[] n = geo.get(i).normal();
            double[] f = neg.forces()[i];
            double par = n[0] * f[0] + n[1] * f[1] + n[2] * f[2];
            check.accept("mixer: 偏航出力沿法线正向 #" + i, par >= -1.0e-9);
        }

        
        java.util.List<ManeuverMixer.Geometry> flat = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{1, 0, 0}, new double[]{1, 0, 0}, 60, 15));
        ManeuverMixer.Profile fp = ManeuverMixer.analyze(flat).get(0);
        check.accept("mixer: 朝外水平侧推桨无偏航能力", fp.yawWeight() < 1.0e-9);
    }

    

    private void testFreshnessBlocksReverse() {
        
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{1, 0, 0}, new double[]{1, 0, 0}, 60, 15));
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        ManeuverMixer.resolve(geo, prof, new ManeuverMixer.Inputs(0, 1, 0, 0, 0), 500, 9.81, m);
        ManeuverMixer.Output back = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(0, -1, 0, 0, 0), 500, 9.81, m);

        check.accept("mixer: 反向指令被新鲜度锁死",
                Math.abs(back.forces()[0][0]) < 1.0e-9);
    }

    

    private void testClampToMaxThrust() {
        
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{0, 1, 0}, 5.0, 15));
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(1, 0, 0, 0, 0), 10000, 9.81, m);
        double mag = Math.sqrt(out.forces()[0][0] * out.forces()[0][0]
                + out.forces()[0][1] * out.forces()[0][1]
                + out.forces()[0][2] * out.forces()[0][2]);
        check.accept("mixer: 出力不超过 maxThrust", mag <= 5.0 + 1.0e-6);
    }

    

    private void testNaNInputsIgnored() {
        java.util.List<ManeuverMixer.Geometry> geo = helicopterLayout();
        java.util.List<ManeuverMixer.Profile> prof = ManeuverMixer.analyze(geo);
        ManeuverMixer.Mixer m = new ManeuverMixer.Mixer();

        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, prof, new ManeuverMixer.Inputs(Double.NaN, Double.POSITIVE_INFINITY,
                        0, 0, 0), 1000, 9.81, m);

        boolean finite = true;
        for (double[] f : out.forces()) {
            for (double v : f) {
                if (!Double.isFinite(v)) {
                    finite = false;
                }
            }
        }
        check.accept("mixer: NaN/Inf 输入 -> 输出仍是有限值", finite);
    }

    

    @SuppressWarnings("unused")
    private static Vector3d v(double x, double y, double z) {
        return new Vector3d(x, y, z);
    }
}
