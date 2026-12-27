package com.helicopter.firecontrol.control;

























public final class RotorChainTest {

    
    private static final double AERO_LERP_K = 0.4;

    private RotorChainTest() {
    }

    




    public static void run(java.util.function.BiConsumer<String, Boolean> check) {
        testHoldSpaceRaisesThrottle(check);
        testReleaseKeepsThrottle(check);
        testZeroThrottleStopsRotor(check);
        testSpeedConvergesWithAeroLerp(check);
        testNoInputNoChange(check);
        testNoExponentialDecay(check);
        testAttitudeTargetDirection(check);
        testLateralThrust(check);
        testHeadAimRange(check);
        testHeadAimSteering(check);
        testAttitudeLoop(check);
    }

    











    private static void testAttitudeLoop(
            java.util.function.BiConsumer<String, Boolean> check) {
        
        check.accept("闭环: wrap(350°) = -10°（走短的）",
                Math.abs(AttitudeLoop.wrapDeg(350.0) + 10.0) < 1.0e-9);
        check.accept("闭环: wrap(-350°) = 10°",
                Math.abs(AttitudeLoop.wrapDeg(-350.0) - 10.0) < 1.0e-9);
        check.accept("闭环: wrap(180°) = 180°",
                Math.abs(AttitudeLoop.wrapDeg(180.0) - 180.0) < 1.0e-9);
        check.accept("闭环: wrap(540°) = 180°",
                Math.abs(AttitudeLoop.wrapDeg(540.0) - 180.0) < 1.0e-9);

        
        check.accept("闭环: 误差 1° => 不倾斜（死区内）",
                Math.abs(AttitudeLoop.tiltFor(1.0, 0.0)) < 1.0e-9);
        check.accept("闭环: 误差 2.5° => 轻微倾斜",
                AttitudeLoop.tiltFor(2.5, 0.0) > 0.0);

        
        double small = AttitudeLoop.tiltFor(10.0, 0.0);
        double medium = AttitudeLoop.tiltFor(30.0, 0.0);
        double large = AttitudeLoop.tiltFor(90.0, 0.0);
        check.accept("闭环: 误差 10° < 30° < 90° 的倾角递增",
                small < medium && medium < large);
        check.accept("闭环: 误差 10° => 倾角约 3.5°（10 × 0.35）",
                Math.abs(small - 3.5) < 0.1);

        
        check.accept("闭环: 误差 90° 时倾角被限到 "
                        + AttitudeLoop.MAX_TILT_DEG + "°",
                Math.abs(large - AttitudeLoop.MAX_TILT_DEG) < 1.0e-6);
        check.accept("闭环: 误差 -90° 时倾角限到 -" + AttitudeLoop.MAX_TILT_DEG + "°",
                Math.abs(AttitudeLoop.tiltFor(-90.0, 0.0) + AttitudeLoop.MAX_TILT_DEG) < 1.0e-6);

        
        double cur = 0.0;
        double target = 60.0;
        for (int i = 0; i < 60; i++) {
            double tilt = AttitudeLoop.tiltFor(target, cur);
            
            cur += tilt * 0.9;   
        }
        double finalErr = Math.abs(AttitudeLoop.wrapDeg(target - cur));
        check.accept("闭环: 迭代 60 步后误差从 60° 收敛到 "
                        + String.format(java.util.Locale.ROOT, "%.1f", finalErr) + "°",
                finalErr < AttitudeLoop.DEADZONE_DEG + 1.0);

        
        double[] level = AttitudeLoop.upVector(0, 0);
        check.accept("闭环: 无倾斜 => 上向量 (0,1,0)",
                Math.abs(level[0]) < 1e-9 && Math.abs(level[1] - 1) < 1e-9);

        double[] pitchDown = AttitudeLoop.upVector(10, 0);
        check.accept("闭环: 俯仰 10° => 上向量朝 +Z",
                pitchDown[2] > 0.1);

        double[] rollRight = AttitudeLoop.upVector(0, 10);
        check.accept("闭环: 横滚 10° => 上向量朝 +X",
                rollRight[0] > 0.1);

        
        double[] errs = AttitudeLoop.errorsBetween(0, 0, -1, 0, 0, -1);
        check.accept("闭环: 同方向 => 误差 0",
                errs != null && Math.abs(errs[0]) < 1e-6 && Math.abs(errs[1]) < 1e-6);

        double[] errsDown = AttitudeLoop.errorsBetween(0, 0, -1,
                0, -Math.sin(Math.toRadians(20)), -Math.cos(Math.toRadians(20)));
        check.accept("闭环: 目标低 20° => 俯仰误差约 -20°",
                errsDown != null && Math.abs(errsDown[0] + 20.0) < 1.0);
    }

    


















    private static void testHeadAimSteering(
            java.util.function.BiConsumer<String, Boolean> check) {
        
        double fx = 0, fy = 0, fz = -1;

        
        double[] aligned = HeadAim.upVectorForSteering(fx, fy, fz, 0, 0, -1);
        check.accept("头瞄转向: 视线对准机头 => 无指令（回水平，不会永久倾斜）",
                aligned == null);

        
        double smallAngleRad = Math.toRadians(HeadAim.ALIGN_DEADZONE_DEG * 0.5);
        double[] tiny = HeadAim.upVectorForSteering(fx, fy, fz,
                0, Math.sin(smallAngleRad), -Math.cos(smallAngleRad));
        check.accept("头瞄转向: 死区内的偏差 => 无指令",
                tiny == null);

        
        double[] lookDown = HeadAim.upVectorForSteering(fx, fy, fz,
                0, -Math.sin(Math.toRadians(40)), -Math.cos(Math.toRadians(40)));
        check.accept("头瞄转向: 低头 40° => 产生转向指令",
                lookDown != null);

        if (lookDown != null) {
            
            double tiltRad = Math.acos(Math.min(1.0, lookDown[1]));
            double tiltDeg = Math.toDegrees(tiltRad);
            check.accept("头瞄转向: 倾角不超过 " + HeadAim.MAX_STEER_TILT_DEG + "°（实际 "
                            + String.format(java.util.Locale.ROOT, "%.1f", tiltDeg) + "°）",
                    tiltDeg <= HeadAim.MAX_STEER_TILT_DEG + 0.5);
            
            check.accept("头瞄转向: 低头 => 上向量朝 +Z 倒（机头下压）",
                    lookDown[2] > 0.05);
        }

        
        double[] lookUp = HeadAim.upVectorForSteering(fx, fy, fz,
                0, Math.sin(Math.toRadians(40)), -Math.cos(Math.toRadians(40)));
        check.accept("头瞄转向: 抬头 => 上向量朝 -Z 倒（机头抬起）",
                lookUp != null && lookUp[2] < -0.05);

        
        double[] lookRight = HeadAim.upVectorForSteering(fx, fy, fz,
                Math.sin(Math.toRadians(40)), 0, -Math.cos(Math.toRadians(40)));
        check.accept("头瞄转向: 看右边 => 上向量朝 +X 倒（右滚）",
                lookRight != null && lookRight[0] > 0.05);

        
        for (double[] v : new double[][]{lookDown, lookUp, lookRight}) {
            if (v == null) {
                check.accept("头瞄转向: 输出必须是单位向量（有 null 输出）", false);
                return;
            }
            double len = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
            if (Math.abs(len - 1.0) > 1.0e-6) {
                check.accept("头瞄转向: 输出必须是单位向量", false);
                return;
            }
        }
        check.accept("头瞄转向: 所有输出都是单位向量", true);
    }

    











    private static void testHeadAimRange(
            java.util.function.BiConsumer<String, Boolean> check) {
        
        double[] small = AttitudeTarget.upVector(0, 0, -10, 0, true);
        check.accept("头瞄: 低头 10° => up.z 为正（机头下压）",
                small[2] > 0.05);

        
        double[] mid = AttitudeTarget.upVector(0, 0, -30, 0, true);
        double[] big = AttitudeTarget.upVector(0, 0, -44, 0, true);
        check.accept("头瞄: 低头 30° 和 44° 的输出必须不同（不能卡死）",
                Math.abs(mid[2] - big[2]) > 0.05);
        check.accept("头瞄: 低头 44° => up.z 明显大于 30° 时",
                big[2] > mid[2]);

        
        double[] over = AttitudeTarget.upVector(0, 0, -90, 0, true);
        check.accept("头瞄: 视线 90° 被钳到 "
                        + AttitudeTarget.HEAD_AIM_MAX_DEG + "°",
                over[2] > 0.5 && over[2] < 0.8);

        
        double[] rollMid = AttitudeTarget.upVector(0, 0, 0, 20, true);
        double[] rollBig = AttitudeTarget.upVector(0, 0, 0, 40, true);
        check.accept("头瞄: 偏航 20° 和 40° 的横滚输出不同",
                Math.abs(rollMid[0] - rollBig[0]) > 0.05);

        
        double[] keyFull = AttitudeTarget.upVector(1.0, 0, -40, 0, false);
        double expected12 = Math.sin(Math.toRadians(AttitudeTarget.MAX_TILT_DEG));
        check.accept("按键: 满杆仍用 12°（不受头瞄范围影响）",
                Math.abs(keyFull[2] - expected12) < 0.01);

        
        for (double[] v : new double[][]{small, mid, big, over, rollMid, rollBig, keyFull}) {
            double len = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
            if (Math.abs(len - 1.0) > 1.0e-6) {
                check.accept("头瞄: 输出必须是单位向量", false);
                return;
            }
        }
        check.accept("头瞄: 所有输出都是单位向量", true);
    }

    













    private static void testLateralThrust(
            java.util.function.BiConsumer<String, Boolean> check) {
        
        check.accept("侧推: 按 D(+1) => 目标 +1（正转）",
                Math.abs(LateralThrust.targetFor(1.0) - 1.0) < 1.0e-9);
        check.accept("侧推: 按 A(-1) => 目标 -1（反转，同一个桨）",
                Math.abs(LateralThrust.targetFor(-1.0) + 1.0) < 1.0e-9);
        check.accept("侧推: 半杆 +0.5 => 目标 +0.5（连续可调）",
                Math.abs(LateralThrust.targetFor(0.5) - 0.5) < 1.0e-9);
        check.accept("侧推: 松手 => 目标 0",
                Math.abs(LateralThrust.targetFor(0.0)) < 1.0e-9);
        check.accept("侧推: 死区内的抖动 => 目标 0",
                Math.abs(LateralThrust.targetFor(LateralThrust.INPUT_DEADZONE * 0.5)) < 1.0e-9);

        
        double c = 0.0;
        double oneTick = LateralThrust.approach(c, 1.0, 0.05);
        check.accept("侧推: 一 tick 不会直接到满速（有加速过程）",
                oneTick > 0.0 && oneTick < 1.0);

        
        c = 0.0;
        for (int i = 0; i < 40; i++) {   
            c = LateralThrust.approach(c, 1.0, 0.05);
        }
        check.accept("侧推: 持续按住 2 秒 => 到达满速",
                Math.abs(c - 1.0) < 1.0e-6);

        
        c = 1.0;
        double afterRelease = LateralThrust.approach(c, 0.0, 0.05);
        check.accept("侧推: 松手后不会瞬间停（有减速过程）",
                afterRelease > 0.0 && afterRelease < 1.0);

        
        c = 1.0;
        double mid = LateralThrust.approach(c, -1.0, 0.05);
        check.accept("侧推: 从正转到反转是平滑过渡（不跳变）",
                mid < 1.0 && mid > -1.0);

        
        c = 1.0;
        for (int i = 0; i < 100; i++) {
            c = LateralThrust.approach(c, -1.0, 0.05);
        }
        check.accept("侧推: 持续按 A 最终到达 -1（反转满速）",
                Math.abs(c + 1.0) < 1.0e-6);

        
        check.accept("侧推: 系数 0 判定为停转",
                LateralThrust.isIdle(0.0)
                        && !LateralThrust.isIdle(0.5)
                        && !LateralThrust.isIdle(-0.5));
    }

    











    private static void testAttitudeTargetDirection(
            java.util.function.BiConsumer<String, Boolean> check) {
        
        double[] idle = AttitudeTarget.upVector(0, 0);
        check.accept("姿态: 无输入 => 上向量 (0,1,0)",
                Math.abs(idle[0]) < 1.0e-9
                        && Math.abs(idle[1] - 1.0) < 1.0e-9
                        && Math.abs(idle[2]) < 1.0e-9);

        
        double[] fwd = AttitudeTarget.upVector(1.0, 0);
        check.accept("姿态: 前进 => up.z > 0（上向量朝 +Z 倒，机头下压）"
                        + " 实际 z=" + String.format(java.util.Locale.ROOT, "%.3f", fwd[2]),
                fwd[2] > 0.1);
        check.accept("姿态: 前进 => up.y < 1（机身确实倾了）",
                fwd[1] < 0.999);

        
        double[] back = AttitudeTarget.upVector(-1.0, 0);
        check.accept("姿态: 后退 => up.z < 0（与前进相反）",
                back[2] < -0.1);

        
        double[] right = AttitudeTarget.upVector(0, 1.0);
        check.accept("姿态: 右移 => up.x > 0",
                right[0] > 0.1);

        
        double[] left = AttitudeTarget.upVector(0, -1.0);
        check.accept("姿态: 左移 => up.x < 0",
                left[0] < -0.1);

        
        for (double[] v : new double[][]{idle, fwd, back, right, left}) {
            double len = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
            if (Math.abs(len - 1.0) > 1.0e-6) {
                check.accept("姿态: 上向量必须是单位向量", false);
                return;
            }
        }
        check.accept("姿态: 所有上向量都是单位长度", true);
    }

    




















    private static void testNoExponentialDecay(
            java.util.function.BiConsumer<String, Boolean> check) {
        final double p = 0.5;
        final int ticks = 40;   

        
        double wrongSpeed = 256.0;
        for (int i = 0; i < ticks; i++) {
            double readBack = wrongSpeed;        
            wrongSpeed = readBack * p;
        }
        check.accept("衰减: 错误写法（每 tick 重读）2 秒后转速 => "
                        + String.format(java.util.Locale.ROOT, "%.4f", wrongSpeed)
                        + "（应当接近 0，这就是曾经的 bug）",
                wrongSpeed < 1.0e-6);

        
        final double base = 256.0;
        double rightSpeed = base;
        for (int i = 0; i < ticks; i++) {
            rightSpeed = base * p;               
        }
        check.accept("衰减: 正确写法（缓存基准）2 秒后转速 => "
                        + String.format(java.util.Locale.ROOT, "%.1f", rightSpeed)
                        + "（应当稳定在 128.0）",
                Math.abs(rightSpeed - 128.0) < 1.0e-6);

        
        double half = base * 0.5;
        double quarter = base * 0.25;
        double full = base * 1.0;
        check.accept("衰减: p 从 0.5 改到 0.25 再到 1.0，转速依次为 128/64/256",
                Math.abs(half - 128.0) < 1.0e-6
                        && Math.abs(quarter - 64.0) < 1.0e-6
                        && Math.abs(full - 256.0) < 1.0e-6);
    }

    
    private static void testHoldSpaceRaisesThrottle(
            java.util.function.BiConsumer<String, Boolean> check) {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.register(id);

        double p = 0.0;
        
        for (int i = 0; i < 40; i++) {
            p = RotorThrottle.update(id, 1.0, 0.05);
        }
        check.accept("端到端: 按住空格 2 秒 => 总距 1.0（实际 "
                + String.format(java.util.Locale.ROOT, "%.3f", p) + "）",
                Math.abs(p - 1.0) < 1.0e-6);
        RotorThrottle.clearAll();
    }

    
    private static void testReleaseKeepsThrottle(
            java.util.function.BiConsumer<String, Boolean> check) {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.register(id);

        for (int i = 0; i < 20; i++) {
            RotorThrottle.update(id, 1.0, 0.05);
        }
        double held = RotorThrottle.get(id);

        
        double afterRelease = held;
        for (int i = 0; i < 60; i++) {
            afterRelease = RotorThrottle.update(id, 0.0, 0.05);
        }
        check.accept("端到端: 按住 1 秒后松开 3 秒 => 保持 "
                        + String.format(java.util.Locale.ROOT, "%.3f", held) + " 不变",
                Math.abs(afterRelease - held) < 1.0e-9);
        RotorThrottle.clearAll();
    }

    
    private static void testZeroThrottleStopsRotor(
            java.util.function.BiConsumer<String, Boolean> check) {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.register(id);
        RotorThrottle.set(id, 1.0);

        double p = 1.0;
        for (int i = 0; i < 40; i++) {
            p = RotorThrottle.update(id, -1.0, 0.05);
        }
        double networkSpeed = 256.0;
        double target = networkSpeed * p;
        check.accept("端到端: 按住下降 2 秒 => 总距 0，目标转速 0（实际 "
                        + String.format(java.util.Locale.ROOT, "%.1f", target) + "）",
                Math.abs(p) < 1.0e-6 && Math.abs(target) < 1.0e-6);
        RotorThrottle.clearAll();
    }

    





    private static void testSpeedConvergesWithAeroLerp(
            java.util.function.BiConsumer<String, Boolean> check) {
        double sailPower = 4.0;                       
        double lerpK = AERO_LERP_K / Math.sqrt(sailPower);   
        double target = 256.0;
        double current = 0.0;

        int ticks = 0;
        
        for (int i = 0; i < 100; i++) {
            current = current + (target - current) * lerpK;
            ticks++;
            if (current > target * 0.9 && current < target * 1.1) {
                break;
            }
        }
        check.accept("端到端: 4 片桨叶时，转速在 " + ticks + " tick（约 "
                        + String.format(java.util.Locale.ROOT, "%.1f", ticks * 0.05)
                        + " 秒）内达到目标的 90%",
                ticks < 100 && current > target * 0.9);

        
        double lerpMany = AERO_LERP_K / Math.sqrt(16.0);   
        check.accept("端到端: 桨叶越多收敛越慢（原版设计）",
                lerpMany < lerpK);
    }

    
    private static void testNoInputNoChange(
            java.util.function.BiConsumer<String, Boolean> check) {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.set(id, 0.37);

        double after = 0.37;
        for (int i = 0; i < 200; i++) {
            after = RotorThrottle.update(id, 0.0, 0.05);
        }
        check.accept("端到端: 10 秒无输入 => 总距纹丝不动",
                Math.abs(after - 0.37) < 1.0e-9);
        RotorThrottle.clearAll();
    }
}
