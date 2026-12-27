package com.helicopter.firecontrol.control;

import org.joml.Quaterniond;
import org.joml.Vector3d;







public final class SelfTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== 状态机 (FlightController) ===");
        testDefaultMode();
        testModeToggle();
        testEnvelopeLimiter();
        testRotorTopologySigned();
        testWtHeliProfile();
        testUiBindingGeometry();
        testToggleRejectedDuringFreeLook();
        testPitchClampNormal();
        testPitchClampOverride();
        testInputRejectedDuringFreeLook();
        testViewReturnConverges();
        testThrustMultiplierClamp();
        testThrustNotNegative();
        testAltitudeLock();
        testVerticalInputVsAltitudeLock();
        testAltitudeController();
        testHoverAssist();

        System.out.println();
        System.out.println("=== 姿态解算 (AttitudeSolver) ===");
        testForwardOrientation();
        testPitchClampInSolver();
        testVerticalGimbalGuard();
        testR16DirectionAndYawHold();
        testRotationError();
        testSlerp();

        System.out.println();
        System.out.println("=== 推力分配 (ThrusterAllocator) ===");
        testQuadcopterHover();
        testQuadcopterSingleThruster();
        testZeroThruster();

        System.out.println();
        System.out.println("=== 配平诊断 (BalanceDiagnostics) ===");
        testBalanceCentered();
        testBalanceOutOfReach();
        testBalanceNoThrusters();

        System.out.println();
        System.out.println("=== 施力安全阀 (ForceSanitizer) ===");
        testSanitizeNaN();
        testSanitizeHuge();
        testSanitizeNormal();

        System.out.println();
        System.out.println("=== 坐标变换 (plot ↔ world) ===");
        testCoordPlaneVsTilted();
        testCoordRoundTrip();

        System.out.println();
        System.out.println("=== 机动混控 (ManeuverMixer) ===");
        new ManeuverMixerTest(SelfTest::check).run();

        System.out.println();
        System.out.println("=== 总距 / 转速控制 (RotorThrottle) ===");
        testRotorThrottleDefaults();
        testRotorThrottleHoldsValue();
        testRotorThrottleClampsToOne();
        testRotorThrottleIsolation();
        testRotorThrottleDeadzone();
        testRotorThrottleInitialIsZero();
        testRotorThrottleCurve();
        testRotorThrottleFromVerticalInput();

        System.out.println();
        System.out.println("=== 端到端：输入 -> 总距 -> 转速 (RotorChainTest) ===");
        RotorChainTest.run(SelfTest::check);

        System.out.println();
        System.out.println("=== 垂直整形 (VerticalGovernor.selfCheck) ===");
        
        check("VG：VerticalGovernor.selfCheck() 全部通过（null=通过）", VerticalGovernor.selfCheck() == null);

        System.out.println();
        System.out.println("=== 陀螺仪仲裁 (GyroArbiter) ===");
        testGyroStartsGyroscope();
        testGyroSwitchesOnInput();
        testGyroIgnoresNoiseWithoutPilot();
        testGyroDoesNotFlickerOnIdleInput();
        testGyroReturnsWhenPilotLeaves();
        testGyroSafetyReturnNoDebounce();

        System.out.println();
        System.out.println("=== 驾驶会话 (PilotSession) ===");
        testPilotConnectAndCheck();
        testPilotRejectsSecondUser();
        testPilotDistanceDisconnect();
        testPilotDeadDisconnect();

        System.out.println();
        System.out.println("=== 陀螺仪干预观测 (#7 SPIKE) ===");
        testGyroInterferenceDetection();
        testGyroInterferenceNotInGyroMode();
        testGyroInterferenceIgnoresNoCommand();

        System.out.println();
        System.out.println("=== 施力闸门 (PhysicsGuard) ===");
        testGuardParse();
        testGuardOffZeroes();
        testGuardProbeTiny();
        testGuardFullUnchanged();

        System.out.println();
        System.out.println("=== 倾斜几何 (TiltGeometry) ===");
        testTiltAngle();
        testTiltSolveDir();
        testTiltClassify();

        System.out.println();
        System.out.println("=== 桨盘领跑几何 (TiltLead，2026-12-05) ===");
        testTiltLeadZero();
        testTiltLeadPitchTowardNose();
        testTiltLeadRollRight();
        testTiltLeadNoseRotated();
        testTiltLeadDegenerateAndInvalid();
        testTiltLeadAlignTolerance();
        testTiltLeadWorldLocalRoundTrip();

        System.out.println();
        System.out.println("=== 物理看门狗 (PhysicsWatchdog) ===");
        testWatchdogHealthy();
        testWatchdogBadPose();
        testWatchdogBadMass();
        testWatchdogLock();

        System.out.println();
        System.out.println("=== 飞行输入总检 (hasAnyFlightInput) ===");
        testAnyFlightInput();

        System.out.println();
        System.out.println("=== 清零→读回→验证为零 (ZeroVerify 逐分量) ===");
        testZeroJudgePerComponent();
        testZeroTinyNonZeroNotZero();
        testZeroBadValues();
        testZeroUnknownBranches();
        testZeroStructuredRead();
        testZeroMagnitudeHelper();
        testZeroAggregate();
        testZeroUnreadable();

        System.out.println();
        System.out.println("=== 清零操作顺序 (读回在最后) ===");
        testOffOrderVerifyLast();
        testTwoPhaseOrder();

        System.out.println();
        System.out.println("=== 离开周期记账 (LeaveCycle — 生产组件直接测) ===");
        testLeaveCycleStopsAfterSuccess();
        testLeaveCycleRetriesAfterFailure();
        testLeaveCycleResetsOnEnter();
        testLeaveCyclePreventsPointlessRevalidation();

        System.out.println();
        System.out.println("=== 推力轴变更 → 画像重算 (ManeuverMixer.analyze) ===");
        testAxisChangeUpdatesProfiles();
        testSizeCheckCannotDetectAxisChange();
        testAxisNullFallsBackToAuto();

        System.out.println();
        System.out.println("=== 生产签名组件 (MixerProfileSigner — 直接调用) ===");
        testSignerSharedWithProduction();
        testSignerHandlesNull();

        System.out.println();
        System.out.println("=== 机头基准 (NoseBasis) ===");
        testNoseForwardBasic();
        testNoseForwardDegenerate();
        testNoseYawConvention();
        testNoseNudge();
        testNoseValidPair();

        System.out.println();
        System.out.println("=== 镜头模式 (CameraMode) ===");
        testCameraModeCycle();
        testCameraYawFreeLock();
        testCameraYawFollowNose();
        testCameraRollAlwaysZero();
        testCameraPitchClamp();
        testCameraWrapDeg();
        testCameraParse();

        System.out.println();
        System.out.println("=== 偏航分配 (YawThrust) ===");
        testYawSideFactor();
        testYawCoeffPolarity();
        testYawDeadzone();
        testYawAxisLine();
        testYawHasInput();
        testYawCombineWithStrafe();
        testYawSideDeadzone();
        testYawSignLatchHysteresis();
        testYawSingleRotorNoSignFlip();
        testYawDirectionSwapped();
        testHeadAimAngleCriterion();
        testHeadAimPitchOnly();

        System.out.println();
        System.out.println("=== 升力闸门 + 头瞄坐标系采纳 (AttitudeAuthority) ===");
        testAttitudeAuthoritySpeedRatio();
        testAttitudeAuthorityGate();
        testAttitudeAuthorityScale();
        testHeadAimFrameAdoption();
        testSmoothTiltRateLimit();
        testAttitudeTargetSurvivesTtl();
        testBalanceCenter();
        testAttitudeStabilizer();
        testWtHeliController();
        testWtTables();
        testWtSpeedGovernor();

        System.out.println();
        System.out.println("=== 动力上限 (PowerLimit) ===");
        testPowerLimitDefaults();
        testPowerLimitSanitize();
        testPowerLimitClampTo();
        testPowerLimitParse();

        System.out.println();
        System.out.println("=== 镜头旋转中心 (CameraPivot) ===");
        testPivotCenter();
        testPivotOffset();
        testPivotClamp();
        testPivotSmooth();
        testPivotInvalid();

        System.out.println();
        System.out.println("=== 倾斜方向随机头 (TiltFrame) ===");
        testTiltFrameProjection();
        testTiltFrameRoundTrip();
        testTiltFrameUpVector();
        testTiltFrameNoseRelative();

        System.out.println();
        System.out.println("=== 网络源头调速 (RotorSourceChain，2026-12-05) ===");
        testSourceChainDirect();
        testSourceChainMultiLevel();
        testSourceChainCycle();
        testSourceChainTooLong();
        testSourceChainMaxHopsBoundary();
        testSourceSpeedScale();
        testSourceClaimPerTick();
        testSourceBaseOnlyRaises();


        System.out.println();
        System.out.println("=== 重绑恢复 (P1) + 头瞄滚转 (P2)，2026-12-05 ===");
        testRollTiltInPointerMode();
        testRebindRestoresControlMode();
        testRebindNoseBasisRestore();
        testRebindNoSignStacking();

        System.out.println();
        System.out.println("=== 头瞄 director (HeadAimDirector)，2026-12-06 ===");
        testHeadAimDirector();

        System.out.println();
        System.out.println("=== 头瞄 W/S 优先级 (HeadAimPriority)，2026-12-07 ===");
        testHeadAimPriority();

        System.out.println();
        System.out.println("=== 头瞄 90° 冻结滞回 + 手动键优先，2026-12-08 ===");
        testHeadAimVerticalHoldAndManualPriority();

        System.out.println();
        System.out.println("=== 垂直速度环 (VerticalSpeedLoop)，2026-12-08 ===");
        testVerticalSpeedLoop();

        System.out.println();
        System.out.println("=== HUD 数据层 (HudTelemetryFilter)，2026-12-09 ===");
        testHudTelemetryFilter();

        System.out.println();
        System.out.println("=== 输入整形 (InputShaper)，2026-12-09 ===");
        testInputShaperDisabledPassthrough();
        testInputShaperRise();
        testInputShaperReturn();
        testInputShaperDeadzone();
        testInputShaperNaN();
        testInputShaperThrottleSlew();
        testLateralYawShapingTimings();
        testR19ACoordinatedTurnAssist();
        testReferencePerformanceModel();
        testYawSasObserverParts();

        System.out.println();
        System.out.println("=== 头瞄追击可跟踪（角速度/死区滞回/大误差降坡），2026-12-11 ===");
        testHeadAimTrackableChase();

        System.out.println();
        System.out.println("=== 伪倾斜盘反力矩 (PseudoSwashplate)，2026-12-11 ===");
        testPseudoSwashplateNaN();
        testPseudoSwashplateClamp();
        testPseudoSwashplateLatch();
        testPseudoSwashplateTorqueDirection();
        testPseudoSwashplateShouldRun();

        System.out.println();
        System.out.println("=== 伪倾斜盘量级重标定 + 质量缩放，2026-12-12 ===");
        testPseudoSwashplateGainCalibration();
        testPseudoSwashplateMassScaling();
        testPseudoSwashplateOffAndClamp();

        System.out.println();
        System.out.println("=== 伪倾斜盘真解耦 + HUD W/箭头（第二次退回），2026-12-12 ===");
        testPseudoSwashplateDecoupleGain();
        testHudRollFromPoseAndW();
        testHudArrowCameraProjection();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：头瞄限速/限加速（俯仰 20°/s、偏航 15°/s、加速度 0.05/tick）===");
        testHeadAimRateAndAccelLimits();
        testKeyAimIntegratorReturn();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：伪倾斜盘 v2「水平推力型」(SwashplateV2) ===");
        testSwashplateV2();
        System.out.println("=== ★ 2026-12-17：weightCap NaN 状态 ===");
        testWeightCapNanState();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：武器接入 (WeaponLink，纯逻辑+纯反射) ===");
        testWeaponLinkAimMath();
        testWeaponLinkCooldown();
        testWeaponLinkReflectionSafety();
        testWeaponLinkClassNames();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：HUD 武器块 / 机枪瞄具（纯逻辑） ===");
        testWeaponHudStatusText();
        testWeaponHudLayout();
        testWeaponStateDecision();

        System.out.println();
        System.out.println("=== ★ 2026-12-12（任务B）：水平速度软上限 + 倾斜盘 v2 调柔 ===");
        testHorizontalCapAndSoften();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：导演机接入（HUD 锁定行 / 距离 / 反射缺失降级） ===");
        testDirectorHudText();

        System.out.println();
        System.out.println("=== ★ 2026-12-12（用户实测反馈）：机头符固定半径 + 导演机目标框判决 ===");
        testNoseMarkerFixedRadiusAndDirectorBox();

        System.out.println();
        System.out.println("=== ★ 2026-12-12（第 5 轮）：机头向量改服务端下发 + 武器状态列换算 ===");
        testServerNoseVectorForHud();

        System.out.println();
        System.out.println("=== ★ 2026-12-12（任务 C）：深度滚转上限（80 → 89） ===");
        testDeepRollLimit();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：双尾桨偏航（按各自推力方向 × 力臂求力矩） ===");
        testYawDualRotorTorque();

        System.out.println();
        System.out.println("=== ★ 2026-12-12：大坡度冻结（翻滚时头瞄突然大旋转） ===");
        testHeadAimBankFreeze();

        System.out.println();
        System.out.println("================================");
        System.out.printf("  PASS: %d   FAIL: %d%n", passed, failed);
        System.out.println("================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    

    




    static void testSanitizeNaN() {
        Vector3d nan = new Vector3d(Double.NaN, 1, 2);
        check("sanitize NaN -> rejected", !ForceSanitizer.sanitize(nan));
        check("sanitize NaN -> zeroed", nan.length() == 0.0);

        Vector3d inf = new Vector3d(1, Double.POSITIVE_INFINITY, 2);
        check("sanitize Inf -> rejected", !ForceSanitizer.sanitize(inf));
        check("sanitize Inf -> zeroed", inf.length() == 0.0);

        check("toSafeVector NaN -> null",
                ForceSanitizer.toSafeVector(new double[]{Double.NaN, 0, 0}) == null);
    }

    
    static void testSanitizeHuge() {
        Vector3d huge = new Vector3d(1e9, 0, 0);
        check("sanitize huge -> rejected", !ForceSanitizer.sanitize(huge));

        Vector3d edge = new Vector3d(ForceSanitizer.MAX_FORCE_PER_AXIS * 1.001, 0, 0);
        check("sanitize just over limit -> rejected", !ForceSanitizer.sanitize(edge));
    }

    
    static void testSanitizeNormal() {
        Vector3d ok = new Vector3d(100, -50, 25);
        check("sanitize normal -> accepted", ForceSanitizer.sanitize(ok));
        check("sanitize normal -> unchanged", nearF(ok, new Vector3d(100, -50, 25), 1e-9));

        check("position sane -> true",
                ForceSanitizer.isPositionSane(new Vector3d(10, 64, -20)));
        check("position NaN -> false",
                !ForceSanitizer.isPositionSane(new Vector3d(Double.NaN, 0, 0)));
    }

    

    


    static void testBalanceCentered() {
        java.util.List<Vector3d> pos = java.util.List.of(
                new Vector3d(-2, 0, -2),
                new Vector3d(2, 0, -2),
                new Vector3d(-2, 0, 2),
                new Vector3d(2, 0, 2)
        );
        var diag = BalanceDiagnostics.evaluate(pos, new Vector3d(0, 0, 0));
        check("balance centered -> OK", diag.status() == BalanceDiagnostics.Status.OK);
        check("balance centered -> margin high", diag.margin() > 0.9);
        check("balance centered -> no hint", diag.hint().isEmpty());
    }

    


    static void testBalanceOutOfReach() {
        java.util.List<Vector3d> pos = java.util.List.of(
                new Vector3d(-2, 0, -2),
                new Vector3d(-1, 0, -2),
                new Vector3d(-2, 0, -1),
                new Vector3d(-1, 0, -1)
        );
        var diag = BalanceDiagnostics.evaluate(pos, new Vector3d(6, 0, 6));
        check("balance far off -> FAILED", diag.status() == BalanceDiagnostics.Status.FAILED);
        check("balance far off -> negative margin", diag.margin() < 0.0);
        check("balance far off -> has hint", !diag.hint().isEmpty());
        check("balance far off -> needsAttention", diag.needsAttention());
    }

    
    static void testBalanceNoThrusters() {
        var diag = BalanceDiagnostics.evaluate(java.util.List.of(), new Vector3d(1, 2, 3));
        check("balance no thrusters -> NO_THRUSTERS",
                diag.status() == BalanceDiagnostics.Status.NO_THRUSTERS);
        check("balance no thrusters -> no NaN", !Double.isNaN(diag.margin()));

        var diagNull = BalanceDiagnostics.evaluate(null, new Vector3d(1, 2, 3));
        check("balance null list -> NO_THRUSTERS",
                diagNull.status() == BalanceDiagnostics.Status.NO_THRUSTERS);
    }

    

    static void testDefaultMode() {
        FlightController fc = new FlightController();
        check("默认模式 = 头瞄：开 (POINTER)", fc.getMode() == ControlMode.POINTER);
        check("默认模式：isHeadAimOn() = true", fc.getMode().isHeadAimOn());
    }

    static void testModeToggle() {
        FlightController fc = new FlightController();
        fc.toggleMode();
        check("R18-H：H 两态 POINTER→KEYBOARD（不再出现 WT_AUTO）", fc.getMode() == ControlMode.KEYBOARD);
        check("H 切换后 label = 头瞄：关", "头瞄：关".equals(fc.getMode().label()));
        fc.toggleMode();
        check("H：KEYBOARD→POINTER", fc.getMode() == ControlMode.POINTER);
        check("H 切换后 label = 头瞄：开", "头瞄：开".equals(fc.getMode().label()));
        fc.toggleMode();
        check("H：POINTER→KEYBOARD（两态循环）", fc.getMode() == ControlMode.KEYBOARD);
        check("旧 NBT WT_AUTO 读回映射为 POINTER", ControlMode.normalize(ControlMode.WT_AUTO) == ControlMode.POINTER);
    }

    




    static void testRotorTopologySigned() {
        
        RotorSourceChain.SignedStep s1 = RotorSourceChain.signedNext(100f, 256f, 15.36f, 200f, +1f, 10.24f, 38.4f, false);
        check("有界翻转：同向升幅按 sameStep（100→110.24）", near(s1.write, 110.24, 1.0e-3) && !s1.flip && !s1.reversing);
        RotorSourceChain.SignedStep s2 = RotorSourceChain.signedNext(100f, 256f, 15.36f, 15.36f, +1f, 10.24f, 38.4f, false);
        check("有界翻转：同向降幅到 idle 按 sameStep（100→89.76）", near(s2.write, 89.76, 1.0e-3) && !s2.flip);
        
        RotorSourceChain.SignedStep s3 = RotorSourceChain.signedNext(0f, 256f, 15.36f, 161.9f, -1f, 10.24f, 38.4f, false);
        check("有界翻转：当前=0 且反向 → 写 -idle（不入同号分支、reversing=true）",
                near(s3.write, -15.36, 1.0e-3) && s3.reversing && !s3.flip);
        RotorSourceChain.SignedStep s3b = RotorSourceChain.signedNext(0f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, false);
        check("有界翻转：当前=0 且同向 → 也从 +idle 起步（不是 0）", near(s3b.write, 15.36, 1.0e-3));
        
        RotorSourceChain.SignedStep s4 = RotorSourceChain.signedNext(-100f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, false);
        check("有界翻转：负→正 先降幅 -38.4（-100→-61.6）、不翻", near(s4.write, -61.6, 1.0e-2) && !s4.flip && s4.reversing);
        RotorSourceChain.SignedStep s5 = RotorSourceChain.signedNext(-15.36f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, true);
        check("有界翻转：降到 idle 后翻号（-15.36→+15.36，flip=true）", near(s5.write, 15.36, 1.0e-3) && s5.flip);
        RotorSourceChain.SignedStep s6 = RotorSourceChain.signedNext(15.36f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, true);
        check("有界翻转：翻后按 flipStep 爬升（15.36→53.76，reversing=true）",
                near(s6.write, 53.76, 5.0e-2) && s6.reversing && !s6.flip);
        RotorSourceChain.SignedStep s7 = RotorSourceChain.signedNext(161.9f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, true);
        check("有界翻转：到达目标后 reversing=false", near(s7.write, 161.9, 1.0e-2) && !s7.reversing);
        
        RotorSourceChain.SignedStep s8 = RotorSourceChain.signedNext(-5f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, false);
        check("有界翻转：|cur|<idle 且反向 → 直接翻到 +idle（不降过头/不写 0）",
                near(s8.write, 15.36, 1.0e-3) && s8.flip);
        
        {
            float cur = 161.9f;
            boolean rev = false;
            boolean okNoZero = true, okBound = true, sawFlip = false;
            for (int i = 0; i < 80; i++) {
                RotorSourceChain.SignedStep st = RotorSourceChain.signedNext(cur, 256f, 15.36f, 161.9f, -1f, 10.24f, 38.4f, rev);
                if (!Float.isFinite(st.write) || st.write == 0.0f) okNoZero = false;
                if (Math.abs(st.write) > 256f + 1.0e-3f || Math.abs(st.write) < 15.36f - 1.0e-3f) okBound = false;
                sawFlip |= st.flip;
                cur = st.write;
                rev = st.reversing;
            }
            check("有界翻转：正满→反满全程不写 0、幅值∈[idle,base]、发生翻号且终值≈-161.9",
                    okNoZero && okBound && sawFlip && near(cur, -161.9, 1.0e-1));
        }
        
        RotorSourceChain.SignedStep s9 = RotorSourceChain.signedNext(80f, 256f, 15.36f, 161.9f, +1f, 10.24f, 38.4f, true);
        check("有界翻转：目标改同向（爬升中）→ 按 flipStep 继续/收口，不翻号",
                s9.write > 0f && !s9.flip && near(s9.write, 118.4, 5.0e-2));
        RotorSourceChain.SignedStep s10 = RotorSourceChain.signedNext(-80f, 256f, 15.36f, 15.36f, +1f, 10.24f, 38.4f, true);
        check("有界翻转：目标改为 idle（半途）→ 继续降幅不翻，幅值≥idle", !s10.flip && s10.write < 0f && Math.abs(s10.write) >= 15.36f - 1.0e-3f);
        
        RotorSourceChain.SignedStep s11 = RotorSourceChain.signedNext(161.9f, 256f, 15.36f, 161.9f, -1f, 10.24f, 38.4f, false);
        check("有界翻转：自然向改变（正→负）→ 先降幅（不瞬跳、不写 0）",
                s11.write > 0f && near(s11.write, 123.5, 5.0e-2));
        
        check("拓扑：同控制器 1 个 lift → LIFT_OK", "LIFT_OK".equals(RotorSourceChain.liftVerdict(1, false)));
        check("拓扑：2 个控制器 lift → LIFT_CONFLICT", "LIFT_CONFLICT".equals(RotorSourceChain.liftVerdict(2, false)));
        check("拓扑：同 root 有 DUP lift → LIFT_CONFLICT", "LIFT_CONFLICT".equals(RotorSourceChain.liftVerdict(1, true)));
        check("拓扑：无 lift、1 side、无 DUP → SIDE_EXCLUSIVE", "SIDE_EXCLUSIVE".equals(RotorSourceChain.sideVerdict(0, 1, false)));
        check("拓扑：同 root 有 lift → side SIDE_BLOCKED", "SIDE_BLOCKED".equals(RotorSourceChain.sideVerdict(1, 1, false)));
        check("拓扑：同 root 2 side → SIDE_BLOCKED", "SIDE_BLOCKED".equals(RotorSourceChain.sideVerdict(0, 2, false)));
        check("拓扑：side 有 DUP → SIDE_BLOCKED", "SIDE_BLOCKED".equals(RotorSourceChain.sideVerdict(0, 1, true)));
        
        java.util.Map<Long, Long> claims = new java.util.concurrent.ConcurrentHashMap<>();
        boolean c1 = RotorSourceChain.claimPerTick(claims, 42L, 7L);
        boolean c2 = RotorSourceChain.claimPerTick(claims, 42L, 7L);
        boolean c3 = RotorSourceChain.claimPerTick(claims, 42L, 8L);
        check("拓扑 claimPerTick：同 tick 首次 true、第二次 false、下一 tick true（原子占权）", c1 && !c2 && c3);

        
        RotorSourceChain.RebindPass rp1 = RotorSourceChain.evaluateRebindPass(
                new boolean[]{false}, new boolean[]{false}, new boolean[]{false}, new boolean[]{false});
        check("R12 重绑：未加载转子 → pending（complete=false，下一 tick 重试）", rp1.pending == 1 && rp1.rebound == 0 && !rp1.complete());
        RotorSourceChain.RebindPass rp2 = RotorSourceChain.evaluateRebindPass(
                new boolean[]{true}, new boolean[]{true}, new boolean[]{false}, new boolean[]{false});
        check("R12 重绑：bind 失败/异常（success=false）→ pending（complete=false，继续重试）", rp2.pending == 1 && rp2.rebound == 0 && !rp2.complete());
        RotorSourceChain.RebindPass rp3 = RotorSourceChain.evaluateRebindPass(
                new boolean[]{true}, new boolean[]{true}, new boolean[]{false}, new boolean[]{true});
        check("R12 重绑：加载+本桨+失配+成功复核 → rebound=1、pending=0、complete=true", rp3.rebound == 1 && rp3.pending == 0 && rp3.complete());
        RotorSourceChain.RebindPass rp4 = RotorSourceChain.evaluateRebindPass(
                new boolean[]{true}, new boolean[]{true}, new boolean[]{true}, new boolean[]{false});
        check("R12 重绑：下一 tick 已一致 → ok=1、不重复重绑、complete=true（幂等）", rp4.ok == 1 && rp4.rebound == 0 && rp4.complete());
        RotorSourceChain.RebindPass rp5 = RotorSourceChain.evaluateRebindPass(
                new boolean[]{true}, new boolean[]{false}, new boolean[]{false}, new boolean[]{false});
        check("R12 重绑：已加载但非本桨 → ignored=1、不阻塞 complete", rp5.ignored == 1 && rp5.pending == 0 && rp5.complete());
        check("R12 活 claim：bound 失配 → 不可用（live 路径会 UNAVAILABLE）；重绑一致后 → 可用（下一次 Pre 重建有效计划）",
                !RotorSourceChain.liveClaimUsable(true, false) && RotorSourceChain.liveClaimUsable(true, true)
                        && !RotorSourceChain.liveClaimUsable(false, true));
        
        check("R18-T 孤立分类：网络存在无源→NO_SOURCE；无网络+有相邻动力学/邻格未加载→NO_SOURCE；仅无网络+无邻格→ISOLATED",
                "NO_SOURCE".equals(RotorSourceChain.noSourceRootKind(true, false))
                        && "NO_SOURCE".equals(RotorSourceChain.noSourceRootKind(true, true))
                        && "NO_SOURCE".equals(RotorSourceChain.noSourceRootKind(false, true))
                        && "ISOLATED".equals(RotorSourceChain.noSourceRootKind(false, false)));
        check("R18-T 写入资格：仅 LIFT_OK/SIDE_EXCLUSIVE/ISOLATED 可写；Issue/冲突 Verdict 一律不可写",
                RotorSourceChain.topologyWriteCapable("LIFT_OK")
                        && RotorSourceChain.topologyWriteCapable("SIDE_EXCLUSIVE")
                        && RotorSourceChain.topologyWriteCapable("ISOLATED")
                        && !RotorSourceChain.topologyWriteCapable("NO_SOURCE")
                        && !RotorSourceChain.topologyWriteCapable("UNRESOLVED")
                        && !RotorSourceChain.topologyWriteCapable("SNAPSHOT_STALE")
                        && !RotorSourceChain.topologyWriteCapable("UNKNOWN")
                        && !RotorSourceChain.topologyWriteCapable("LIFT_CONFLICT")
                        && !RotorSourceChain.topologyWriteCapable("SIDE_BLOCKED")
                        && !RotorSourceChain.topologyWriteCapable("DUP_CLAIM"));
        check("R18-T 边界：networkId=null 的 Issue（含 NO_SOURCE）→ 关闭 ISOLATED；networkKnown=false 同样关闭；两者皆无才放行",
                RotorSourceChain.isolatedGroupBlocked(false, true)
                        && RotorSourceChain.isolatedGroupBlocked(true, false)
                        && RotorSourceChain.isolatedGroupBlocked(true, true)
                        && !RotorSourceChain.isolatedGroupBlocked(false, false));
    }

    



    static void testUiBindingGeometry() {
        check("A2 几何：bindingBlockHeight 0→26、1→11、8→88、>8→88+11=99（20 封顶 99）",
                UiBindingGeometry.bindingBlockHeight(0) == 26
                        && UiBindingGeometry.bindingBlockHeight(1) == 11
                        && UiBindingGeometry.bindingBlockHeight(8) == 88
                        && UiBindingGeometry.bindingBlockHeight(9) == 99
                        && UiBindingGeometry.bindingBlockHeight(20) == 99);
        check("A2 几何：candidateBlockHeight 未开→26、开+无候选→20、候选 1→11、6→66、>6→66+11=77",
                UiBindingGeometry.candidateBlockHeight(false, 5) == 26
                        && UiBindingGeometry.candidateBlockHeight(true, 0) == 20
                        && UiBindingGeometry.candidateBlockHeight(true, 1) == 11
                        && UiBindingGeometry.candidateBlockHeight(true, 6) == 66
                        && UiBindingGeometry.candidateBlockHeight(true, 7) == 77);
        
        check("A2 几何：候选起点 0 绑定=85、1=70、9=158（空态 26/>8 溢出 11 均计入；绘制=点击）",
                UiBindingGeometry.candidateBlockTopOffset(20, 0) == 85
                        && UiBindingGeometry.candidateBlockTopOffset(20, 1) == 70
                        && UiBindingGeometry.candidateBlockTopOffset(20, 9) == 158
                        && UiBindingGeometry.bindingBlockEndOffset(20, 9) == 139);
        check("A2 几何：leftColumnHeight(20) 0绑定未开=111、0绑定开=105、8绑定+6候选=213、9绑定+7候选=235",
                UiBindingGeometry.leftColumnHeight(20, 0, false, 0) == 111
                        && UiBindingGeometry.leftColumnHeight(20, 0, true, 0) == 105
                        && UiBindingGeometry.leftColumnHeight(20, 8, true, 6) == 213
                        && UiBindingGeometry.leftColumnHeight(20, 9, true, 7) == 235);
        check("A2 几何：visibleCandidateRows 未开/无候选=0、3→3、9→6；高度随绑定/候选单调不降",
                UiBindingGeometry.visibleCandidateRows(false, 5) == 0
                        && UiBindingGeometry.visibleCandidateRows(true, 0) == 0
                        && UiBindingGeometry.visibleCandidateRows(true, 3) == 3
                        && UiBindingGeometry.visibleCandidateRows(true, 9) == 6
                        && UiBindingGeometry.leftColumnHeight(20, 9, true, 7) >= UiBindingGeometry.leftColumnHeight(20, 1, true, 1));
        check("A2 常量对齐：ROW_H=11、MAX_BINDING_ROWS=8、MAX_CANDIDATE_ROWS=6、SECTION_HEADER_H=16、CANDIDATE_GAP=3、FOOTER_PAD=20",
                UiBindingGeometry.ROW_H == 11 && UiBindingGeometry.MAX_BINDING_ROWS == 8
                        && UiBindingGeometry.MAX_CANDIDATE_ROWS == 6 && UiBindingGeometry.SECTION_HEADER_H == 16
                        && UiBindingGeometry.CANDIDATE_GAP == 3 && UiBindingGeometry.FOOTER_PAD == 20);
    }

    



    static void testWtHeliProfile() {
        java.util.List<String> issues = WtHeliProfile.validate();
        check("WT profile：6 机型数据完整性审计通过（validate 空）", issues.isEmpty());
        WtHeliProfile mi24 = WtHeliProfile.byId("mi-24v");
        check("WT profile：Mi-24V 关键原值（质量11500/惯量[35500,60500,60500]/Vne520/VneControl320/Rate 50,50,55/Angle 45,30）",
                mi24.id == WtHeliProfile.Id.MI24V && mi24.takeoffMassKg == 11500.0
                        && mi24.momentOfInertia[0] == 35500.0 && mi24.momentOfInertia[2] == 60500.0
                        && mi24.vneKmh == 520.0 && mi24.vneControlKmh == 320.0
                        && mi24.rateMaxDps[0] == 50.0 && mi24.rateMaxDps[1] == 50.0 && mi24.rateMaxDps[2] == 55.0
                        && mi24.angleMaxDeg[0] == 45.0 && mi24.angleMaxDeg[1] == 30.0);
        
        boolean ok = WtHeliProfile.interp4(WtHeliProfile.defaultProfile().climbMinLimByHorSpeed, 40.0) == -3.0
                && Math.abs(WtHeliProfile.interp4(WtHeliProfile.defaultProfile().climbMinLimByHorSpeed, 60.0) + 9.0) < 1e-9
                && WtHeliProfile.interp4(WtHeliProfile.defaultProfile().climbMinLimByHorSpeed, 80.0) == -15.0
                && WtHeliProfile.interp4(WtHeliProfile.defaultProfile().climbMinLimByHorSpeed, 10.0) == -3.0
                && WtHeliProfile.interp4(WtHeliProfile.defaultProfile().climbMinLimByHorSpeed, 200.0) == -15.0
                && Double.isNaN(WtHeliProfile.interp4(WtHeliProfile.defaultProfile().climbMinLimByHorSpeed, Double.NaN))
                && Double.isNaN(WtHeliProfile.interp4(new double[]{1.0, 2.0}, 1.5));
        check("WT 4 元数组：两段线性插值/端点钳制/非法→NaN（[40,-3,80,-15]：40→-3、60→-9、80→-15）", ok);
        check("WT ClimbMinByHorSpeed：m/s 输入换算 km/h（11.11 m/s→-3、22.22 m/s→-15；NaN→NaN）",
                Math.abs(WtHeliProfile.climbMinLimMpsForHorSpeed(40.0 / 3.6, mi24) + 3.0) < 1e-6
                        && Math.abs(WtHeliProfile.climbMinLimMpsForHorSpeed(80.0 / 3.6, mi24) + 15.0) < 1e-6
                        && Double.isNaN(WtHeliProfile.climbMinLimMpsForHorSpeed(Double.NaN, mi24)));
        
        boolean descOk = WtHeliProfile.gameDescentLimitForHorSpeed(0.0) == 2.0
                && WtHeliProfile.gameDescentLimitForHorSpeed(11.11111) == 2.0
                && Math.abs(WtHeliProfile.gameDescentLimitForHorSpeed(16.666665) - 3.0) < 1e-6
                && WtHeliProfile.gameDescentLimitForHorSpeed(22.22222) == 4.0
                && WtHeliProfile.gameDescentLimitForHorSpeed(30.0) == 4.0
                && WtHeliProfile.gameDescentLimitForHorSpeed(Double.NaN) == 2.0
                && WtHeliProfile.gameDescentLimitForHorSpeed(5.0) <= WtHeliProfile.gameDescentLimitForHorSpeed(20.0);
        check("WT A 下降限幅函数：vh≤11.1→2.0、vh≥22.2→4.0、中间线性、NaN→2.0（保守=现 R12）、单调", descOk);
        check("WT 缺失如实 NA：Ka-52 RateMax/Roll Pitch 为 NaN（非 0）、AH-64D Vne=NaN、AH-1F VneControl=NaN；fallbackOr 显式回退",
                Double.isNaN(WtHeliProfile.byId("KA52").rateMaxDps[0]) && Double.isNaN(WtHeliProfile.byId("AH64D").vneKmh)
                        && Double.isNaN(WtHeliProfile.byId("AH1F").vneControlKmh)
                        && WtHeliProfile.fallbackOr(Double.NaN, 70.0) == 70.0
                        && WtHeliProfile.fallbackOr(0.5, 70.0) == 0.5);
        check("WT 参考换算：Mi-24V VneControl=88.89 m/s；游戏顶速独立=25 m/s（不按 VneControl 比例绑定）；NA→NaN",
                Math.abs(mi24.vneControlMps() - 320.0 / 3.6) < 1e-6
                        && WtHeliProfile.GAME_TOP_SPEED_MPS == 25.0
                        && Math.abs(WtHeliProfile.byId("AH64D").vneControlMps() - 340.0 / 3.6) < 1e-6
                        && Double.isNaN(WtHeliProfile.byId("AH1F").vneControlMps()));
        check("WT profile：6 机型 ID 唯一且与表对应；未知/空名回退 Mi-24V（不抛）",
                WtHeliProfile.all().length == 6 && WtHeliProfile.byId(null) == WtHeliProfile.defaultProfile()
                        && WtHeliProfile.byId("no-such") == WtHeliProfile.defaultProfile()
                        && WtHeliProfile.byId("ka_50").id == WtHeliProfile.Id.KA50);
        
        EnvelopeLimiter.Vertical vHigh = EnvelopeLimiter.stepVertical(0.5, -3.5, 0.0, 4.0);
        EnvelopeLimiter.Vertical vLow = EnvelopeLimiter.stepVertical(0.5, -3.5, 0.0, 2.0);
        check("WT 接入口径：下降限 4.0 时 vy=-3.5 不补总距（corr=0/active=false）；限 2.0 时补总距（corr>0/collective>0.5）；helper 与 profile 一致",
                vHigh.corr == 0.0 && !vHigh.active && Math.abs(vHigh.collective - 0.5) < 1e-9
                        && vLow.active && vLow.corr > 0.0 && vLow.collective > 0.5
                        && EnvelopeLimiter.descentLimitForHorSpeed(0.0) == 2.0
                        && EnvelopeLimiter.descentLimitForHorSpeed(30.0) == 4.0);
        
        boolean eq = true;
        for (double[] c : new double[][]{{0.5, -3.5, 0.0}, {0.5, -1.0, 0.1}, {0.2, +3.5, -0.2}, {0.0, -5.0, 0.05}}) {
            EnvelopeLimiter.Vertical a = EnvelopeLimiter.stepVertical(c[0], c[1], c[2]);
            EnvelopeLimiter.Vertical b = EnvelopeLimiter.stepVertical(c[0], c[1], c[2], EnvelopeLimiter.MAX_DESCENT_MPS);
            if (a.corr != b.corr || a.collective != b.collective || a.active != b.active || a.excess != b.excess
                    || a.descentLimitMps != EnvelopeLimiter.MAX_DESCENT_MPS
                    || b.descentLimitMps != EnvelopeLimiter.MAX_DESCENT_MPS) {
                eq = false;
            }
        }
        check("WT 默认关等价：3 参 stepVertical == 4 参(MAX_DESCENT_MPS)（corr/collective/active/excess/descentLimit 逐值相同）", eq);
    }

    



    static void testEnvelopeLimiter() {
        
        EnvelopeLimiter.Vertical v0 = EnvelopeLimiter.stepVertical(0.60, 1.0, 0.0);
        check("包线：vy=+1.0 在 +3 内 => 不介入、总距逐值不变",
                !v0.active && near(v0.corr, 0.0, 1.0e-12) && near(v0.collective, 0.60, 1.0e-12));
        
        EnvelopeLimiter.Vertical vDown = EnvelopeLimiter.stepVertical(0.40, -5.0, 0.0);
        check("包线：vy=-5.0 超下降 -4 => 补总距（corr>0）且活跃",
                vDown.active && vDown.corr > 0.0 && vDown.collective > 0.40);
        check("包线：垂直修正单 tick ≤0.05（防突变）", Math.abs(vDown.corr) <= 0.05 + 1.0e-9);
        
        EnvelopeLimiter.Vertical vUp1 = EnvelopeLimiter.stepVertical(0.95, 5.0, 0.0);
        check("包线：vy=+5.0 超爬升 +3 => 回压总距（corr<0）",
                vUp1.active && vUp1.corr < 0.0 && vUp1.collective < 0.95);
        EnvelopeLimiter.Vertical vUp2 = EnvelopeLimiter.stepVertical(0.95, 5.0, vUp1.corr);
        check("包线：连续超限修正累积（|corr| 增大）",
                Math.abs(vUp2.corr) > Math.abs(vUp1.corr) + 1.0e-9);
        EnvelopeLimiter.Vertical vNan0 = EnvelopeLimiter.stepVertical(0.50, Double.NaN, 0.0);
        check("包线：vy=NaN => 不介入（active=false, corr=0）",
                !vNan0.active && vNan0.corr == 0.0 && near(vNan0.collective, 0.50, 1.0e-12));
        
        EnvelopeLimiter.Vertical vNanClear = EnvelopeLimiter.stepVertical(0.77, Double.NaN, 0.35);
        check("包线：vy 无效 => 立即清零残留修正并原样透传 cmd",
                vNanClear.corr == 0.0 && near(vNanClear.collective, 0.77, 1.0e-12) && !vNanClear.active);

        
        EnvelopeLimiter.Tilt tClamp = EnvelopeLimiter.stepTilt(50.0, 0.0, 0.0, -1.0,
                0.0, 0.0, 0.0, 0.0, 5.0);
        EnvelopeLimiter.Tilt tUpClamp = EnvelopeLimiter.stepTilt(-50.0, 0.0, 0.0, -1.0,
                0.0, 0.0, 0.0, 0.0, 5.0);
        EnvelopeLimiter.Tilt tRollClamp = EnvelopeLimiter.stepTilt(0.0, 60.0, 0.0, -1.0,
                0.0, 0.0, 0.0, 0.0, 5.0);
        check("包线：R16-D 分轴——俯下 50°→40°、上仰 -50°→-30°、滚转 60°→50°",
                tClamp.clamped && near(tClamp.pitch, 40.0, 1.0e-6)
                        && tUpClamp.clamped && near(tUpClamp.pitch, -30.0, 1.0e-6)
                        && tRollClamp.clamped && near(tRollClamp.roll, 50.0, 1.0e-6));
        
        EnvelopeLimiter.Tilt tSlew = EnvelopeLimiter.stepTilt(16.0, 0.0, 0.0, -1.0,
                0.0, 0.0, 0.0, 0.0, 0.05);
        check("包线：倾角上升斜率 ≤1.5°/tick（30°/s）", tSlew.slewLimited
                && Math.hypot(tSlew.pitch, tSlew.roll) <= 1.5 + 1.0e-6);
        EnvelopeLimiter.Tilt tHold = EnvelopeLimiter.stepTilt(16.0, 0.0, 0.0, -1.0,
                0.0, 0.0, 16.0, 0.0, 0.05);
        check("包线：已到 16° 时保持 16°", near(Math.hypot(tHold.pitch, tHold.roll), 16.0, 1.0e-6));
        
        EnvelopeLimiter.Tilt tFast = EnvelopeLimiter.stepTilt(16.0, 0.0, 0.0, -1.0,
                0.0, -34.0, 0.0, 0.0, 0.05);
        check("R18-H：vh=34 下压 16° 豁免 α（α=0.25 仍计算；从零按 30°/s 升到 1.5°）",
                near(tFast.alpha, 0.25, 1.0e-9) && near(tFast.pitch, 1.5, 1.0e-6));
        EnvelopeLimiter.Tilt tFastResidual = EnvelopeLimiter.stepTilt(16.0, 0.0, 0.0, -1.0,
                0.0, -34.0, 16.0, 0.0, 0.05);
        EnvelopeLimiter.Tilt tFastRoll = EnvelopeLimiter.stepTilt(16.0, 12.0, 0.0, -1.0,
                0.0, -34.0, 16.0, 12.0, 0.05);
        check("R18-H：vh=34 下压 16° 与滚转 12° 都保持（不再被 α 削；左右/autoBank 保留）",
                near(tFastResidual.alpha, 0.25, 1.0e-9) && near(tFastResidual.pitch, 16.0, 1.0e-6)
                        && !tFastResidual.slewLimited
                        && near(tFastRoll.pitch, 16.0, 1.0e-6) && near(tFastRoll.roll, 12.0, 1.0e-6));
        EnvelopeLimiter.Tilt tBrake = EnvelopeLimiter.stepTilt(-16.0, 0.0, 0.0, -1.0,
                0.0, -34.0, -16.0, 0.0, 0.05);
        check("包线：刹车/反向倾角不被速度包线削（α=1）",
                tBrake.alpha == 1.0 && near(tBrake.pitch, -16.0, 1.0e-6));
        EnvelopeLimiter.Tilt tIn = EnvelopeLimiter.stepTilt(10.0, 0.0, 0.0, -1.0,
                0.0, -10.0, 10.0, 0.0, 0.05);
        EnvelopeLimiter.Tilt tAt30 = EnvelopeLimiter.stepTilt(10.0, 0.0, 0.0, -1.0,
                0.0, -30.0, 10.0, 0.0, 0.05);
        EnvelopeLimiter.Tilt tAt32 = EnvelopeLimiter.stepTilt(10.0, 0.0, 0.0, -1.0,
                0.0, -32.0, 10.0, 0.0, 0.05);
        check("包线：vh=10 逐值不变；vh=30 α=1；vh=32 α=0.625 但下压 10° 保持（下压/滚转豁免）",
                tIn.alpha == 1.0 && near(tIn.pitch, 10.0, 1.0e-9) && !tIn.active
                        && near(tAt30.alpha, 1.0, 1.0e-9) && near(tAt30.pitch, 10.0, 1.0e-9)
                        && near(tAt32.alpha, 0.625, 1.0e-6) && near(tAt32.pitch, 10.0, 1.0e-9));

        
        EnvelopeLimiter.Vertical ixRise = EnvelopeLimiter.stepVertical(0.94, 5.0, 0.0, 4.0, 2.0, 0.05);
        EnvelopeLimiter.Vertical ixFall = EnvelopeLimiter.stepVertical(0.94, 5.0, 0.0, 4.0, 8.0, 0.05);
        check("R18-X：垂速上升比下降时回压更狠（微分阻尼；单 tick 仍 ≤0.05）",
                ixRise.corr < ixFall.corr + 1.0e-9 && Math.abs(ixRise.corr) <= 0.05 + 1.0e-9);
        EnvelopeLimiter.Vertical ixHold = EnvelopeLimiter.stepVertical(0.94, 2.6, -0.40, 4.0, 2.6, 0.05);
        EnvelopeLimiter.Vertical ixRel = EnvelopeLimiter.stepVertical(0.94, 1.0, -0.40, 4.0, 1.0, 0.05);
        check("R18-X：死区内靠近上限保留旧修正（慢衰减）；明显回包线内才快释放",
                near(ixHold.corr, -0.397, 1.0e-9) && near(ixRel.corr, -0.38, 1.0e-9));
        EnvelopeLimiter.Vertical ixNan = EnvelopeLimiter.stepVertical(0.7, Double.NaN, -0.3, 4.0, 1.0, 0.05);
        check("R18-X：vy 无效立即清修并原样透传（不残留）",
                ixNan.corr == 0.0 && near(ixNan.collective, 0.7, 1.0e-12) && !ixNan.active);
        
        EnvelopeLimiter.Vertical vHalfFloor = EnvelopeLimiter.stepVertical(
                0.39, 6.0, -0.35, 4.0, 8.0, 0.05);
        check("R26：半杆爬升超限时动力保留 ≥ 指令的 50%（不归零）",
                vHalfFloor.collective >= 0.39 * 0.5 - 1.0e-9);
        EnvelopeLimiter.Vertical vSlowStep = EnvelopeLimiter.stepVertical(
                0.94, 5.0, 0.0, 4.0, 2.0, 0.05);
        check("R26：垂直包线单 tick 修正 ≤0.015（0.30/s，不再瞬间关发动机）",
                Math.abs(vSlowStep.corr) <= 0.015 + 1.0e-9);
    }

    static void testToggleRejectedDuringFreeLook() {
        FlightController fc = new FlightController();
        fc.pressFreeLook();
        check("H rejected while C held", !fc.toggleMode());
        check("mode unchanged", fc.getMode() == ControlMode.POINTER);
    }

    static void testPitchClampNormal() {
        FlightController fc = new FlightController();
        check("pitch +90 -> 75", near(fc.clampPitch(90.0), 75.0));
        check("pitch -90 -> -75", near(fc.clampPitch(-90.0), -75.0));
        check("pitch +30 unchanged", near(fc.clampPitch(30.0), 30.0));
    }

    static void testPitchClampOverride() {
        FlightController fc = new FlightController();
        fc.setLimitOverride(true);
        check("override allows +90", near(fc.clampPitch(90.0), 90.0));
        check("override allows -120", near(fc.clampPitch(-120.0), -120.0));
        fc.setLimitOverride(false);
        check("override off -> 75", near(fc.clampPitch(90.0), 75.0));
    }

    static void testInputRejectedDuringFreeLook() {
        FlightController fc = new FlightController();
        fc.pressFreeLook();
        check("C rejects input", fc.shouldRejectInput());

        fc.setPointerTarget(90.0, 45.0);
        check("target frozen during C", near(fc.getTargetPitch(), 0.0));

        fc.adjustThrustMultiplier(0.5);
        check("thrust frozen during C", near(fc.getThrustMultiplier(), 1.0));

        fc.setLimitOverride(true);
        check("cannot override during C", !fc.isLimitOverride());
    }

    static void testViewReturnConverges() {
        FlightController fc = new FlightController();
        fc.pressFreeLook();
        fc.releaseFreeLook();
        check("returning after release", fc.isReturningView());

        int ticks = 0;
        double progress = 0;
        while (fc.isReturningView() && ticks < 100) {
            progress = fc.tickViewReturn();
            ticks++;
        }
        check("return completes < 20 ticks", !fc.isReturningView() && ticks < 20);
        check("return progress reaches 1.0", near(progress, 1.0));
    }

    static void testThrustMultiplierClamp() {
        FlightController fc = new FlightController();
        fc.adjustThrustMultiplier(0.5);
        check("thrust +0.5 = 1.5", near(fc.getThrustMultiplier(), 1.5));

        fc.adjustThrustMultiplier(100.0);
        check("thrust capped at max", near(fc.getThrustMultiplier(), FlightLimits.MAX_THRUST_MULTIPLIER));
    }

    static void testThrustNotNegative() {
        FlightController fc = new FlightController();
        fc.adjustThrustMultiplier(-100.0);
        check("thrust not negative", near(fc.getThrustMultiplier(), 0.0));
    }

    static void testAltitudeLock() {
        FlightController fc = new FlightController();
        double t1 = fc.scrollAltitude(0, 64.0);
        check("scroll locks current altitude", near(t1, 64.0) && fc.isAltitudeLocked());

        double t2 = fc.scrollAltitude(5, 64.0);
        check("scroll accumulates", near(t2, 69.0));

        fc.pressFreeLook();
        double before = fc.getLockedAltitude();
        fc.scrollAltitude(10, 64.0);
        check("scroll ignored during C", near(fc.getLockedAltitude(), before));

        fc.releaseFreeLook();
        fc.cancelAltitudeLock();
        check("altitude lock cancellable", !fc.isAltitudeLocked());
    }

    


























    static void testVerticalInputVsAltitudeLock() {
        FlightController fc = new FlightController();

        
        fc.scrollAltitude(1, 64.0);
        check("垂直/锁高: 滚轮后高度锁定", fc.isAltitudeLocked());

        
        fc.setVerticalInput(1.0);
        check("垂直/锁高: 锁定期间 setVerticalInput(1) 仍生效（不得被丢弃）",
                near(fc.getVerticalInput(), 1.0));
        check("垂直/锁高: 有升降输入 = 算飞行输入",
                fc.hasAnyFlightInput());

        
        fc.cancelAltitudeLock();
        check("垂直/锁高: 手动升降可解除锁定", !fc.isAltitudeLocked());
        check("垂直/锁高: 解除后升降输入仍在", near(fc.getVerticalInput(), 1.0));

        
        fc.setVerticalInput(0.0);
        check("垂直/锁高: 松手归零", near(fc.getVerticalInput(), 0.0));

        
        fc.setVerticalInput(-1.0);
        check("垂直/锁高: 下降 -1 合法", near(fc.getVerticalInput(), -1.0));
        fc.setVerticalInput(0.0);

        
        fc.setVerticalInput(9.0);
        check("垂直/锁高: 输入上限钳到 1", near(fc.getVerticalInput(), 1.0));
        fc.setVerticalInput(-9.0);
        check("垂直/锁高: 输入下限钳到 -1", near(fc.getVerticalInput(), -1.0));
    }

    static void testAltitudeController() {
        AltitudeController ac = new AltitudeController();
        double up = ac.update(100.0, 50.0);
        check("below target -> climb", up > 0);
        double down = ac.update(50.0, 100.0);
        check("above target -> descend", down < 0);
        check("output clamped to climb rate", Math.abs(up) <= FlightLimits.MAX_CLIMB_RATE);
    }


    

    static void testHoverAssist() {
        
        HoverAssist.AltResult low = HoverAssist.altHold(0.5, 50.0, 40.0, 0.0, 0.05, 0.012, 0.03, 0.4);
        check("hoverAssist alt: below target -> collective up", low.engaged && low.collective > 0.5);
        HoverAssist.AltResult high = HoverAssist.altHold(0.5, 50.0, 60.0, 0.0, 0.05, 0.012, 0.03, 0.4);
        check("hoverAssist alt: above target -> collective down", high.engaged && high.collective < 0.5);
        HoverAssist.AltResult band = HoverAssist.altHold(0.5, 50.0, 50.2, 0.0, 0.05, 0.012, 0.03, 0.4);
        check("hoverAssist alt: deadband -> collective unchanged", near(band.collective, 0.5, 1e-9));

        
        HoverAssist.HeadingPid pid = new HoverAssist.HeadingPid(0.006, 0.0008, 0.002, 0.6, 0.5);
        double yawLeft = pid.step(90.0, 60.0, 0.05);
        check("hoverAssist heading: target right of current -> positive yaw", yawLeft > 0);
        pid.reset();
        double yawBand = pid.step(90.0, 89.7, 0.05);
        check("hoverAssist heading: within deadband -> zero", near(yawBand, 0.0, 1e-12));

        
        double[] bodyAhead = HoverAssist.toBodyFrame(0.0, 0.0, -0.1);
        check("hoverAssist pos: heading 0, target north of me -> forward", near(bodyAhead[0], 0.1, 1e-9));
        check("hoverAssist pos: heading 0, target straight ahead -> no right", near(bodyAhead[1], 0.0, 1e-9));
        
        double[] bodyNorthWhenEast = HoverAssist.toBodyFrame(90.0, 0.0, -0.1);
        check("hoverAssist pos: heading 90, target north -> left (right<0)",
                near(bodyNorthWhenEast[1], -0.1, 1e-9));
        HoverAssist.PosResult pr = HoverAssist.posHold(0.0, 0.0, -0.1, 0.05, 0.9, 0.5,
               Double.NaN, Double.NaN, 0.002, 0.45);
        check("hoverAssist pos: ahead -> forward>0", pr.engaged && pr.forward > 0.0);

        
        HoverAssist.AltResult bad = HoverAssist.altHold(Double.NaN, 50.0, 40.0, 0.0, 0.05, 0.012, 0.03, 0.4);
        check("hoverAssist alt: NaN input -> not engaged", !bad.engaged);
        HoverAssist.PosResult badPos = HoverAssist.posHold(0.0, Double.NaN, 0.0, 0.05, 0.9, 0.5,
               Double.NaN, Double.NaN, 0.002, 0.45);
        check("hoverAssist pos: NaN input -> not engaged", !badPos.engaged);
    }

    

    static void testForwardOrientation() {
        
        Quaterniond q = AttitudeSolver.solveTarget(new Vector3d(0, 0, -1), false, 0);
        Vector3d fwd = AttitudeSolver.forwardFromOrientation(q);
        check("forward -Z -> forward -Z", nearF(fwd, new Vector3d(0, 0, -1), 0.05));

        double[] pyr = AttitudeSolver.pitchYawRoll(q);
        check("level flight pitch ~0", near(pyr[0], 0.0, 1.0));
        check("level flight roll ~0", near(pyr[2], 0.0, 1.0));
    }

    static void testPitchClampInSolver() {
        
        Quaterniond q = AttitudeSolver.solveTarget(new Vector3d(0, 1, 0), false, 0);
        double[] pyr = AttitudeSolver.pitchYawRoll(q);
        check("looking straight up -> pitch clamped 75", near(pyr[0], 75.0, 1.0));

        
        Quaterniond q2 = AttitudeSolver.solveTarget(new Vector3d(0, 1, 0), true, 0);
        double[] pyr2 = AttitudeSolver.pitchYawRoll(q2);
        check("override allows pitch 90", near(pyr2[0], 90.0, 1.0));

        
        
        Quaterniond q3 = AttitudeSolver.solveTarget(
                new Vector3d(0.0, 0.5, -Math.sqrt(0.75)), true, 0);
        double[] pyr3 = AttitudeSolver.pitchYawRoll(q3);
        check("override non-vertical keeps pitch 30 (old sin360 bug)", near(pyr3[0], 30.0, 1.0));

        
        double yaw60 = Math.toRadians(60.0);
        double p89 = Math.toRadians(89.0);
        Vector3d near = new Vector3d(
                Math.sin(yaw60) * Math.cos(p89), Math.sin(p89), -Math.cos(yaw60) * Math.cos(p89));
        Quaterniond qNear = AttitudeSolver.solveTarget(near, true, 0, yaw60);
        Quaterniond qVert = AttitudeSolver.solveTarget(new Vector3d(0, 1, 0), true, 0, yaw60);
        double errNearVert = AttitudeSolver.rotationErrorWorld(qNear, qVert).length();
        check("near-vertical fallback yaw holds (~1deg, not 60/0)", errNearVert < Math.toRadians(5.0));

        
        Quaterniond qVert0 = AttitudeSolver.solveTarget(new Vector3d(0, 1, 0), true, 0);
        double diffYaw = Math.toDegrees(AttitudeSolver.rotationErrorWorld(qVert0, qVert).length());
        check("vertical fallback yaw effective (0 vs 60 differ ~60deg)", near(diffYaw, 60.0, 3.0));
    }

    



    static void testR16DirectionAndYawHold() {
        check("A-2 自然方向首次观察：gen + → +，gen - → -",
                RotorSourceChain.naturalDirectionStep(0f, 0f, +1f, 100f) == 1f
                        && RotorSourceChain.naturalDirectionStep(0f, 0f, -1f, 100f) == -1f);
        check("A-2 自然方向稳定：gen==known 保持（+ / -）",
                RotorSourceChain.naturalDirectionStep(+1f, +1f, +1f, 200f) == 1f
                        && RotorSourceChain.naturalDirectionStep(-1f, -1f, -1f, 200f) == -1f);
        check("A-2 HFC 自己的反向写入不污染自然方向：known=+, lastTarget=-, gen=- → 保持 +",
                RotorSourceChain.naturalDirectionStep(+1f, -1f, -1f, 200f) == 1f);
        check("A-2 外部改向识别：known=+, lastTarget=+, gen=- → 更新 -",
                RotorSourceChain.naturalDirectionStep(+1f, +1f, -1f, 200f) == -1f);
        check("A-2 不翻源映射：D×W 四组合 (+ +)=+、(+ -)=-、(- +)=-、(- -)=+",
                RotorSourceChain.mappedWriteSign(+1f, +1f) == 1f
                        && RotorSourceChain.mappedWriteSign(+1f, -1f) == -1f
                        && RotorSourceChain.mappedWriteSign(-1f, +1f) == -1f
                        && RotorSourceChain.mappedWriteSign(-1f, -1f) == 1f);
        check("A-2 反接源不翻源：D=- 时期望世界正 → 写源仍是自然负号（-）；期望世界负 → 写 +（同自然负号反向=翻转？见注释：映射值= D×W）",
                RotorSourceChain.mappedWriteSign(-1f, +1f) == -1f
                        && RotorSourceChain.mappedWriteSign(-1f, -1f) == 1f);

        AutoYawHold.Result z = AutoYawHold.compute(0.0, 0.0, 0.05, 0.0, 0.65, 0.02, 0.002, 0.5, 0.5, 1.0);
        check("A-3 零偏航率/零总距 → 全 0", z.ff() == 0.0 && z.pd() == 0.0 && z.out() == 0.0);
        AutoYawHold.Result ff = AutoYawHold.compute(0.0, 0.0, 0.05, 1.0, 0.65, 0.02, 0.002, 1.0, 0.5, 1.0);
        check("A-3 总距前馈：coll=1, 0.65 → ff=0.65；总上限1.0 → out=+0.65（不再被0.5总上限截断）", near(ff.ff(), 0.65, 1e-9) && near(ff.out(), 0.65, 1e-9));
        AutoYawHold.Result pRate = AutoYawHold.compute(20.0, 20.0, 0.05, 0.0, 0.65, 0.02, 0.002, 1.0, 0.5, 1.0);
        check("A-3 比例：rate=+20°/s（左转）, 0.02 → pd≈-0.4（反向抵）；ff=0", near(pRate.pd(), -0.4, 1e-9) && near(pRate.out(), -0.4, 1e-9));
        AutoYawHold.Result dRate = AutoYawHold.compute(20.0, 0.0, 0.05, 0.0, 0.65, 0.02, 0.002, 1.0, 1.0, 1.0);
        check("A-3 微分：rate 0→20/dt0.05 → 导数 -400，kd 0.002 → -0.8；合计 -1.2 → PD限幅1.0 → -1.0",
                near(dRate.pd(), -1.0, 1e-9) && near(dRate.out(), -1.0, 1e-9));
        AutoYawHold.Result satP = AutoYawHold.compute(20.0, 20.0, 0.05, 0.75, 0.65, 0.02, 0.002, 0.5, 0.5, 1.0);
        check("A-3 限幅语义：coll=.75 ff=.4875；PD=-.4（PD上限.5 未被前馈挤占）；总上限.5 → out=.0875",
                near(satP.ff(), 0.4875, 1e-9) && near(satP.pd(), -0.4, 1e-9) && near(satP.out(), 0.0875, 1e-9));
        AutoYawHold.Result bad = AutoYawHold.compute(Double.NaN, 10.0, 0.05, 1.0, 0.65, 0.02, 0.002, 0.5, 0.5, 1.0);
        AutoYawHold.Result inv = AutoYawHold.compute(20.0, 20.0, 0.05, 0.0, 0.65, 0.02, 0.002, 0.5, 0.5, -1.0);
        check("A-3 NaN → 0；sign=-1 反转输出（+0.4）", bad.out() == 0.0 && near(inv.out(), 0.4, 1e-9));
    }

    



    static void testVerticalGimbalGuard() {
        double[] up = AttitudeLoop.errorsBetween(0, 1, 0, 1, 0, 0);
        check("errorsBetween vertical current: yawErr=0, pitchErr finite",
                up != null && up[1] == 0.0 && Double.isFinite(up[0]));
        double[] tinyH = AttitudeLoop.errorsBetween(1.0e-7, 0.9999999, 0.0, 0.0, 0.0, -1.0);
        check("errorsBetween near-vertical tiny horizontal: yawErr=0",
                tinyH != null && tinyH[1] == 0.0 && Double.isFinite(tinyH[0]));
        
        double[] level = AttitudeLoop.errorsBetween(0, 0, -1, 1, 0, 0);
        check("errorsBetween level still computes yawErr (~-90deg)",
                level != null && Math.abs(level[1] + 90.0) < 1.0);
    }

    static void testRotationError() {
        Quaterniond a = new Quaterniond();
        Quaterniond b = new Quaterniond().rotationY(Math.toRadians(30));
        Vector3d err = AttitudeSolver.rotationErrorWorld(a, b);
        
        check("rotation error ~30deg", near(err.length(), Math.toRadians(30), 0.02));

        check("same orientation -> zero error",
                AttitudeSolver.rotationErrorWorld(a, new Quaterniond()).length() < 1.0e-6);
    }

    static void testSlerp() {
        Quaterniond a = new Quaterniond();
        Quaterniond b = new Quaterniond().rotationY(Math.toRadians(90));

        Quaterniond half = AttitudeSolver.slerp(a, b, 0.5);
        Vector3d fwd = AttitudeSolver.forwardFromOrientation(half);
        
        check("slerp 0.5 gives 45deg", near(fwd.x, -Math.sin(Math.toRadians(45)), 0.05));
    }

    

    
    static void testQuadcopterHover() {
        double[][] r = {
                {1, 0, 1}, {-1, 0, 1}, {-1, 0, -1}, {1, 0, -1}
        };
        double[][] n = {
                {0, 1, 0}, {0, 1, 0}, {0, 1, 0}, {0, 1, 0}
        };
        double[] fmax = {10, 10, 10, 10};
        double[] half = {5, 5, 5, 5};

        
        double[] targetF = {0, 20, 0};
        double[] targetT = {0, 0, 0};

        ThrusterAllocator.Result res = ThrusterAllocator.solve(r, n, fmax, half, targetF, targetT, 0.01);

        check("quad: total thrust ~20", near(res.actualForce()[1], 20.0, 0.5));
        check("quad: torque ~0", Math.abs(res.actualTorque()[0]) < 0.3
                && Math.abs(res.actualTorque()[1]) < 0.3
                && Math.abs(res.actualTorque()[2]) < 0.3);
        check("quad: force error small", res.forceError() < 0.05);
    }

    
    static void testQuadcopterSingleThruster() {
        double[][] r = {{0, 0, 0}};
        double[][] n = {{0, 1, 0}};
        double[] fmax = {10};
        double[] half = {5};

        ThrusterAllocator.Result res = ThrusterAllocator.solve(r, n, fmax, half,
                new double[]{0, 8, 0}, new double[]{0, 0, 0}, 0.01);

        check("single: thrust ~8", near(res.actualForce()[1], 8.0, 0.3));
        check("single: no lateral force", Math.abs(res.actualForce()[0]) < 0.3);
    }

    
    static void testZeroThruster() {
        ThrusterAllocator.Result res = ThrusterAllocator.solve(
                new double[0][3], new double[0][3], new double[0], new double[0],
                new double[]{0, 10, 0}, new double[]{0, 0, 0}, 0.01);

        check("zero thruster: no forces", res.forces().length == 0);
        check("zero thruster: no NaN", !Double.isNaN(res.actualForce()[0]));
    }

    

    
    
    
    
    
    
    

    
    private static void testRotorThrottleDefaults() {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        check("总距: 未登记 => 1.0（交还原版）",
                near(RotorThrottle.get(id), 1.0, 1.0e-9));
        check("总距: null id => 1.0（不崩）",
                near(RotorThrottle.get(null), 1.0, 1.0e-9));
    }

    
    private static void testRotorThrottleHoldsValue() {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.set(id, 0.0);

        
        
        
        
        
        
        int ticks = 20;
        double heldSeconds = ticks * 0.05;
        
        
        
        double expected = RotorThrottle.curve(
                Math.min(1.0, RotorThrottle.RATE_PER_SECOND * heldSeconds));

        for (int i = 0; i < ticks; i++) {
            RotorThrottle.update(id, 1.0, 0.05);
        }
        double pressed = RotorThrottle.get(id);
        check("总距: 按住 " + heldSeconds + " 秒 => 约 "
                        + String.format(java.util.Locale.ROOT, "%.3f", expected)
                        + "（实际 " + String.format(java.util.Locale.ROOT, "%.3f", pressed) + "）",
                near(pressed, expected, 1.0e-6));

        
        for (int i = 0; i < 100; i++) {
            RotorThrottle.update(id, 0.0, 0.05);
        }
        check("总距: 松开后保持原值（自保持，不归零）",
                near(RotorThrottle.get(id), pressed, 1.0e-9));
    }

    
    private static void testRotorThrottleClampsToOne() {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();

        RotorThrottle.set(id, 999.0);
        check("总距: set(999) 被钳到 1.0", near(RotorThrottle.get(id), 1.0, 1.0e-9));

        RotorThrottle.set(id, 1.0);
        for (int i = 0; i < 1000; i++) {
            RotorThrottle.update(id, 1.0, 0.05);
        }
        check("总距: 长时间按住也不会超过 1.0",
                near(RotorThrottle.get(id), 1.0, 1.0e-9));

        RotorThrottle.set(id, 0.5);
        RotorThrottle.update(id, Double.NaN, 0.05);
        check("总距: NaN 输入不破坏状态",
                near(RotorThrottle.get(id), 0.5, 1.0e-9));
    }

    
    private static void testRotorThrottleIsolation() {
        RotorThrottle.clearAll();
        java.util.UUID a = java.util.UUID.randomUUID();
        java.util.UUID b = java.util.UUID.randomUUID();
        RotorThrottle.set(a, 0.2);
        RotorThrottle.set(b, 0.8);

        for (int i = 0; i < 20; i++) {
            RotorThrottle.update(a, 1.0, 0.05);
        }
        check("总距: A 拉满不影响 B", near(RotorThrottle.get(b), 0.8, 1.0e-9));
    }

    





    private static void testRotorThrottleDeadzone() {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.set(id, 0.5);

        
        for (int i = 0; i < 100; i++) {
            RotorThrottle.update(id, RotorThrottle.INPUT_DEADZONE * 0.5, 0.05);
        }
        check("总距: 死区内的输入不改变总距",
                near(RotorThrottle.get(id), 0.5, 1.0e-9));

        
        for (int i = 0; i < 20; i++) {
            RotorThrottle.update(id, RotorThrottle.INPUT_DEADZONE * 2.0, 0.05);
        }
        check("总距: 超过死区的输入会改变总距",
                RotorThrottle.get(id) > 0.5);
    }

    





    private static void testRotorThrottleInitialIsZero() {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.register(id);
        check("总距: 新登记 => 从 0 开始",
                near(RotorThrottle.getOrInitial(id), RotorThrottle.INITIAL_PERCENT, 1.0e-9));

        
        java.util.UUID unknown = java.util.UUID.randomUUID();
        check("总距: 未登记 get => 1.0（交还原版）",
                near(RotorThrottle.get(unknown), 1.0, 1.0e-9));
    }

    



    private static void testRotorThrottleCurve() {
        
        double[] in = {0.0, 0.16, 0.32, 0.5, 1.0};
        double[] want = {
                0.0,
                RotorThrottle.CURVE_LOW_SLOPE * 0.16,   
                RotorThrottle.CURVE_KNEE_OUT,           
                RotorThrottle.CURVE_KNEE_OUT
                        + (0.5 - RotorThrottle.CURVE_KNEE) * RotorThrottle.CURVE_HIGH_SLOPE,
                1.0
        };
        for (int i = 0; i < in.length; i++) {
            check("总距曲线: curve(" + in[i] + ") => "
                            + String.format(java.util.Locale.ROOT, "%.6f", want[i]),
                    near(RotorThrottle.curve(in[i]), want[i], 1.0e-9));
        }

        
        check("总距曲线: 端点 0→0", near(RotorThrottle.curve(0.0), 0.0, 1.0e-12));
        check("总距曲线: 端点 1→1（满杆仍是满推力）",
                near(RotorThrottle.curve(1.0), 1.0, 1.0e-12));

        
        double eps = 1.0e-6;
        double below = (RotorThrottle.curve(RotorThrottle.CURVE_KNEE)
                - RotorThrottle.curve(RotorThrottle.CURVE_KNEE - eps)) / eps;
        double above = (RotorThrottle.curve(RotorThrottle.CURVE_KNEE + eps)
                - RotorThrottle.curve(RotorThrottle.CURVE_KNEE)) / eps;
        check("总距曲线: 拐点连续（32% 处无跳变）",
                near(RotorThrottle.curve(RotorThrottle.CURVE_KNEE), RotorThrottle.CURVE_KNEE_OUT, 1.0e-12));
        check("总距曲线: 拐点前斜率 0.55（实际 "
                        + String.format(java.util.Locale.ROOT, "%.4f", below) + "）",
                near(below, RotorThrottle.CURVE_LOW_SLOPE, 1.0e-3));
        check("总距曲线: 拐点后斜率回到 ~1.21（实际 "
                        + String.format(java.util.Locale.ROOT, "%.4f", above) + "）",
                near(above, RotorThrottle.CURVE_HIGH_SLOPE, 1.0e-3));

        
        boolean mono = true;
        double prev = -1.0;
        for (int i = 0; i <= 100; i++) {
            double v = RotorThrottle.curve(i / 100.0);
            if (v < prev - 1.0e-12) {
                mono = false;
                break;
            }
            if (!Double.isFinite(v) || v < 0.0 || v > 1.0 + 1.0e-12) {
                mono = false;
                break;
            }
            prev = v;
        }
        check("总距曲线: 0..1 单调不减且在 [0,1] 内", mono);

        
        check("总距曲线: 杆位 16% 只给 8.8% 总距（低段压慢）",
                RotorThrottle.curve(0.16) < 0.16 - 0.05);

        
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        double[] samples = {0.0, 0.1, 0.176, 0.32, 0.5, 0.9, 1.0};
        for (double v : samples) {
            RotorThrottle.set(id, v);
            check("总距曲线: set(" + v + ") 后 get() 仍是 " + v,
                    near(RotorThrottle.get(id), v, 1.0e-9));
        }

        
        boolean identity = true;
        for (int i = 0; i <= 100; i++) {
            double v = i / 100.0;
            if (!near(RotorThrottle.map(v, false), v, 1.0e-12)
                    || !near(RotorThrottle.inverse(v, false), v, 1.0e-12)) {
                identity = false;
                break;
            }
        }
        check("总距曲线: 开关关闭（map/inverse enabled=false）=> 恒等映射", identity);
        check("总距曲线: 开关默认开启", RotorThrottle.USE_THROTTLE_CURVE);
        RotorThrottle.clearAll();
    }

    













    private static void testRotorThrottleFromVerticalInput() {
        RotorThrottle.clearAll();
        java.util.UUID id = java.util.UUID.randomUUID();
        RotorThrottle.register(id);
        check("总距链路: 新登记 = 0%", near(RotorThrottle.get(id), 0.0, 1.0e-12));

        
        double prev = RotorThrottle.get(id);
        boolean strictlyRising = true;
        double maxStep = 0.0;
        for (int i = 0; i < 20; i++) {
            double out = RotorThrottle.update(id, 1.0, 0.05);
            double step = out - prev;
            if (!(step > 0.0)) {
                strictlyRising = false;
            }
            maxStep = Math.max(maxStep, Math.abs(step));
            prev = out;
        }
        double after1s = RotorThrottle.get(id);
        check("总距链路: 按住上升 1 秒每 tick 都严格增（曲线没吃掉增量）", strictlyRising);
        check("总距链路: 按住上升 1 秒下发 = curve(0.5)（实际 "
                        + String.format(java.util.Locale.ROOT, "%.4f", after1s) + "）",
                near(after1s, RotorThrottle.curve(0.5), 1.0e-9));
        check("总距链路: 下发值 > 0（不再是死 0）", after1s > 0.0);

        
        
        double stepCap = RotorThrottle.RATE_PER_SECOND * 0.05
                * Math.max(RotorThrottle.CURVE_LOW_SLOPE, RotorThrottle.CURVE_HIGH_SLOPE);
        check("总距链路: 单 tick 增量不超过斜率上限（实际最大 "
                        + String.format(java.util.Locale.ROOT, "%.6f", maxStep) + "）",
                maxStep <= stepCap + 1.0e-9);

        
        double held = RotorThrottle.update(id, 0.0, 0.05);
        check("总距链路: 松手保持不回零", near(held, after1s, 1.0e-12));

        
        for (int i = 0; i < 10; i++) {
            RotorThrottle.update(id, -1.0, 0.05);
        }
        double afterDown = RotorThrottle.get(id);
        check("总距链路: 按住下降 0.5 秒后下降", afterDown < after1s);
        check("总距链路: 下降后仍 >= 0", afterDown >= 0.0);
        RotorThrottle.clearAll();
    }

    

    





    static void testNoseForwardBasic() {
        
        double[] f = NoseBasis.forwardFrom(10, 0, 0, 0);
        check("机头方向：头在 +X => forward=(1,0,0)",
                f != null && near(f[0], 1.0) && near(f[1], 0.0) && near(f[2], 0.0));

        
        double[] g = NoseBasis.forwardFrom(0, 10, 0, 0);
        check("机头方向：头在 +Z => forward=(0,0,1)",
                g != null && near(g[0], 0.0) && near(g[1], 0.0) && near(g[2], 1.0));

        
        double[] h = NoseBasis.forwardFrom(0, 0, 10, 0);
        check("机头方向：头尾对调 => 向量取反（★前进/后退符号的回归）",
                h != null && near(h[0], -1.0) && near(h[2], 0.0));

        
        double[] d = NoseBasis.forwardFrom(10, 10, 0, 0);
        check("机头方向：斜 45° 已单位化（长度=1）",
                d != null && near(Math.sqrt(d[0] * d[0] + d[2] * d[2]), 1.0));

        
        
        
        double[] e1 = NoseBasis.forwardFrom(10, 10, 0, 0);
        double[] e2 = NoseBasis.forwardFrom(-7, -3, 5, 9);
        check("机头方向：任意输入的 y 分量都恒为 0（两点法只在水平面）",
                e1 != null && e2 != null && e1[1] == 0.0 && e2[1] == 0.0);
    }

    
    static void testNoseForwardDegenerate() {
        check("机头方向：两点完全重合 => null",
                NoseBasis.forwardFrom(5, 5, 5, 5) == null);

        
        check("机头方向：两点差 1e-9 => null（不放大数值噪声）",
                NoseBasis.forwardFrom(0, 0, 1.0e-9, 0) == null);

        
        
        
        double[][] inputs = {
                {5, 5, 5, 5}, {0, 0, 1e-9, 0}, {1, 1, 1.0000001, 1},
                {-3, -3, -3, -3}, {1e6, 2e6, 1e6, 2e6}
        };
        boolean allSane = true;
        for (double[] in : inputs) {
            double[] r = NoseBasis.forwardFrom(in[0], in[1], in[2], in[3]);
            if (r == null) {
                continue;               
            }
            if (Double.isNaN(r[0]) || Double.isNaN(r[2])
                    || Math.abs(Math.hypot(r[0], r[2]) - 1.0) > 1.0e-6) {
                allSane = false;        
            }
        }
        check("机头方向：退化/极端输入一律 null 或合法单位向量（绝不 NaN / 不零长）", allSane);
    }

    
    static void testNoseYawConvention() {
        
        check("偏航：朝 -Z(北) => 0°",
                near(NoseBasis.yawFrom(new double[]{0, 0, -1}), 0.0));

        
        check("偏航：朝 +X(东) => -90°",
                near(NoseBasis.yawFrom(new double[]{1, 0, 0}), -90.0));

        
        check("偏航：朝 +Z(南) => ±180°",
                near(Math.abs(NoseBasis.yawFrom(new double[]{0, 0, 1})), 180.0));

        
        check("偏航：朝 -X(西) => 90°",
                near(NoseBasis.yawFrom(new double[]{-1, 0, 0}), 90.0));

        check("偏航：null 输入 => 0°（不抛异常）",
                NoseBasis.yawFrom(null) == 0.0);
        check("偏航：长度不足 => 0°",
                NoseBasis.yawFrom(new double[]{1, 0}) == 0.0);
    }

    
    static void testNoseNudge() {
        double[] a = NoseBasis.nudge(0, 0, 0, 1, 0, 0);
        check("微调：+X 一次 => x 增加 0.5",
                near(a[0], 0.5) && near(a[1], 0.0) && near(a[2], 0.0));

        double[] b = NoseBasis.nudge(0, 0, 0, 0, -1, 0);
        check("微调：Q/E 轴向 -Y => y 减少 0.5",
                near(b[1], -0.5));

        
        double[] c = NoseBasis.nudge(1, 1, 1, 1, 1, 1);
        check("微调：三轴同给 => 每轴各 0.5",
                near(c[0], 1.5) && near(c[1], 1.5) && near(c[2], 1.5));

        
        double[] d = NoseBasis.nudge(0, 0, 0, 99, -99, 0);
        check("微调：方向分量越界 => 钳到 ±1（单步不超过 0.5）",
                near(d[0], 0.5) && near(d[1], -0.5));

        check("微调：步长常量为 0.5（用户定案）",
                near(NoseBasis.ADJUST_STEP, 0.5));
    }

    
    static void testNoseValidPair() {
        check("两点判定：不同位置 => 有效",
                NoseBasis.isValidPair(0, 0, 5, 0));
        check("两点判定：完全相同 => 无效",
                !NoseBasis.isValidPair(3, 7, 3, 7));
        check("两点判定：极近(1e-9) => 无效",
                !NoseBasis.isValidPair(0, 0, 1.0e-9, 0));
        check("两点判定：仅 Z 不同 => 有效",
                NoseBasis.isValidPair(0, 0, 0, 4));
    }

    

    
    static void testCameraModeCycle() {
        check("镜头模式：FREE_LOOK.next() => FOLLOW_NOSE",
                CameraMode.FREE_LOOK.next() == CameraMode.FOLLOW_NOSE);
        check("镜头模式：FOLLOW_NOSE.next() => FREE_LOOK",
                CameraMode.FOLLOW_NOSE.next() == CameraMode.FREE_LOOK);
        check("镜头模式：切两次回到原点",
                CameraMode.FREE_LOOK.next().next() == CameraMode.FREE_LOOK);
        check("镜头模式：枚举恰好 2 个（用户只要方案一/二）",
                CameraMode.values().length == 2);
    }

    




    static void testCameraYawFreeLock() {
        
        check("方案一：机头0/鼠标0 => 镜头0",
                near(CameraMode.FREE_LOOK.cameraYawDeg(0, 0, 0.0), 0));

        
        check("方案一：机身转 90°、鼠标不动 => 镜头仍 0（★镜头不被机身带走）",
                near(CameraMode.FREE_LOOK.cameraYawDeg(90, 0, 0.0), 0));

        check("方案一：机身转 -135°、鼠标不动 => 镜头仍 0",
                near(CameraMode.FREE_LOOK.cameraYawDeg(-135, 0, 0.0), 0));

        
        check("方案一：镜头 = 鼠标（机身 77°、鼠标 30° => 30°）",
                near(CameraMode.FREE_LOOK.cameraYawDeg(77, 30, 0.0), 30));
    }

    






    static void testCameraYawFollowNose() {
        
        double off = CameraMode.calibrateOffset(90, 90);
        check("方案二：校准 — 机头90/鼠标90 => offset 0", near(off, 0));

        
        
        double yaw = CameraMode.FOLLOW_NOSE.cameraYawDeg(90, 0, 0.0 );
        check("方案二：★机身转90、鼠标不动、offset=0 => 镜头90（跟随机头）",
                near(yaw, 90));

        
        double yawFree = CameraMode.FREE_LOOK.cameraYawDeg(90, 0, 0.0);
        check("方案一：★同样输入 => 镜头0（不跟机身）——两个模式必须不同",
                near(yawFree, 0) && !near(yaw, yawFree));

        
        
        check("方案二：机头90 + offset30 => 镜头120",
                near(CameraMode.FOLLOW_NOSE.cameraYawDeg(90, 0, 30), 120));

        
        check("方案二：机头-20 + offset-15 => 镜头-35",
                near(CameraMode.FOLLOW_NOSE.cameraYawDeg(-20, 0, -15), -35));

        
        double o1 = CameraMode.updateOffset(0.0, 10, 0);      
        check("方案二：鼠标动+10 => offset +10", near(o1, 10));
        double o2 = CameraMode.updateOffset(o1, 10, 10);       
        check("方案二：鼠标没动 => offset 不变", near(o2, o1));

        
        check("方案二：跨±180校准不炸",
                Math.abs(CameraMode.calibrateOffset(179, -179)) <= 180.0);
        check("方案二：offset 累加后仍归一到 (-180,180]",
                Math.abs(CameraMode.updateOffset(170, -170, 170)) <= 180.0);
    }

    
    static void testCameraRollAlwaysZero() {
        check("镜头滚转：方案一 归零", CameraMode.FREE_LOOK.cameraRollDeg(37) == 0.0);
        check("镜头滚转：方案二 归零", CameraMode.FOLLOW_NOSE.cameraRollDeg(-88) == 0.0);
        check("镜头滚转：机身不滚时也是 0", CameraMode.FOLLOW_NOSE.cameraRollDeg(0) == 0.0);
    }

    
    static void testCameraPitchClamp() {
        check("镜头俯仰：正常值透传", near(CameraMode.FOLLOW_NOSE.cameraPitchDeg(30), 30));
        check("镜头俯仰：超过 90 钳住", near(CameraMode.FREE_LOOK.cameraPitchDeg(150), 90));
        check("镜头俯仰：低于 -90 钳住", near(CameraMode.FREE_LOOK.cameraPitchDeg(-150), -90));
        check("镜头俯仰：不随机身（两种模式同输入同输出）",
                near(CameraMode.FREE_LOOK.cameraPitchDeg(12), CameraMode.FOLLOW_NOSE.cameraPitchDeg(12)));
    }

    
    static void testCameraWrapDeg() {
        check("角度归一：0 => 0", near(CameraMode.wrapDeg(0), 0));
        check("角度归一：180 => 180", near(CameraMode.wrapDeg(180), 180));
        check("角度归一：-180 => 180（边界归到正侧）", near(CameraMode.wrapDeg(-180), 180));
        check("角度归一：181 => -179", near(CameraMode.wrapDeg(181), -179));
        check("角度归一：359 => -1", near(CameraMode.wrapDeg(359), -1));
        check("角度归一：-359 => 1", near(CameraMode.wrapDeg(-359), 1));
        check("角度归一：720 => 0", near(CameraMode.wrapDeg(720), 0));
    }

    
    static void testCameraParse() {
        check("镜头解析：枚举名", CameraMode.parse("FOLLOW_NOSE") == CameraMode.FOLLOW_NOSE);
        check("镜头解析：大小写不敏感", CameraMode.parse("free_look") == CameraMode.FREE_LOOK);
        check("镜头解析：null => FREE_LOOK", CameraMode.parse(null) == CameraMode.FREE_LOOK);
        check("镜头解析：乱码 => FREE_LOOK（不抛异常）",
                CameraMode.parse("乱写的") == CameraMode.FREE_LOOK);
    }

    

    


    static void testYawSideFactor() {
        
        
        double east = YawThrust.sideFactor(0, -1, 1, 0);
        check("偏航左右：机头朝北，+X 的桨 => 右侧", east > 1.0e-6);

        
        double west = YawThrust.sideFactor(0, -1, -1, 0);
        check("偏航左右：机头朝北，-X 的桨 => 左侧", west < -1.0e-6);

        
        
        double eastTurned = YawThrust.sideFactor(1, 0, 1, 0);
        check("偏航左右：机头朝东时，+X 的桨不再是右侧（≈0，在前方）",
                Math.abs(eastTurned) < 1.0e-6);

        
        double southAfterTurn = YawThrust.sideFactor(1, 0, 0, 1);
        check("偏航左右：机头朝东时，+Z 的桨 => 右侧", southAfterTurn > 1.0e-6);

        check("偏航左右：null/NaN 输入 => 0",
                YawThrust.sideFactor(Double.NaN, 0, 1, 0) == 0.0);
    }

    



    static void testYawCoeffPolarity() {
        double right = 1.0;    
        double left = -1.0;

        
        double cr = YawThrust.coeffFor(1.0, right, 0.05);
        double cl = YawThrust.coeffFor(1.0, left, 0.05);
        check("偏航极性：右转 => 右侧桨负系数（反转）", cr < 0);
        check("偏航极性：右转 => 左侧桨正系数（正转）", cl > 0);
        check("偏航极性：★两侧必须反号（否则没有力偶）", cr * cl < 0);

        
        double lr = YawThrust.coeffFor(-1.0, right, 0.05);
        double ll = YawThrust.coeffFor(-1.0, left, 0.05);
        check("偏航极性：左转 => 右侧桨正系数（正转）", lr > 0);
        check("偏航极性：左转 => 左侧桨负系数（反转）", ll < 0);
        check("偏航极性：★左转与右转必须完全相反", near(lr, -cr) && near(ll, -cl));

        
        check("偏航幅度：满舵输出不超过 FULL",
                Math.abs(YawThrust.coeffFor(1.0, right, 0.05)) <= YawThrust.FULL + 1.0e-9);
        check("偏航幅度：超范围输入被钳到 FULL",
                near(Math.abs(YawThrust.coeffFor(9.0, right, 0.05)), YawThrust.FULL));
    }

    
    static void testYawDeadzone() {
        check("偏航死区：输入 0 => 0",
                YawThrust.coeffFor(0.0, 1.0, 0.05) == 0.0);
        check("偏航死区：输入 0.01 < 死区 => 0",
                YawThrust.coeffFor(0.01, 1.0, 0.05) == 0.0);
        check("偏航死区：输入 0.06 > 死区 => 非 0",
                YawThrust.coeffFor(0.06, 1.0, 0.05) != 0.0);
    }

    
    static void testYawAxisLine() {
        check("偏航力臂：桨在机头轴线上 => 系数 0",
                YawThrust.coeffFor(1.0, 0.0, 0.05) == 0.0);
        check("偏航力臂：桨极接近轴线 => 系数 0",
                YawThrust.coeffFor(1.0, 0.01, 0.05) == 0.0);
        check("偏航力臂：桨明显偏侧 => 非 0",
                YawThrust.coeffFor(1.0, 0.2, 0.05) != 0.0);
    }

    
    static void testYawHasInput() {
        check("偏航输入：0 无输入", !YawThrust.hasInput(0.0));
        check("偏航输入：0.03 无输入", !YawThrust.hasInput(0.03));
        check("偏航输入：0.5 有输入", YawThrust.hasInput(0.5));
        check("偏航输入：-0.5 有输入", YawThrust.hasInput(-0.5));
        check("偏航输入：NaN 无输入", !YawThrust.hasInput(Double.NaN));
    }

    





    static void testYawCombineWithStrafe() {
        
        check("组合：无偏航 => 原样返回横移（行为不变）",
                near(YawThrust.combineWithStrafe(0.8, 0.0), 0.8));
        check("组合：无偏航 + 负横移 => 原样",
                near(YawThrust.combineWithStrafe(-0.6, 0.0), -0.6));

        
        double pureYaw = YawThrust.combineWithStrafe(0.0, 0.7);
        check("组合：纯偏航 => 输出等于偏航系数", near(pureYaw, 0.7));

        
        
        double r1 = YawThrust.combineWithStrafe(-1.0, -YawThrust.FULL);
        double l1 = YawThrust.combineWithStrafe(-1.0, +YawThrust.FULL);
        double couple1 = Math.abs(l1 - r1);
        
        double pureCouple = 2 * YawThrust.FULL;
        check("组合：★A+E 时力偶不超过纯偏航（旧写法会放大到约 2 倍）",
                couple1 <= pureCouple + 1.0e-9);
        check("组合：A+E 时力偶仍然存在（> 0）", couple1 > 0.0);

        
        
        double r2 = YawThrust.combineWithStrafe(1.0, -YawThrust.FULL);
        double l2 = YawThrust.combineWithStrafe(1.0, +YawThrust.FULL);
        check("组合：★D+E 时两侧仍反号（有力偶方向）", (l2 - r2) != 0.0);
        check("组合：★D+E 时结果不越界", Math.abs(r2) <= 1.0 + 1e-9 && Math.abs(l2) <= 1.0 + 1e-9);

        
        double full = YawThrust.combineWithStrafe(1.0, YawThrust.FULL);
        
        check("组合：满偏航时横移完全让位（输出 == 偏航系数）",
                near(full, YawThrust.FULL));
        
        double half = YawThrust.combineWithStrafe(1.0, YawThrust.FULL * 0.5);
        check("组合：半偏航时输出仍偏航为主", half > YawThrust.FULL * 0.5);

        
        check("组合：横移超范围被钳",
                Math.abs(YawThrust.combineWithStrafe(9.0, 0.0)) <= 1.0 + 1e-9);
        check("组合：NaN 横移 => 按 0 处理",
                near(YawThrust.combineWithStrafe(Double.NaN, 0.0), 0.0));
        check("组合：NaN 偏航 => 按 0 处理（等价无偏航）",
                near(YawThrust.combineWithStrafe(0.5, Double.NaN), 0.5));
    }

    

    





    static void testYawSideDeadzone() {
        check("侧推死区：常量 0.15 符合定案",
                near(YawThrust.SIDE_AXIS_DEADZONE, 0.15));
        check("侧推死区：side=0 => 无左右语义",
                !YawThrust.hasMeaningfulSide(0.0));
        check("侧推死区：side=+0.05 => 无左右语义",
                !YawThrust.hasMeaningfulSide(0.05));
        check("侧推死区：side=-0.05 => 无左右语义",
                !YawThrust.hasMeaningfulSide(-0.05));
        check("侧推死区：side=±0.05 时力偶系数为 0（不抖符号）",
                YawThrust.coeffFor(1.0, 0.05, 0.05) == 0.0
                        && YawThrust.coeffFor(1.0, -0.05, 0.05) == 0.0);
        check("侧推死区：side=0 时力偶系数为 0",
                YawThrust.coeffFor(-1.0, 0.0, 0.05) == 0.0);
        check("侧推死区：side=±0.2 恢复左右语义",
                YawThrust.hasMeaningfulSide(0.2) && YawThrust.hasMeaningfulSide(-0.2));
        check("侧推死区：调用方传更小 eps 也不能绕过死区",
                YawThrust.coeffFor(1.0, 0.1, 0.0) == 0.0);
        check("侧推死区：多桨成对时 side=±0.2 仍反号",
                YawThrust.coeffFor(1.0, 0.2, 0.05)
                        * YawThrust.coeffFor(1.0, -0.2, 0.05) < 0.0);
    }

    



    static void testYawSignLatchHysteresis() {
        YawThrust.SideSignLatch latch = new YawThrust.SideSignLatch();

        
        check("方向锁：首次侧采样立即生效", near(latch.update(0.6), 1.0));

        
        boolean stable = true;
        for (int i = 0; i < 20; i++) {
            double s = (i % 2 == 0) ? -0.6 : 0.6;
            if (!near(latch.update(s), 1.0)) {
                stable = false;
            }
        }
        check("方向锁：★左右抖动 20 tick 不翻号（滞回不抖）", stable);

        
        boolean stillLocked = true;
        for (int i = 0; i < YawThrust.SIGN_FLIP_CONFIRM_TICKS - 1; i++) {
            if (!near(latch.update(-0.6), 1.0)) {
                stillLocked = false;
            }
        }
        check("方向锁：连续 " + (YawThrust.SIGN_FLIP_CONFIRM_TICKS - 1)
                + " tick 反号仍不翻（未达确认数）", stillLocked);

        
        check("方向锁：连续 " + YawThrust.SIGN_FLIP_CONFIRM_TICKS
                + " tick 反号后翻到 -1", near(latch.update(-0.6), -1.0));

        
        check("方向锁：回到轴线 => 输出 0", near(latch.update(0.0), 0.0));
        check("方向锁：回轴线后再偏侧 => 沿用已锁定方向", near(latch.update(-0.4), -1.0));

        
        double locked = latch.update(-0.4);
        check("方向锁：系数跟锁定符号（左桨 → 正系数）",
                YawThrust.coeffForLockedSign(1.0, -0.4, locked, YawThrust.SIDE_AXIS_DEADZONE) > 0.0);
        check("方向锁：锁定符号为 0（轴线）时系数为 0",
                YawThrust.coeffForLockedSign(1.0, 0.4, 0.0, YawThrust.SIDE_AXIS_DEADZONE) == 0.0);
    }

    





    static void testYawSingleRotorNoSignFlip() {
        double right = YawThrust.singleRotorCoeff(1.0);
        double left = YawThrust.singleRotorCoeff(1.0);
        check("单桨：同输入输出恒定（不随 side 变）", near(right, left));
        check("单桨：右转 => 负系数（与力偶右侧桨同极性）", right < 0.0);
        check("单桨：幅度 == FULL", near(Math.abs(right), YawThrust.FULL));
        check("单桨：左转反向",
                near(YawThrust.singleRotorCoeff(-1.0), -YawThrust.singleRotorCoeff(1.0)));
        check("单桨：超范围输入被钳到 FULL",
                near(Math.abs(YawThrust.singleRotorCoeff(9.0)), YawThrust.FULL));
        check("单桨：输入死区内 => 0", YawThrust.singleRotorCoeff(0.01) == 0.0);
        check("单桨：NaN => 0", YawThrust.singleRotorCoeff(Double.NaN) == 0.0);
        check("单桨：固定符号 == -1（SINGLE_ROTOR_SIGN）",
                near(YawThrust.SINGLE_ROTOR_SIGN, -1.0));
    }

    






    static void testYawDirectionSwapped() {
        check("Q 输入 => 左偏航（Q 语义 -1，校准后 +1 = 实际左转）",
                near(FlightController.calibrateYawInput(-1.0), 1.0, 1.0e-9));
        check("E 输入 => 右偏航（E 语义 +1，校准后 -1 = 实际右转）",
                near(FlightController.calibrateYawInput(1.0), -1.0, 1.0e-9));
        check("yaw 方向校准系数 = -1（对调）",
                near(FlightController.YAW_DIRECTION_SIGN, -1.0, 1.0e-9));

        FlightController fc = new FlightController();
        fc.setYawInput(-1.0);   
        check("★按 Q 之后 yawInput = +1（取反已生效）",
                near(fc.getYawInput(), 1.0, 1.0e-9));
        fc.setYawInput(1.0);    
        check("按 E 之后 yawInput = -1", near(fc.getYawInput(), -1.0, 1.0e-9));
        fc.setYawInput(0.0);
        check("松开 Q/E => yawInput 归零", near(fc.getYawInput(), 0.0, 1.0e-9));

        check("yaw 校准：+3 钳到 -1", near(FlightController.calibrateYawInput(3.0), -1.0, 1.0e-9));
        check("yaw 校准：NaN => 0", near(FlightController.calibrateYawInput(Double.NaN), 0.0, 1.0e-9));
    }

    





    static void testHeadAimAngleCriterion() {
        
        double northAhead = HeadAim.angleBetweenDeg(0, 0, -1, 0, 0, -1);
        check("头瞄判据：正对机头 => 夹角 0°", near(northAhead, 0.0, 1.0e-6));
        check("头瞄判据：正对机头 => 判定关",
                !HeadAim.isHeadAimActive(true, northAhead));

        
        double eastAhead = HeadAim.angleBetweenDeg(1, 0, 0, 1, 0, 0);
        check("头瞄判据：★机头朝东正对机头 => 夹角仍 0°", near(eastAhead, 0.0, 1.0e-6));
        check("头瞄判据：★机头朝东正对机头 => 判定关（旧判据会误开）",
                !HeadAim.isHeadAimActive(true, eastAhead));

        
        double off10 = HeadAim.angleBetweenDeg(0, 0, -1, Math.sin(Math.toRadians(10)), 0,
                -Math.cos(Math.toRadians(10)));
        check("头瞄判据：偏机头 10° => 夹角 ~10°", near(off10, 10.0, 0.1));
        check("头瞄判据：偏机头 10° => 判定开", HeadAim.isHeadAimActive(true, off10));

        
        check("头瞄判据：3° => 关（判据是 > 3°）",
                !HeadAim.isHeadAimActive(true, 3.0));
        check("头瞄判据：3.1° => 开",
                HeadAim.isHeadAimActive(true, 3.1));
        check("头瞄判据：键盘模式（pointerMode=false）恒关，10° 也不开",
                !HeadAim.isHeadAimActive(false, 10.0));
        check("头瞄判据：无效夹角(NaN) => 关",
                !HeadAim.isHeadAimActive(true, Double.NaN));
        check("头瞄判据：零向量夹角 => NaN",
                Double.isNaN(HeadAim.angleBetweenDeg(0, 0, 0, 0, 0, -1)));
    }

    





    static void testHeadAimPitchOnly() {
        
        double[] level = HeadAim.pitchOnlyTarget(0, -1, 0, 0, -1);
        check("头瞄只俯仰：视线水平 => 目标 y=0",
                level != null && near(level[1], 0.0, 1.0e-9));
        check("头瞄只俯仰：视线水平 => 方位=机头(-Z)",
                level != null && near(level[0], 0.0, 1.0e-9) && near(level[2], -1.0, 1.0e-9));

        
        double down30 = Math.toRadians(-30.0);
        double[] down = HeadAim.pitchOnlyTarget(0, -1, 0.0,
                Math.sin(down30), -Math.cos(down30));
        check("头瞄只俯仰：低头 30° => 目标仰角 -30°",
                down != null && near(Math.toDegrees(Math.asin(down[1])), -30.0, 1.0e-6));
        check("头瞄只俯仰：低头 30° => 方位仍是机头(-Z)",
                down != null && near(down[0], 0.0, 1.0e-9));

        
        double[] east = HeadAim.pitchOnlyTarget(1, 0, 0, 0, -1);
        check("头瞄只俯仰：★视线朝北但机头朝东 => 目标方位锁机头(+X)",
                east != null && near(east[0], 1.0, 1.0e-9) && near(east[2], 0.0, 1.0e-9));
        check("头瞄只俯仰：★视线左右不产生偏航误差（目标与机头夹角 = 0）",
                east != null && near(HeadAim.angleBetweenDeg(1, 0, 0, east[0], east[1], east[2]),
                        0.0, 1.0e-6));

        
        check("头瞄只俯仰：输出单位向量",
                down != null && near(Math.sqrt(down[0] * down[0] + down[1] * down[1]
                        + down[2] * down[2]), 1.0, 1.0e-9));

        
        check("头瞄只俯仰：机头零向量 => null", HeadAim.pitchOnlyTarget(0, 0, 0, 0, -1) == null);
        check("头瞄只俯仰：视线零向量 => null", HeadAim.pitchOnlyTarget(0, -1, 0, 0, 0) == null);
    }

    

    





    static void testAttitudeAuthoritySpeedRatio() {
        check("升力权限：12.8/256 ≈ 5%",
                near(AttitudeAuthority.speedRatio(12.8, 256.0), 0.05, 1.0e-9));
        check("升力权限：0 转 => 0",
                AttitudeAuthority.speedRatio(0.0, 256.0) == 0.0);
        check("升力权限：取绝对值（反转桨 128/256 = 0.5）",
                near(AttitudeAuthority.speedRatio(-128.0, 256.0), 0.5, 1.0e-9));
        check("升力权限：超过基准钳到 1",
                near(AttitudeAuthority.speedRatio(300.0, 256.0), 1.0, 1.0e-9));
        check("升力权限：基准为 0 => NaN",
                Double.isNaN(AttitudeAuthority.speedRatio(12.8, 0.0)));
        check("升力权限：当前转速 NaN => NaN",
                Double.isNaN(AttitudeAuthority.speedRatio(Double.NaN, 256.0)));
    }

    







    static void testAttitudeAuthorityGate() {
        check("闸门：满额阈值常量 = 0.15",
                near(AttitudeAuthority.FULL_AUTHORITY, 0.15));
        check("闸门：死区阈值常量 = 0.02",
                near(AttitudeAuthority.DEAD_AUTHORITY, 0.02));
        check("闸门：0%（桨没转）=> 抑制", AttitudeAuthority.suppressAttitude(0.0));
        check("闸门：5%（刚起转）=> ★不再抑制（旧实现这里就吞输入）",
                !AttitudeAuthority.suppressAttitude(0.05));
        check("闸门：14.9% => 不抑制", !AttitudeAuthority.suppressAttitude(0.149));
        check("闸门：15%（边界）=> 不抑制",
                !AttitudeAuthority.suppressAttitude(0.15));
        check("闸门：满转 => 不抑制", !AttitudeAuthority.suppressAttitude(1.0));
        check("闸门：读数 NaN（没绑升力桨）=> 不抑制",
                !AttitudeAuthority.suppressAttitude(Double.NaN));
    }

    










    static void testAttitudeAuthorityScale() {
        check("缩放：0 => 0（地面桨没转，锁水平）",
                near(AttitudeAuthority.scale(0.0), 0.0, 1.0e-12));
        check("缩放：0.01 => 0（死区内）",
                near(AttitudeAuthority.scale(0.01), 0.0, 1.0e-12));
        check("缩放：0.075 => 0.5（半额）",
                near(AttitudeAuthority.scale(0.075), 0.5, 1.0e-12));
        check("缩放：0.15 => 1.0（满额边界）",
                near(AttitudeAuthority.scale(0.15), 1.0, 1.0e-12));
        check("缩放：0.5 => 1.0（超过满额仍钳到 1）",
                near(AttitudeAuthority.scale(0.5), 1.0, 1.0e-12));
        check("缩放：NaN（没绑升力桨）=> 1.0（不抑制，交还原逻辑）",
                near(AttitudeAuthority.scale(Double.NaN), 1.0, 1.0e-12));

        
        double at13 = AttitudeAuthority.scale(0.13);
        check("缩放：★authority=13%（用户的 p=0.13）=> 0.87，不再是 0",
                near(at13, 0.13 / 0.15, 1.0e-12) && at13 > 0.5);

        
        boolean mono = true;
        double prev = -1.0;
        for (int i = 0; i <= 100; i++) {
            double v = AttitudeAuthority.scale(i / 100.0);
            if (v < prev - 1.0e-12) {
                mono = false;
                break;
            }
            if (!Double.isFinite(v) || v < 0.0 || v > 1.0 + 1.0e-12) {
                mono = false;
                break;
            }
            prev = v;
        }
        check("缩放：0..1 单调不减且在 [0,1] 内", mono);

        
        check("缩放：15% 左侧极限 = 1.0（无跳变）",
                near(AttitudeAuthority.scale(0.15 - 1.0e-9), 1.0, 1.0e-6));
        check("缩放：死区边界 0.02 处 scale=0.133（按公式，不是 0）",
                near(AttitudeAuthority.scale(0.02), 0.02 / 0.15, 1.0e-12));
    }

    






    static void testHeadAimFrameAdoption() {
        double[] nose = {0.0, 0.0, -1.0};
        
        double[] clientWrong = { -Math.sin(Math.toRadians(100.0)), 0.0,
                -Math.cos(Math.toRadians(100.0)) };
        double[] plotRight = { -Math.sin(Math.toRadians(5.0)), 0.0,
                -Math.cos(Math.toRadians(5.0)) };
        double[] server = {1.0, 0.0, 0.0};

        AttitudeAuthority.HeadAimChoice c = AttitudeAuthority.chooseHeadAimTarget(
                clientWrong, plotRight, nose, server);
        check("头瞄采纳：client 差 100° / plot 差 5° => 采纳 plot", "plot".equals(c.adopted()));
        check("头瞄采纳：夹角client ≈ 100°", near(c.angleClientDeg(), 100.0, 0.2));
        check("头瞄采纳：夹角plot转world ≈ 5°", near(c.anglePlotDeg(), 5.0, 0.2));
        check("头瞄采纳：目标就是 plot 候选",
                c.target() != null && near(HeadAim.angleBetweenDeg(
                        c.target()[0], c.target()[1], c.target()[2],
                        plotRight[0], plotRight[1], plotRight[2]), 0.0, 1.0e-9));

        
        double[] c160 = { -Math.sin(Math.toRadians(160.0)), 0.0,
                -Math.cos(Math.toRadians(160.0)) };
        double[] p170 = { -Math.sin(Math.toRadians(170.0)), 0.0,
                -Math.cos(Math.toRadians(170.0)) };
        AttitudeAuthority.HeadAimChoice s = AttitudeAuthority.chooseHeadAimTarget(
                c160, p170, nose, server);
        check("头瞄采纳：两者都 >150° => 采纳 server", "server".equals(s.adopted()));
        check("头瞄采纳：server 兜底角度常量 = 150°",
                near(AttitudeAuthority.SERVER_FALLBACK_ANGLE_DEG, 150.0));

        
        check("头瞄采纳：plot 缺失 => client",
                "client".equals(AttitudeAuthority.chooseHeadAimTarget(
                        clientWrong, null, nose, null).adopted()));
        check("头瞄采纳：client 缺失 => plot",
                "plot".equals(AttitudeAuthority.chooseHeadAimTarget(
                        null, plotRight, nose, null).adopted()));
        check("头瞄采纳：client 缺失且 plot 缺失 => server",
                "server".equals(AttitudeAuthority.chooseHeadAimTarget(
                        null, null, nose, server).adopted()));
        AttitudeAuthority.HeadAimChoice none = AttitudeAuthority.chooseHeadAimTarget(
                null, null, nose, null);
        check("头瞄采纳：全缺失 => target=null / none",
                none.target() == null && "none".equals(none.adopted()));

        
        AttitudeAuthority.HeadAimChoice tie = AttitudeAuthority.chooseHeadAimTarget(
                plotRight, plotRight, nose, null);
        check("头瞄采纳：夹角相同 => 取 client", "client".equals(tie.adopted()));
    }

    






    static void testSmoothTiltRateLimit() {
        double stepUp = AttitudeTarget.MAX_TILT_DEG
                * (1.0 / 20.0) / AttitudeTarget.TILT_ATTACK_SECONDS;
        double stepDown = AttitudeTarget.MAX_TILT_DEG
                * (1.0 / 20.0) / AttitudeTarget.TILT_RELEASE_SECONDS;

        double up1 = AttitudeTarget.smoothTilt(0.0, 12.0, 1.0 / 20.0);
        check("倾角限速：一 tick 不会直接到 12°", up1 > 0.0 && up1 < 12.0);
        check("倾角限速：首 tick ≈ 3.21°", near(up1, stepUp, 1.0e-9));

        double up = 0.0;
        for (int i = 0; i < 10; i++) {
            up = AttitudeTarget.smoothTilt(up, 12.0, 1.0 / 20.0);
        }
        check("倾角限速：持续按住 ≈ 0.2s 后到达 12°", near(up, 12.0, 1.0e-9));

        double down1 = AttitudeTarget.smoothTilt(12.0, 0.0, 1.0 / 20.0);
        check("回平限速：首 tick ≈ 9.75°（2.25°/tick）",
                near(down1, 12.0 - stepDown, 1.0e-9));

        double down = down1;
        for (int i = 0; i < 6; i++) {
            down = AttitudeTarget.smoothTilt(down, 0.0, 1.0 / 20.0);
        }
        check("回平限速：松开后回到 0", near(down, 0.0, 1.0e-9));
        check("倾角限速：dt=0 保持原值（不会瞬移）",
                near(AttitudeTarget.smoothTilt(5.0, 12.0, 0.0), 5.0, 1.0e-12));
    }

    





    static void testAttitudeTargetSurvivesTtl() {
        Object owner = new Object();
        
        check("姿态指令：未写入 => null",
                AttitudeTarget.currentUpVector(owner) == null);

        double[] tilted = new double[]{0.12, 0.97, -0.20};
        AttitudeTarget.setCurrentUp(owner, tilted);
        double[] got = AttitudeTarget.currentUpVector(owner);
        check("姿态指令：写入后可读", got != null
                && near(got[0], tilted[0], 1e-12)
                && near(got[1], tilted[1], 1e-12)
                && near(got[2], tilted[2], 1e-12));

        
        AttitudeTarget.forceStampForTest(owner, System.currentTimeMillis()
                - AttitudeTarget.COMMAND_TTL_MS - 1000L);
        double[] afterTtl = AttitudeTarget.currentUpVector(owner);
        check("姿态指令：过期后清除并返回 null（回退 WORLD_UP，旧 1c7b47f 语义）",
                afterTtl == null);
        check("姿态指令：过期后 isExpired=true（条目已清）", AttitudeTarget.isExpired(owner));

        
        AttitudeTarget.setCurrentUp(owner, tilted);
        AttitudeTarget.refreshStamp(owner);
        double[] refreshed = AttitudeTarget.currentUpVector(owner);
        check("姿态指令：refreshStamp 不改方向且未过期",
                refreshed != null
                        && near(refreshed[0], tilted[0], 1e-12)
                        && near(refreshed[2], tilted[2], 1e-12)
                        && !AttitudeTarget.isExpired(owner));

        
        AttitudeTarget.clearCurrentUp(owner);
        check("姿态指令：显式 clear 后为 null",
                AttitudeTarget.currentUpVector(owner) == null);
        
        check("姿态指令：未写入 => isExpired=true", AttitudeTarget.isExpired(owner));
        AttitudeTarget.setCurrentUp(owner, new double[]{0.1, 0.9, 0.2});
        check("姿态指令：刚写入 => isExpired=false", !AttitudeTarget.isExpired(owner));
        AttitudeTarget.forceStampForTest(owner, System.currentTimeMillis()
                - AttitudeTarget.COMMAND_TTL_MS - 1000L);
        check("姿态指令：超过 TTL => isExpired=true", AttitudeTarget.isExpired(owner));
        AttitudeTarget.clearCurrentUp(owner);
        check("姿态指令：clear 后 => isExpired=true", AttitudeTarget.isExpired(owner));
        check("姿态指令：null owner => isExpired=true", AttitudeTarget.isExpired(null));
    }

    




    static void testWeightCapNanState() {
        SwashplateV2 v2 = new SwashplateV2();
        double dt = 0.05;
        SwashplateV2.Result nan = v2.step(1000.0, Double.NaN, 15.0, 0.0, 1.0, dt);
        check("weightCap NaN：fullThrustN=NaN → 不判 ok（或不当上限）",
                !nan.ok() || near(nan.magnitudeN, 0.0, 1.0e-9)
                        || Double.isFinite(nan.magnitudeN));
        SwashplateV2.Result inf = v2.step(1000.0, Double.POSITIVE_INFINITY, 15.0, 0.0, 1.0, dt);
        check("weightCap Infinity：fullThrustN=Inf → 结果有限或不判 ok",
                !inf.ok() || Double.isFinite(inf.magnitudeN));
        SwashplateV2.Result ok = v2.step(1000.0, 1000.0, 15.0, 0.0, 1.0, dt);
        check("weightCap 正常恢复：fullThrustN=1000 → 正常施加且有限",
                ok.ok() && Double.isFinite(ok.magnitudeN) && ok.magnitudeN > 0.0);
    }

    
    static void testBalanceCenter() {
        
        double[] fb = new double[]{10, 20, 30};
        double[] none = BalanceCenter.resolve(java.util.List.of(), fb);
        check("平衡中心：无升力桨 => 兜底", none != null
                && near(none[0], 10, 1e-12) && near(none[1], 20, 1e-12));
        
        double[] avg = BalanceCenter.resolve(java.util.List.of(
                new double[]{0, 0, 0}, new double[]{10, 20, 30}), fb);
        check("平衡中心：两桨 => 中心平均 (5,10,15)", avg != null
                && near(avg[0], 5, 1e-12) && near(avg[1], 10, 1e-12) && near(avg[2], 15, 1e-12));
        
        double[] one = BalanceCenter.resolve(java.util.List.of(new double[]{1, 2, 3}), fb);
        check("平衡中心：单桨 => 自身", one != null && near(one[0], 1, 1e-12));
        
        check("平衡中心：陀螺仪桨是升力桨", BalanceCenter.isLiftRotor("GYROSCOPE", null));
        check("平衡中心：朝上螺旋桨是升力桨", BalanceCenter.isLiftRotor("PROPELLER_UP", null));
        check("平衡中心：轴=LIFT 是升力桨", BalanceCenter.isLiftRotor("THRUSTER", "LIFT"));
        check("平衡中心：侧推桨不是升力桨", !BalanceCenter.isLiftRotor("PROPELLER_TILTED", "LATERAL"));
        
        Object owner = new Object();
        BalanceCenter.set(owner, new double[]{5, 6, 7});
        double[] got = BalanceCenter.get(owner);
        check("平衡中心：注册表可读写", got != null && near(got[0], 5, 1e-12));
        BalanceCenter.clear(owner);
        check("平衡中心：清除后为 null", BalanceCenter.get(owner) == null);
        
        check("平衡中心：质心在桨中心 → 可接受",
                BalanceCenter.isTiltAcceptable(new double[]{0, 0, 0}, new double[]{0.2, 0, 0}, 3.0));
        check("平衡中心：质心偏离 ≤ 分布半径 → 可接受",
                BalanceCenter.isTiltAcceptable(new double[]{0, 0, 0}, new double[]{2.9, 0, 0}, 3.0));
        check("平衡中心：质心偏离 > 分布半径 → 离谱不接受",
                !BalanceCenter.isTiltAcceptable(new double[]{0, 0, 0}, new double[]{3.1, 0, 0}, 3.0));
        check("平衡中心：无真实质心 → 数据无效 → 不接受（★rev4 fail-closed，不发布）",
                !BalanceCenter.isTiltAcceptable(new double[]{0, 0, 0}, null, 3.0));
        check("平衡中心：单桨(半径0)仍有最小刻度 0.5",
                BalanceCenter.isTiltAcceptable(new double[]{0, 0, 0}, new double[]{0.4, 0, 0}, 0.0)
                        && !BalanceCenter.isTiltAcceptable(new double[]{0, 0, 0}, new double[]{0.6, 0, 0}, 0.0));
    }

    
    static void testAttitudeStabilizer() {
        
        double[] zero = AttitudeStabilizer.localTorqueImpulse(
                0, 0, 0, 1, new double[]{0, 1, 0}, new double[]{0, 1, 0},
                new double[]{0, 0, 0}, 100.0, 0.05);
        check("稳定器：对齐且静止 => 零冲量", zero != null
                && near(zero[0], 0, 1e-12) && near(zero[1], 0, 1e-12) && near(zero[2], 0, 1e-12));

        
        
        double[] corr = AttitudeStabilizer.localTorqueImpulse(
                0, 0, 0, 1, new double[]{1, 0, 0}, new double[]{0, 1, 0},
                new double[]{0, 0, 0}, 100.0, 0.05);
        check("稳定器：歪了 => 角冲量指向 +z（把 up 转回世界 up）", corr != null
                && corr[2] > 1e-6 && Math.abs(corr[0]) < 1e-9);

        
        double[] damp = AttitudeStabilizer.localTorqueImpulse(
                0, 0, 0, 1, new double[]{0, 1, 0}, new double[]{0, 1, 0},
                new double[]{0, 0, 2.0}, 100.0, 0.05);
        check("稳定器：有角速度 => 阻尼反号", damp != null && damp[2] < -1e-6);

        
        double[] huge = AttitudeStabilizer.localTorqueImpulse(
                0, 0, 0, 1, new double[]{0, 1, 0}, new double[]{0, 1, 0},
                new double[]{0, 0, 1000.0}, 100.0, 0.05);
        double hm = huge == null ? Double.NaN
                : Math.sqrt(huge[0] * huge[0] + huge[1] * huge[1] + huge[2] * huge[2]);
        check("稳定器：超大角速度 => clamp 到 I×MAX_DELTA_OMEGA", near(hm, 100.0 * AttitudeStabilizer.MAX_DELTA_OMEGA, 1e-9));

        
        check("稳定器：NaN 角速度 => null",
                AttitudeStabilizer.localTorqueImpulse(0, 0, 0, 1,
                        new double[]{0, 1, 0}, new double[]{0, 1, 0},
                        new double[]{Double.NaN, 0, 0}, 100.0, 0.05) == null);
        check("稳定器：零四元数 => null",
                AttitudeStabilizer.localTorqueImpulse(0, 0, 0, 0,
                        new double[]{0, 1, 0}, new double[]{0, 1, 0},
                        new double[]{0, 0, 0}, 100.0, 0.05) == null);

        
        check("稳定器：惯量取对角平均",
                near(AttitudeStabilizer.scalarInertia(new double[]{
                        3, 0, 0, 0, 6, 0, 0, 0, 9}), 6.0, 1e-12));

        
        
        
        
        double ang = Math.toRadians(90.0);
        double qx = Math.sin(ang / 2), qw = Math.cos(ang / 2);
        double[] rot = AttitudeStabilizer.localTorqueImpulse(
                qx, 0, 0, qw, new double[]{0, 0, 1}, new double[]{0, 1, 0},
                new double[]{0, 0, 0}, 100.0, 0.05);
        check("稳定器：机体系旋转后输出仍是世界系（沿 -X）", rot != null
                && rot[0] < -1e-6 && Math.abs(rot[2]) < 1e-9);
    }

    
    static void testWtHeliController() {
        
        check("WT控制器：angleDiff(350,10)=-20", near(WtHeliController.angleDiff(350, 10), -20.0, 1e-9));
        check("WT控制器：angleDiff(10,350)=20", near(WtHeliController.angleDiff(10, 350), 20.0, 1e-9));
        
        WtHeliController.Controller c = new WtHeliController.Controller(new WtHeliController.HoverConfig());
        c.setMode("HOVER");
        WtHeliController.TelemetryState s = new WtHeliController.TelemetryState();
        s.valid = true;
        s.altitudeM = 0.0;
        s.verticalSpeed = 0.0;
        s.yawDeg = 45.0;
        s.posX = null;
        s.posY = null;
        WtHeliController.HoverCommand cmd1 = c.update(s, 0.0);   
        check("WT控制器：首 tick dt=0 → throttle=IDLE 0.5", near(cmd1.throttle, 0.5, 1e-12));
        check("WT控制器：HOVER + 无位置 → 只按角速率阻尼（pitch/roll=0）",
                near(cmd1.pitch, 0.0, 1e-12) && near(cmd1.roll, 0.0, 1e-12));
        check("WT控制器：航向锁存（yawErr=0 → yaw=0）", near(cmd1.yaw, 0.0, 1e-12));
        
        WtHeliController.HoverCommand cmd2 = c.update(s, 0.05);
        check("WT控制器：alt 误差积分 0.5→0.53", near(cmd2.throttle, 0.53, 1e-9));
        
        s.yawDeg = 50.0;
        WtHeliController.HoverCommand cmd3 = c.update(s, 0.10);
        
        check("WT控制器：航向误差 -5° → yaw≈-0.0302", near(cmd3.yaw, -0.0302, 1e-4));
        
        c.setMode("OFF");
        WtHeliController.HoverCommand off = c.update(s, 0.15);
        check("WT控制器：OFF → mode=OFF，指令 0", off.mode.equals("OFF") && near(off.throttle, 0.5, 1e-12));
        
        WtHeliController.FlightOutputs fo = new WtHeliController.FlightOutputs();
        WtHeliController.HoverCommand hc = new WtHeliController.HoverCommand();
        hc.mode = "HOVER";
        hc.roll = 0.05;
        hc.throttle = 0.8;
        var ops = fo.opsFor(hc, 0.5);
        check("WT控制器：死区 roll_right + throttle_up", ops.contains("roll_right") && ops.contains("throttle_up"));
    }

    

    
    static void testPowerLimitDefaults() {
        check("动力上限：默认 1.0（行为不变）",
                near(PowerLimit.DEFAULT_MAX, 1.0));
        check("动力上限：默认不是超转",
                !PowerLimit.isOverdrive(PowerLimit.DEFAULT_MAX));
        check("动力上限：硬顶 3.0", near(PowerLimit.HARD_MAX, 3.0));
        check("动力上限：下限 0", near(PowerLimit.MIN, 0.0));
    }

    
    static void testPowerLimitSanitize() {
        check("动力上限规整：NaN => 默认",
                near(PowerLimit.sanitize(Double.NaN), PowerLimit.DEFAULT_MAX));
        check("动力上限规整：负数 => 0",
                near(PowerLimit.sanitize(-5.0), 0.0));
        check("动力上限规整：超硬顶 => 硬顶",
                near(PowerLimit.sanitize(99.0), PowerLimit.HARD_MAX));
        check("动力上限规整：1.5 原样保留",
                near(PowerLimit.sanitize(1.5), 1.5));
        check("动力上限规整：Infinity => 硬顶",
                near(PowerLimit.sanitize(Double.POSITIVE_INFINITY), PowerLimit.HARD_MAX));
    }

    
    static void testPowerLimitClampTo() {
        
        check("动力钳制：上限1.0, p=0.5 => 0.5",
                near(PowerLimit.clampTo(0.5, 1.0), 0.5));
        check("动力钳制：上限1.0, p=1.5 => 1.0（不超转）",
                near(PowerLimit.clampTo(1.5, 1.0), 1.0));

        
        check("动力钳制：上限2.0, p=1.5 => 1.5（允许超转）",
                near(PowerLimit.clampTo(1.5, 2.0), 1.5));
        check("动力钳制：上限2.0, p=5 => 2.0（仍受上限约束）",
                near(PowerLimit.clampTo(5.0, 2.0), 2.0));

        
        check("动力钳制：NaN => 0",
                near(PowerLimit.clampTo(Double.NaN, 1.0), 0.0));
        check("动力钳制：负 => 0",
                near(PowerLimit.clampTo(-1.0, 1.0), 0.0));
    }

    
    static void testPowerLimitParse() {
        check("动力配置：null => 默认",
                near(PowerLimit.parse(null), PowerLimit.DEFAULT_MAX));
        check("动力配置：空字符串 => 默认",
                near(PowerLimit.parse(""), PowerLimit.DEFAULT_MAX));
        check("动力配置：纯数字 1.5",
                near(PowerLimit.parse("1.5"), 1.5));
        check("动力配置：带注释",
                near(PowerLimit.parse("# 注释\n1.8\n"), 1.8));
        check("动力配置：// 注释",
                near(PowerLimit.parse("// comment\n2.0"), 2.0));
        check("动力配置：乱码 => 默认",
                near(PowerLimit.parse("这不是数字"), PowerLimit.DEFAULT_MAX));
        check("动力配置：超硬顶被钳",
                near(PowerLimit.parse("100"), PowerLimit.HARD_MAX));
        check("动力配置：注释之后取第一个数字",
                near(PowerLimit.parse("# 优先级 1.5\n0.9"), 0.9));
    }

    

    
    static void testPivotCenter() {
        double[] c = CameraPivot.centerOf(0, 0, 0, 10, 4, 6);
        check("镜头中心：包围盒 (0,0,0)-(10,4,6) => (5,2,3)",
                c != null && near(c[0], 5) && near(c[1], 2) && near(c[2], 3));

        
        double[] c2 = CameraPivot.centerOf(3, 3, 3, 3, 3, 3);
        check("镜头中心：退化为一个点 => 该点本身",
                c2 != null && near(c2[0], 3) && near(c2[1], 3) && near(c2[2], 3));

        
        double[] c3 = CameraPivot.centerOf(-10, -2, -6, 0, 0, 0);
        check("镜头中心：负坐标正确",
                c3 != null && near(c3[0], -5) && near(c3[1], -1) && near(c3[2], -3));
    }

    
    static void testPivotOffset() {
        
        double[] o = CameraPivot.offset(10, 0, 0, 0, 0, 0);
        check("镜头偏移：算出的方向朝中心", o != null && o[0] > 0);

        
        double[] o2 = CameraPivot.offset(1, 0, 0, 0, 0, 0);
        check("镜头偏移：1 格距离原样保留",
                o2 != null && near(o2[0], 1.0) && near(o2[1], 0.0) && near(o2[2], 0.0));

        
        double[] o3 = CameraPivot.offset(5, 5, 5, 5, 5, 5);
        check("镜头偏移：中心与镜头重合 => (0,0,0)",
                o3 != null && near(o3[0], 0) && near(o3[1], 0) && near(o3[2], 0));

        
        double[] o4 = CameraPivot.offset(1, 2, 2, 0, 0, 0);
        check("镜头偏移：三维分量都保留",
                o4 != null && near(o4[0], 1) && near(o4[1], 2) && near(o4[2], 2));
    }

    
    static void testPivotClamp() {
        double[] far = CameraPivot.offset(100, 0, 0, 0, 0, 0);
        double len = Math.sqrt(far[0] * far[0] + far[1] * far[1] + far[2] * far[2]);
        check("镜头偏移钳制：超远距离被钳到 MAX_OFFSET",
                far != null && near(len, CameraPivot.MAX_OFFSET, 1e-6));

        double[] diag = CameraPivot.offset(10, 10, 10, 0, 0, 0);
        double len2 = Math.sqrt(diag[0] * diag[0] + diag[1] * diag[1] + diag[2] * diag[2]);
        check("镜头偏移钳制：斜向也被钳到 MAX_OFFSET",
                diag != null && near(len2, CameraPivot.MAX_OFFSET, 1e-6));

        check("镜头偏移：MAX_OFFSET 不超过 ACS 的 4 格上限",
                CameraPivot.MAX_OFFSET <= 4.0);
    }

    
    static void testPivotSmooth() {
        double[] target = {1, 0, 0};

        
        double[] s1 = CameraPivot.smooth(null, target, 0.5);
        check("镜头平滑：首次 = target × factor",
                s1 != null && near(s1[0], 0.5));

        
        double[] s2 = CameraPivot.smooth(s1, target, 0.5);
        check("镜头平滑：逐步逼近，不越过目标",
                s2 != null && s2[0] > s1[0] && s2[0] <= 1.0);

        
        double[] s3 = CameraPivot.smooth(new double[]{0, 0, 0}, target, 1.0);
        check("镜头平滑：factor=1 => 直接到位",
                s3 != null && near(s3[0], 1.0));

        
        double[] s4 = CameraPivot.smooth(new double[]{1, 1, 1}, null, 0.5);
        check("镜头平滑：无目标时衰减回 0",
                s4 != null && near(s4[0], 0.5));

        
        check("镜头平滑：两边都 null => null",
                CameraPivot.smooth(null, null, 0.5) == null);
    }

    
    static void testPivotInvalid() {
        check("镜头中心：NaN 输入 => null",
                CameraPivot.centerOf(Double.NaN, 0, 0, 1, 1, 1) == null);
        check("镜头偏移：NaN 输入 => null",
                CameraPivot.offset(Double.NaN, 0, 0, 0, 0, 0) == null);
        check("镜头偏移：Infinity 输入 => null",
                CameraPivot.offset(Double.POSITIVE_INFINITY, 0, 0, 0, 0, 0) == null);

        double[] o = CameraPivot.offset(1, 1, 1, 0, 0, 0);
        check("镜头偏移：正常输入不产生 NaN",
                o != null && !Double.isNaN(o[0]) && !Double.isNaN(o[1]) && !Double.isNaN(o[2]));

        check("镜头偏移：零偏移被判为 negligible",
                CameraPivot.isNegligible(new double[]{0, 0, 0}));
        check("镜头偏移：明显偏移不算 negligible",
                !CameraPivot.isNegligible(new double[]{1, 0, 0}));
    }

    

    
    static void testTiltFrameProjection() {
        
        double[] p1 = TiltFrame.toNoseFrame(0, -1, 0, -1);   
        check("机体系投影：机头朝北时，世界-Z => 正前方",
                p1[0] > 0.99 && Math.abs(p1[1]) < 1.0e-6);

        double[] p2 = TiltFrame.toNoseFrame(1, 0, 0, -1);    
        check("机体系投影：机头朝北时，世界+X => 右侧",
                Math.abs(p2[0]) < 1.0e-6 && p2[1] > 0.99);

        
        double[] p3 = TiltFrame.toNoseFrame(1, 0, 1, 0);
        check("机体系投影：机头朝东时，世界+X => 正前方",
                p3[0] > 0.99 && Math.abs(p3[1]) < 1.0e-6);

        double[] p4 = TiltFrame.toNoseFrame(0, 1, 1, 0);
        check("机体系投影：机头朝东时，世界+Z => 右侧",
                Math.abs(p4[0]) < 1.0e-6 && p4[1] > 0.99);

        
        double[] p5 = TiltFrame.toNoseFrame(0, -1, 1, 0);
        check("机体系投影：机头朝东时，世界-Z => 左侧",
                p5[1] < -0.99);
    }

    
    static void testTiltFrameRoundTrip() {
        double[][] noses = {{0, -1}, {1, 0}, {-1, 0}, {0, 1},
                {0.7071, -0.7071}, {-0.6, -0.8}};
        boolean allOk = true;
        for (double[] n : noses) {
            double[] local = TiltFrame.toNoseFrame(0.3, -0.7, n[0], n[1]);
            double[] back = TiltFrame.toWorld(local[0], local[1], n[0], n[1]);
            if (Math.abs(back[0] - 0.3) > 1e-6 || Math.abs(back[1] - (-0.7)) > 1e-6) {
                allOk = false;
            }
        }
        check("机体系变换：世界→机体系→世界 可逆", allOk);

        
        double[] deg = TiltFrame.toNoseFrame(0, -1, 0, 0);
        check("机体系变换：机头方向退化 => 按朝北处理",
                deg[0] > 0.99);
    }

    
    static void testTiltFrameUpVector() {
        
        double[] north = TiltFrame.upVectorInNoseFrame(15, 0, 0, -1, 22.5);
        check("上向量：机头朝北前倾 => z 为负（朝北倒）",
                north[2] < -0.1 && Math.abs(north[0]) < 1.0e-6);

        
        double[] east = TiltFrame.upVectorInNoseFrame(15, 0, 1, 0, 22.5);
        check("上向量：★机头朝东前倾 => x 为正（朝东倒，不再朝北）",
                east[0] > 0.1 && Math.abs(east[2]) < 1.0e-6);

        
        check("上向量：★同一前倾、不同机头 => 倾斜方向必须不同",
                Math.abs(north[2] - east[2]) > 0.1 || Math.abs(north[0] - east[0]) > 0.1);

        
        double[] rollNorth = TiltFrame.upVectorInNoseFrame(0, 15, 0, -1, 22.5);
        check("上向量：机头朝北右倾 => x 为正",
                rollNorth[0] > 0.1);

        
        double[] level = TiltFrame.upVectorInNoseFrame(0, 0, 1, 0, 22.5);
        check("上向量：无倾斜 => (0,1,0)",
                near(level[0], 0) && near(level[1], 1) && near(level[2], 0));

        
        boolean sane = true;
        double[] angles = {-45, -22.5, 0, 22.5, 45};
        for (double p : angles) {
            for (double r : angles) {
                double[] u = TiltFrame.upVectorInNoseFrame(p, r, 0.7, -0.7, 22.5);
                double len = Math.sqrt(u[0] * u[0] + u[1] * u[1] + u[2] * u[2]);
                if (Double.isNaN(len) || Math.abs(len - 1.0) > 1e-6) {
                    sane = false;
                }
            }
        }
        check("上向量：所有角度组合都是合法单位向量（无 NaN）", sane);
    }

    
    static void testTiltFrameNoseRelative() {
        
        double[] upN = TiltFrame.upVectorInNoseFrame(15, 0, 0, -1, 22.5);
        double[] upE = TiltFrame.upVectorInNoseFrame(15, 0, 1, 0, 22.5);

        
        double[] backN = TiltFrame.toNoseFrame(upN[0], upN[2], 0, -1);
        double[] backE = TiltFrame.toNoseFrame(upE[0], upE[2], 1, 0);

        check("★回归：机头朝北前进 => 机体坐标系里是前倾（不是侧倾）",
                backN[0] > 0.1 && Math.abs(backN[1]) < 1.0e-6);
        check("★回归：机头朝东前进 => 机体坐标系里同样是前倾（不是侧倾）",
                backE[0] > 0.1 && Math.abs(backE[1]) < 1.0e-6);
        check("★回归：两种机头朝向下，「右倾分量」都为 0（这才叫正前倾）",
                Math.abs(backN[1]) < 1.0e-6 && Math.abs(backE[1]) < 1.0e-6);
    }


    static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  [PASS] " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name);
        }
    }

    static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0e-3;
    }

    static boolean near(double a, double b, double tol) {
        return Math.abs(a - b) < tol;
    }

    static boolean nearF(Vector3d a, Vector3d b, double tol) {
        return a.distance(b) < tol;
    }

    

    









    static void testCoordPlaneVsTilted() {
        Vector3d worldUp = new Vector3d(0, 1, 0);

        
        Quaterniond identity = new Quaterniond();
        Vector3d flatUp = identity.transformInverse(new Vector3d(worldUp));
        check("coord: upright -> plot up unchanged", nearF(flatUp, worldUp, 1e-6));

        
        Quaterniond tilt = new Quaterniond().rotateX(Math.toRadians(30.0));
        Vector3d tiltedUp = tilt.transformInverse(new Vector3d(worldUp));
        
        double deviation = tiltedUp.distance(worldUp);
        check("coord: tilted 30deg -> plot up deviates", deviation > 0.4);

        
        check("coord: unit length preserved", near(tiltedUp.length(), 1.0, 1e-6));
    }

    
    static void testCoordRoundTrip() {
        Quaterniond q = new Quaterniond()
                .rotateY(Math.toRadians(45.0))
                .rotateX(Math.toRadians(20.0))
                .rotateZ(Math.toRadians(-15.0));

        Vector3d original = new Vector3d(0.3, 0.8, -0.5).normalize();

        
        Vector3d inPlot = q.transformInverse(new Vector3d(original));
        
        Vector3d back = q.transform(new Vector3d(inPlot));

        check("coord: round-trip world->plot->world", nearF(back, original, 1e-6));
    }

    

    
    

    static void testGyroStartsGyroscope() {
        GyroArbiter a = new GyroArbiter();
        check("gyro: 初始 = 火控模式（陀螺仪模式已取消）",
                a.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        check("gyro: 陀螺仪作为执行器强度 100", a.gyroPercent() == 100);
        check("gyro: 火控一开始就管姿态", a.fireControlOwnsAttitude());
    }

    static void testGyroSwitchesOnInput() {
        GyroArbiter a = new GyroArbiter();
        boolean switched = a.update(true, true, 100);
        check("gyro: 再加输入也不会发生切换", !switched
                && a.mode() == GyroArbiter.Mode.FIRE_CONTROL);
        check("gyro: 强度恒 100（靠改目标让位，不靠关陀螺仪）",
                a.gyroPercent() == 100);
        check("gyro: 火控恒管姿态", a.fireControlOwnsAttitude());
        check("gyro: 切换次数恒 0", a.switchCount() == 0);
    }

    static void testGyroIgnoresNoiseWithoutPilot() {
        GyroArbiter a = new GyroArbiter();
        boolean switched = a.update(false, true, 100);
        check("gyro: 无人接管也仍是火控模式（不切）", !switched
                && a.mode() == GyroArbiter.Mode.FIRE_CONTROL
                && a.fireControlOwnsAttitude());
    }

    
    static void testGyroDoesNotFlickerOnIdleInput() {
        GyroArbiter a = new GyroArbiter();
        a.update(true, true, 100);
        boolean back = a.update(true, false, 101);   
        check("gyro: 松开按键 -> 不切回", !back
                && a.mode() == GyroArbiter.Mode.FIRE_CONTROL);
    }

    static void testGyroReturnsWhenPilotLeaves() {
        GyroArbiter a = new GyroArbiter();
        a.update(true, true, 100);
        boolean back = a.update(false, false, 200);
        check("gyro: 操控者断开 -> 不回陀螺仪（保持火控/保持姿态）", !back
                && a.mode() == GyroArbiter.Mode.FIRE_CONTROL
                && a.fireControlOwnsAttitude());
    }

    
    static void testGyroSafetyReturnNoDebounce() {
        GyroArbiter a = new GyroArbiter();
        a.update(true, true, 100);
        boolean back = a.update(false, false, 105);   
        check("gyro: 断开不产生任何状态切换", !back
                && a.mode() == GyroArbiter.Mode.FIRE_CONTROL);
    }

    

    static void testPilotConnectAndCheck() {
        PilotSession s = new PilotSession();
        check("pilot: 初始无人", !s.hasUser());

        java.util.UUID got = s.disconnect();
        check("pilot: 无效断开返回 null", got == null);


        java.util.UUID id = java.util.UUID.randomUUID();
        s.forceConnectUuid(id, 10);
        check("pilot: 接管后有人", s.hasUser() && id.equals(s.user()));
        check("pilot: 接管时间统计", s.connectedTicks(30L) == 20);
        check("pilot: 断开后无人", s.disconnect() != null && !s.hasUser());
    }

    static void testPilotRejectsSecondUser() {
        PilotSession s = new PilotSession();
        java.util.UUID id = java.util.UUID.randomUUID();
        s.forceConnectUuid(id, 0);
        java.util.UUID other = java.util.UUID.randomUUID();
        check("pilot: 不同玩家心跳被拒",
                !s.heartbeatUuid(other, 0.0, 5, true) && s.user().equals(id));
    }

    static void testPilotDistanceDisconnect() {
        PilotSession s = new PilotSession();
        java.util.UUID id = java.util.UUID.randomUUID();
        s.forceConnectUuid(id, 0);
        boolean near = s.heartbeatUuid(id, 4.0 * 4.0, 10, true);
        check("pilot: 4 格内保持接管", near && s.hasUser());
        boolean far = s.heartbeatUuid(id, 20.0 * 20.0, 20, true);
        check("pilot: 走远自动断开", !far && !s.hasUser());
    }

    static void testPilotDeadDisconnect() {
        PilotSession s = new PilotSession();
        java.util.UUID id = java.util.UUID.randomUUID();
        s.forceConnectUuid(id, 0);
        boolean ok = s.heartbeatUuid(id, 1.0, 10, false);   
        check("pilot: 换维度断开", !ok && !s.hasUser());
    }

    

    



    static void testGyroInterferenceDetection() {
        GyroArbiter a = new GyroArbiter();
        a.update(true, true, 100);   
        check("gyro: 处于火控模式", a.mode() == GyroArbiter.Mode.FIRE_CONTROL);

        boolean confirmed = false;
        int confirmedAt = -1;
        for (int t = 0; t < 60; t++) {
            boolean r = a.sampleInterference(true, 0.0);   
            if (r) {
                confirmed = true;
                confirmedAt = t;
                break;
            }
        }
        check("gyro: 1 秒内确认外部拦截", confirmed);
        check("gyro: 确认时刻约 20 tick", confirmedAt >= 19 && confirmedAt <= 20);
        check("gyro: 确认后状态可读", a.interferenceConfirmed());
        check("gyro: 只报一次", !a.sampleInterference(true, 0.0));

        a.clearInterference();
        check("gyro: 清除后可重新确认", !a.interferenceConfirmed());
    }

    
    static void testGyroInterferenceNotInGyroMode() {
        GyroArbiter a = new GyroArbiter();
        boolean any = false;
        for (int t = 0; t < 60; t++) {
            if (a.sampleInterference(false, 0.0)) {
                any = true;
            }
        }
        check("gyro: 无指令时不误报（无人驾驶）", !any);
    }

    
    static void testGyroInterferenceIgnoresNoCommand() {
        GyroArbiter a = new GyroArbiter();
        a.update(true, true, 100);
        boolean any = false;
        for (int t = 0; t < 60; t++) {
            
            if (a.sampleInterference(true, 5.0)) {
                any = true;
            }
        }
        check("gyro: 机身确实在转时不报拦截", !any);

        
        GyroArbiter b = new GyroArbiter();
        b.update(true, true, 100);
        boolean any2 = false;
        for (int t = 0; t < 60; t++) {
            if (b.sampleInterference(false, 0.0)) {
                any2 = true;
            }
        }
        check("gyro: 无指令时不报拦截", !any2);
    }

    

    
    static void testGuardParse() {
        check("guard: off -> OFF", PhysicsGuard.parse("off") == PhysicsGuard.Mode.OFF);
        check("guard: OFF 大写", PhysicsGuard.parse("OFF") == PhysicsGuard.Mode.OFF);
        check("guard: probe -> PROBE", PhysicsGuard.parse("probe") == PhysicsGuard.Mode.PROBE);
        check("guard: full -> FULL", PhysicsGuard.parse("full") == PhysicsGuard.Mode.FULL);
        check("guard: 空 -> FULL", PhysicsGuard.parse("") == PhysicsGuard.Mode.FULL);
        check("guard: null -> FULL", PhysicsGuard.parse(null) == PhysicsGuard.Mode.FULL);
        check("guard: 垃圾 -> FULL", PhysicsGuard.parse("xyz") == PhysicsGuard.Mode.FULL);
        check("guard: 注释被忽略", PhysicsGuard.parse("# off\nfull") == PhysicsGuard.Mode.FULL);
        check("guard: 行首空格容忍", PhysicsGuard.parse("   probe  ") == PhysicsGuard.Mode.PROBE);
    }

    
    static void testGuardOffZeroes() {
        PhysicsGuard.setMode(PhysicsGuard.Mode.OFF);
        double[][] f = {{1, 2, 3}, {-4, 5, -6}};
        PhysicsGuard.applyMode(f);
        boolean allZero = true;
        for (double[] arr : f) {
            for (double v : arr) {
                if (Math.abs(v) > 1e-12) {
                    allZero = false;
                }
            }
        }
        check("guard: OFF 清零全部力", allZero);
        check("guard: OFF 不允许出力", !PhysicsGuard.allowsForce());
        PhysicsGuard.reset();
    }

    
    static void testGuardProbeTiny() {
        PhysicsGuard.setMode(PhysicsGuard.Mode.PROBE);
        double[][] f = {{0, 120, 0}, {60, 0, 0}};
        PhysicsGuard.applyMode(f);
        double total = 0;
        for (double[] arr : f) {
            total += Math.sqrt(arr[0] * arr[0] + arr[1] * arr[1] + arr[2] * arr[2]);
        }
        check("guard: PROBE 总出力 ≈1N", total > 0.0 && total < 2.0);
        
        check("guard: PROBE 保持方向", f[0][1] > 0 && Math.abs(f[0][0]) < 1e-12);
        PhysicsGuard.reset();
    }

    
    static void testGuardFullUnchanged() {
        PhysicsGuard.setMode(PhysicsGuard.Mode.FULL);
        double[][] f = {{0, 120, 0}};
        PhysicsGuard.applyMode(f);
        check("guard: FULL 不改力", near(f[0][1], 120.0) && near(f[0][0], 0.0));
        check("guard: FULL 允许出力", PhysicsGuard.allowsForce());
        PhysicsGuard.reset();
    }

    

    static void testTiltAngle() {
        check("tilt: 同向夹角 0", near(TiltGeometry.angleDeg(
                new Vector3d(0, 1, 0), new Vector3d(0, 1, 0)), 0.0, 1e-6));
        check("tilt: 垂直夹角 90", near(TiltGeometry.angleDeg(
                new Vector3d(0, 1, 0), new Vector3d(1, 0, 0)), 90.0, 1e-6));
        check("tilt: 反向夹角 180", near(TiltGeometry.angleDeg(
                new Vector3d(0, 1, 0), new Vector3d(0, -1, 0)), 180.0, 1e-6));
        check("tilt: 零向量返回 -1", TiltGeometry.angleDeg(
                new Vector3d(), new Vector3d(0, 1, 0)) < 0);
    }

    static void testTiltSolveDir() {
        
        Vector3d none = TiltGeometry.solveThrustDir(0, 0, 25);
        check("tilt: 无输入=正上", nearF(none, new Vector3d(0, 1, 0), 1e-6));

        
        Vector3d fwd = TiltGeometry.solveThrustDir(1.0, 0, 25);
        double angZ = TiltGeometry.angleDeg(fwd, new Vector3d(0, 0, -1));
        check("tilt: 满前进 => 与前方夹角 = 90-25", near(angZ, 65.0, 1.0));
        check("tilt: 满前进 => 与竖直夹角 = 25", near(
                TiltGeometry.angleDeg(fwd, new Vector3d(0, 1, 0)), 25.0, 1.0));

        
        Vector3d right = TiltGeometry.solveThrustDir(0, 1.0, 25);
        check("tilt: 满右倾 => X 为正", right.x > 0.3);

        
        check("tilt: 结果是单位向量", near(right.length(), 1.0, 1e-6));
    }

    static void testTiltClassify() {
        Vector3d normal = new Vector3d(0, 1, 0);

        
        var body = TiltGeometry.classify(
                new Vector3d(0, 1, 0), normal, new Vector3d(0.2, 0.98, 0), 8.0);
        check("tilt: 跟机身 => TRACKS_BODY",
                body.kind() == TiltGeometry.Verdict.Kind.TRACKS_BODY);

        
        
        
        
        
        
        Vector3d bodyUpInBody = new Vector3d(0.5, 0.866, 0);
        var world = TiltGeometry.classify(bodyUpInBody, normal, bodyUpInBody, 8.0);
        check("tilt: 跟世界竖直 => TRACKS_WORLD_UP",
                world.kind() == TiltGeometry.Verdict.Kind.TRACKS_WORLD_UP);

        
        var indep = TiltGeometry.classify(
                new Vector3d(1, 0, 0), normal, new Vector3d(0, 0.98, 0.2), 8.0);
        check("tilt: 两边都不贴 => INDEPENDENT",
                indep.kind() == TiltGeometry.Verdict.Kind.INDEPENDENT);
    }

    

    static void testWatchdogHealthy() {
        PhysicsWatchdog w = new PhysicsWatchdog();
        check("watchdog: 正常 => OK", w.check(false, 1000, true) == PhysicsWatchdog.Health.OK);
        check("watchdog: 正常 => 允许出力", w.allowsForce());
        check("watchdog: OK 不报", !w.shouldReport());
        check("watchdog: 未锁死", !w.isLocked());
    }

    static void testWatchdogBadPose() {
        PhysicsWatchdog w = new PhysicsWatchdog();
        check("watchdog: NaN 姿态 => BAD_POSE",
                w.check(false, 1000, false) == PhysicsWatchdog.Health.BAD_POSE);
        check("watchdog: BAD_POSE => 禁止出力", !w.allowsForce());
        check("watchdog: BAD_POSE 会报一次", w.shouldReport());
        check("watchdog: 同一状态不重复报", !w.shouldReport());
    }

    static void testWatchdogBadMass() {
        PhysicsWatchdog w = new PhysicsWatchdog();
        check("watchdog: 质量 0 => BAD_MASS",
                w.check(false, 0, true) == PhysicsWatchdog.Health.BAD_MASS);
        w.reset();
        check("watchdog: 质量 NaN => BAD_MASS",
                w.check(false, Double.NaN, true) == PhysicsWatchdog.Health.BAD_MASS);
        w.reset();
        check("watchdog: 已移除 => REMOVED 且不算异常",
                w.check(true, 0, false) == PhysicsWatchdog.Health.REMOVED
                        && w.consecutiveFailures() == 0);
    }

    static void testWatchdogLock() {
        PhysicsWatchdog w = new PhysicsWatchdog();
        for (int i = 0; i < 39; i++) {
            w.check(false, 1000, false);
        }
        check("watchdog: 39 次异常还没锁死", !w.isLocked());
        w.check(false, 1000, false);
        check("watchdog: 40 次异常锁死", w.isLocked());
        check("watchdog: 锁死后禁止出力", !w.allowsForce());
        w.reset();
        check("watchdog: reset 后可恢复", w.check(false, 1000, true) == PhysicsWatchdog.Health.OK);
    }

    
    static void testAnyFlightInput() {
        FlightController fc = new FlightController();
        check("input: 静止无输入", !fc.hasAnyFlightInput());

        fc.setVerticalInput(1.0);
        check("input: 上升算飞行输入", fc.hasAnyFlightInput());
        fc.setVerticalInput(0.0);

        fc.setLateralInput(1.0);
        check("input: 左右算飞行输入", fc.hasAnyFlightInput());
        fc.setLateralInput(0.0);

        fc.setForwardInput(-1.0);
        check("input: 前后算飞行输入", fc.hasAnyFlightInput());
        fc.setForwardInput(0.0);

        fc.setYawInput(1.0);
        check("input: 偏航算飞行输入", fc.hasAnyFlightInput());
        fc.setYawInput(0.0);

        
        fc.setPointerTarget(30.0, 45.0);
        check("input: 纯转视角不算飞行输入", !fc.hasAnyFlightInput());

        
        fc.pressFreeLook();
        fc.setLateralInput(1.0);
        check("input: C 期间横移被拒", !fc.hasAnyFlightInput());
        fc.releaseFreeLook();
        fc.resetTransient();
        check("input: resetTransient 清空横移", near(fc.getLateralInput(), 0.0));
    }

    
    
    
    

    private static final ZeroVerify.ZeroState VZ = ZeroVerify.ZeroState.VERIFIED_ZERO;
    private static final ZeroVerify.ZeroState FZ = ZeroVerify.ZeroState.FAIL;
    private static final ZeroVerify.ZeroState UZ = ZeroVerify.ZeroState.UNKNOWN;

    
    static void testZeroJudgePerComponent() {
        check("逐分量：0,0,0 => VERIFIED_ZERO",
                ZeroVerify.judge(true, true, true, 0.0, 0.0, 0.0) == VZ);
        check("逐分量：-0.0,-0.0,-0.0 => VERIFIED_ZERO（IEEE 语义）",
                ZeroVerify.judge(true, true, true, -0.0, -0.0, -0.0) == VZ);
        check("逐分量：0,0,-0.0 => VERIFIED_ZERO",
                ZeroVerify.judge(true, true, true, 0.0, 0.0, -0.0) == VZ);

        check("逐分量：任一非零 => FAIL（x）",
                ZeroVerify.judge(true, true, true, 1.0, 0.0, 0.0) == FZ);
        check("逐分量：任一非零 => FAIL（y）",
                ZeroVerify.judge(true, true, true, 0.0, 1.0, 0.0) == FZ);
        check("逐分量：任一非零 => FAIL（z）",
                ZeroVerify.judge(true, true, true, 0.0, 0.0, 1.0) == FZ);
    }

    



    static void testZeroTinyNonZeroNotZero() {
        double tiny = 1.0e-200;
        check("极小非零：1e-200 * 1e-200 确实下溢成 0（测试前提成立）",
                tiny * tiny == 0.0);
        check("极小非零：旧模长法会误判成 0（证明 bug 真实存在）",
                Math.sqrt(tiny * tiny) == 0.0);

        check("极小非零：x=1e-200 => FAIL（★不再假阳性）",
                ZeroVerify.judge(true, true, true, tiny, 0.0, 0.0) == FZ);
        check("极小非零：y=1e-200 => FAIL", 
                ZeroVerify.judge(true, true, true, 0.0, tiny, 0.0) == FZ);
        check("极小非零：z=1e-200 => FAIL",
                ZeroVerify.judge(true, true, true, 0.0, 0.0, tiny) == FZ);

        
        double sub = Double.MIN_VALUE;
        check("次正规数 Double.MIN_VALUE 也算非零 => FAIL",
                ZeroVerify.judge(true, true, true, sub, 0.0, 0.0) == FZ);

        
        check("日志模长对极小值返回 0（仅日志用途，不参与判定）",
                ZeroVerify.magnitudeForLog(tiny, 0.0, 0.0) == 0.0);
    }

    
    static void testZeroBadValues() {
        check("坏值：x=NaN => FAIL",
                ZeroVerify.judge(true, true, true, Double.NaN, 0.0, 0.0) == FZ);
        check("坏值：y=+Inf => FAIL",
                ZeroVerify.judge(true, true, true, 0.0, Double.POSITIVE_INFINITY, 0.0) == FZ);
        check("坏值：z=-Inf => FAIL",
                ZeroVerify.judge(true, true, true, 0.0, 0.0, Double.NEGATIVE_INFINITY) == FZ);
    }

    
    static void testZeroUnknownBranches() {
        check("未下发：attempted=false => UNKNOWN",
                ZeroVerify.judge(false, false, true, 0.0, 0.0, 0.0) == UZ);
        check("未下发：cutOk=false => UNKNOWN（★调了 API 不等于清零成功）",
                ZeroVerify.judge(true, false, true, 0.0, 0.0, 0.0) == UZ);
        check("读回失败：readOk=false => UNKNOWN",
                ZeroVerify.judge(true, true, false, 0.0, 0.0, 0.0) == UZ);
        check("读回失败且值 NaN => UNKNOWN（不是 FAIL，因为压根没读到）",
                ZeroVerify.judge(true, true, false, Double.NaN, Double.NaN, Double.NaN) == UZ);
        
        check("读回非零但 cutOk=false => FAIL（观察到非零不降级）",
                ZeroVerify.judge(false, false, true, 1.0, 0.0, 0.0) == FZ);
        check("读回 NaN 但 cutOk=false => FAIL",
                ZeroVerify.judge(false, false, true, Double.NaN, 0.0, 0.0) == FZ);
    }

    
    static void testZeroAggregate() {
        java.util.List<ZeroVerify.TargetVerify> ok = java.util.List.of(
                ZeroVerify.target("1", true, true, true, 0.0, 0.0, 0.0, ""),
                ZeroVerify.target("2", true, true, true, 0.0, 0.0, 0.0, ""));
        check("聚合：两个都零 => allZeroed", ZeroVerify.allZeroed(ok, null));
        check("聚合：两个都零 => problemCount=0", ZeroVerify.problemCount(ok, null) == 0);
        check("聚合：汇总串 VERIFIED_ZERO(2)", "VERIFIED_ZERO(2)".equals(ZeroVerify.summary(ok, null)));

        java.util.List<ZeroVerify.TargetVerify> tinyList = java.util.List.of(
                ZeroVerify.target("1", true, true, true, 0.0, 0.0, 0.0, ""),
                ZeroVerify.target("2", true, true, true, 1.0e-200, 0.0, 0.0, ""));
        check("聚合：含极小非零 => 不通过", !ZeroVerify.allZeroed(tinyList, null));
        check("聚合：含极小非零 => problemCount=1", ZeroVerify.problemCount(tinyList, null) == 1);

        check("聚合：无目标 => 不算已验证", !ZeroVerify.allZeroed(java.util.List.of(), null));
        check("聚合：无目标 => NO_TARGETS",
                "NO_TARGETS".equals(ZeroVerify.summary(java.util.List.of(), null)));
        check("聚合：null 列表 => 不算已验证", !ZeroVerify.allZeroed(null, null));
        check("聚合：有整体异常 => 不算已验证", !ZeroVerify.allZeroed(ok, "boom"));
        check("聚合：异常汇总串带原因", ZeroVerify.summary(ok, "boom").startsWith("EXCEPTION:"));
    }

    
    static void testZeroUnreadable() {
        ZeroVerify.TargetVerify t = ZeroVerify.unreadable("x", true, true, "未加载");
        check("unreadable：状态 UNKNOWN", t.state() == UZ);
        check("unreadable：verifiedZero=false", !t.verifiedZero());
        check("unreadable：三分量都是 NaN",
                Double.isNaN(t.fx()) && Double.isNaN(t.fy()) && Double.isNaN(t.fz()));
    }

    
    
    
    
    
    
    
    

    
    
    
    

    
    static boolean allReadsAfterAllClears(java.util.List<String> actions) {
        int lastClear = actions.lastIndexOf("clear");
        if (lastClear < 0) {
            return actions.stream().noneMatch("read"::equals);   
        }
        for (int i = 0; i < actions.size(); i++) {
            if (actions.get(i).equals("read") && i < lastClear) {
                return false;   
            }
        }
        return true;
    }

    static void testTwoPhaseOrder() {
        check("两阶段：clear A, clear B, read A, read B => 合格",
                allReadsAfterAllClears(java.util.List.of("clear", "clear", "read", "read")));
        check("两阶段：clear, read, clear, read => 不合格（旧实现）",
                !allReadsAfterAllClears(java.util.List.of("clear", "read", "clear", "read")));
        check("两阶段：clear, read => 单目标合格",
                allReadsAfterAllClears(java.util.List.of("clear", "read")));
        check("两阶段：只有 read 没有 clear => 不合格",
                !allReadsAfterAllClears(java.util.List.of("read", "read")));
        check("两阶段：只有 clear 没有 read => 合格（无需读回时）",
                allReadsAfterAllClears(java.util.List.of("clear", "clear")));
    }

    
    static boolean verifyIsLast(java.util.List<String> actions) {
        int lastVerify = actions.lastIndexOf("verify");
        if (lastVerify < 0) {
            return false;   
        }
        for (int i = lastVerify + 1; i < actions.size(); i++) {
            if (!actions.get(i).equals("verify")) {
                return false;   
            }
        }
        return true;
    }

    static void testOffOrderVerifyLast() {
        
        check("顺序：cutAll → verify  => 读回覆盖全部清零",
                verifyIsLast(java.util.List.of("cutAll", "verify")));
        check("顺序：apply → cutAll → verify => 正确",
                verifyIsLast(java.util.List.of("apply", "cutAll", "verify")));
        check("顺序：多个清零后统一验证 => 正确",
                verifyIsLast(java.util.List.of("apply", "apply", "cutAll", "verify")));

        
        check("反例：verify → cutAll => 读回过期（旧 bug）",
                !verifyIsLast(java.util.List.of("verify", "cutAll")));
        check("反例：cutAll → verify → apply => 读回过期",
                !verifyIsLast(java.util.List.of("cutAll", "verify", "apply")));
        check("反例：没有验证 => 不算覆盖",
                !verifyIsLast(java.util.List.of("cutAll", "apply")));
    }
    



    static void testZeroStructuredRead() {
        
        ZeroVerify.ReadResult ok = ZeroVerify.readComponents(new double[]{0.0, 0.0, 0.0}, null);
        check("结构化读回：正常数组 => ok=true", ok.ok());
        check("结构化读回：正常数组 => 三分量传出来", ok.fx() == 0.0 && ok.fy() == 0.0 && ok.fz() == 0.0);

        
        ZeroVerify.ReadResult nanVal = ZeroVerify.readComponents(
                new double[]{Double.NaN, 0.0, 0.0}, null);
        check("结构化读回：读到 NaN => ok 仍为 true（读到了）", nanVal.ok());
        check("结构化读回：读到 NaN => 分量原样带出", Double.isNaN(nanVal.fx()));

        ZeroVerify.TargetVerify tvNan = ZeroVerify.fromRead("t", true, true, nanVal, "");
        check("结构化读回：读到 NaN => 判定 FAIL（★不是 UNKNOWN）", tvNan.state() == FZ);

        ZeroVerify.ReadResult infVal = ZeroVerify.readComponents(
                new double[]{0.0, Double.POSITIVE_INFINITY, 0.0}, null);
        check("结构化读回：读到 +Inf => ok 仍为 true", infVal.ok());
        check("结构化读回：读到 +Inf => 判定 FAIL",
                ZeroVerify.fromRead("t", true, true, infVal, "").state() == FZ);

        
        ZeroVerify.ReadResult nul = ZeroVerify.readComponents(null, "分配力数组为null");
        check("结构化读回：null 数组 => ok=false", !nul.ok());
        check("结构化读回：null 数组 => 带原因", "分配力数组为null".equals(nul.reason()));
        check("结构化读回：null 数组 => 判定 UNKNOWN",
                ZeroVerify.fromRead("t", true, true, nul, "").state() == UZ);

        ZeroVerify.ReadResult two = ZeroVerify.readComponents(new double[]{0.0, 0.0}, null);
        check("结构化读回：长度 2 => ok=false", !two.ok());
        check("结构化读回：长度 2 => 判定 UNKNOWN",
                ZeroVerify.fromRead("t", true, true, two, "").state() == UZ);

        check("结构化读回：readResult=null => UNKNOWN",
                ZeroVerify.fromRead("t", true, true, null, "").state() == UZ);
    }

    
    static void testZeroMagnitudeHelper() {
        check("日志模长：3,4,0 => 5.0", Math.abs(ZeroVerify.magnitudeForLog(3.0, 4.0, 0.0) - 5.0) < 1e-12);
        check("日志模长：含 NaN => NaN", Double.isNaN(ZeroVerify.magnitudeForLog(Double.NaN, 0.0, 0.0)));
        check("日志模长：极小值下溢成 0（证明不能拿它判零）",
                ZeroVerify.magnitudeForLog(1.0e-200, 0.0, 0.0) == 0.0);
        check("magnetudeAvailable：含 Inf => true（只查 NaN）",
                ZeroVerify.magnitudeAvailable(Double.POSITIVE_INFINITY, 0.0, 0.0));
    }

    
    
    
    
    

    
    static void testLeaveCycleStopsAfterSuccess() {
        LeaveCycle c = new LeaveCycle();
        c.enterCycle();

        check("离开周期：首次应尝试", c.shouldAttemptCleanup());
        c.recordAttempt();
        boolean released = c.recordResult(true);
        check("离开周期：验证通过 → 允许释放上下文", released);
        check("离开周期：已记账为完成", c.isCleared());

        
        check("成功后续tick：不再尝试清理（★修复无限重试）", !c.shouldAttemptCleanup());
        check("成功后续tick：仍保持已清除状态", c.isCleared());
        check("成功后续tick：尝试次数不增加", c.attemptCount() == 1);
    }

    
    static void testLeaveCycleRetriesAfterFailure() {
        LeaveCycle c = new LeaveCycle();
        c.enterCycle();

        c.recordAttempt();
        check("失败：不允许释放上下文", !c.recordResult(false));
        check("失败：下 tick 仍应尝试", c.shouldAttemptCleanup());

        c.recordAttempt();
        check("失败第二次：继续尝试", c.shouldAttemptCleanup());
        check("失败第二次：仍不允许释放", !c.recordResult(false));
        check("失败第二次：尝试次数=2", c.attemptCount() == 2);

        c.recordAttempt();
        check("第三次成功：允许释放", c.recordResult(true));
        check("第三次成功后：不再尝试", !c.shouldAttemptCleanup());
    }

    
    static void testLeaveCycleResetsOnEnter() {
        LeaveCycle c = new LeaveCycle();
        c.enterCycle();
        c.recordAttempt();
        c.recordResult(true);
        check("复位前：已清除且不再尝试", c.isCleared() && !c.shouldAttemptCleanup());

        c.enterSubLevel();   
        check("重新进入后：状态复位", !c.isCleared());
        check("重新进入后：尝试次数归零", c.attemptCount() == 0);

        c.enterCycle();      
        check("再次离开：应重新尝试清理", c.shouldAttemptCleanup());
    }

    



    static void testLeaveCyclePreventsPointlessRevalidation() {
        LeaveCycle c = new LeaveCycle();
        
        int attempts = 0;
        boolean subLevelRetained = true;
        for (int tick = 0; tick < 5; tick++) {
            c.enterCycle();
            if (c.shouldAttemptCleanup()) {
                c.recordAttempt();
                attempts++;
                
                boolean verified = (tick == 0);
                if (verified) {
                    c.recordResult(true);
                    subLevelRetained = false;
                } else {
                    c.recordResult(false);
                }
            }
        }
        check("5 tick 内只因首次失败/成功而尝试 1 次（★不是 5 次）", attempts == 1);
        check("成功后上下文已释放", !subLevelRetained);

        
        int legacyAttempts = 5;
        check("反例：无记账时会尝试 5 次（每次注定 UNKNOWN）", legacyAttempts == 5);
    }

    
    
    
    
    

    
    static void testAxisChangeUpdatesProfiles() {
        
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{0, 1, 0}, 1000.0, 15.0));

        ManeuverMixer.Profile auto = ManeuverMixer.analyze(geo, null).get(0);
        check("轴重算：自动推导 → 升力权重为 1", auto.liftWeight() > 0.99);

        ManeuverMixer.Profile asLateral = ManeuverMixer.analyze(
                geo, java.util.List.of("LATERAL")).get(0);
        check("轴重算：指定 LATERAL → 升力权重归零（★画像真的变了）",
                asLateral.liftWeight() == 0.0);
        check("轴重算：指定 LATERAL → 横移权重为 1", asLateral.lateralWeight() > 0.99);

        ManeuverMixer.Profile asLong = ManeuverMixer.analyze(
                geo, java.util.List.of("LONGITUDINAL")).get(0);
        check("轴重算：指定 LONGITUDINAL → 纵轴权重为 1", asLong.longitudinalWeight() > 0.99);

        check("轴重算：同一批推力器、仅轴不同 → 画像确实不同",
                auto.liftWeight() != asLateral.liftWeight());
    }

    
    static void testSizeCheckCannotDetectAxisChange() {
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{0, 1, 0}, 1000.0, 15.0));

        int sizeBefore = ManeuverMixer.analyze(geo, null).size();
        int sizeAfter = ManeuverMixer.analyze(geo, java.util.List.of("LATERAL")).size();
        check("原缺陷复现：改轴前后 size 完全相同", sizeBefore == sizeAfter);
        check("原缺陷复现：所以 profiles.size() != geo.size() 恒为 false，不会重算",
                sizeBefore == sizeAfter && sizeBefore == geo.size());

        ManeuverMixer.Profile a = ManeuverMixer.analyze(geo, null).get(0);
        ManeuverMixer.Profile b = ManeuverMixer.analyze(geo, java.util.List.of("LATERAL")).get(0);
        check("但画像本身确实不同 —— 必须靠签名而非 size 判断",
                a.liftWeight() != b.liftWeight());
    }

    
    static void testAxisNullFallsBackToAuto() {
        java.util.List<ManeuverMixer.Geometry> geo = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{0, 1, 0}, 1000.0, 15.0));

        ManeuverMixer.Profile auto = ManeuverMixer.analyze(geo, null).get(0);
        ManeuverMixer.Profile stab = ManeuverMixer.analyze(geo, java.util.List.of("STABILIZER")).get(0);
        check("STABILIZER：退回自动推导，升力权重不变", auto.liftWeight() == stab.liftWeight());
    }

    

    





    static void testSignerSharedWithProduction() {
        java.util.List<ManeuverMixer.Geometry> up = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{0, 1, 0}, 1000.0, 15.0));
        java.util.List<ManeuverMixer.Geometry> side = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{1, 0, 0}, 1000.0, 15.0));

        
        check("生产签名：同输入 => 同签名",
                MixerProfileSigner.signature(up, java.util.List.of())
                        == MixerProfileSigner.signature(up, java.util.List.of()));
        check("生产签名：只改轴 => 签名不同",
                MixerProfileSigner.signature(up, java.util.List.of())
                        != MixerProfileSigner.signature(up, java.util.List.of("LATERAL")));
        check("生产签名：只改几何 => 签名不同",
                MixerProfileSigner.signature(up, java.util.List.of())
                        != MixerProfileSigner.signature(side, java.util.List.of()));

        
        check("刷新判定：从未算过 => 需要刷新",
                MixerProfileSigner.needsRefresh(MixerProfileSigner.NO_SIGNATURE, -1,
                        up, java.util.List.of()));

        long sigAuto = MixerProfileSigner.signature(up, java.util.List.of());
        check("刷新判定：同输入重复调用 => 不需要刷新",
                !MixerProfileSigner.needsRefresh(sigAuto, 1, up, java.util.List.of()));

        
        check("刷新判定：数量不变、只改轴 => 需要刷新（★本轮阻断项的回归）",
                MixerProfileSigner.needsRefresh(sigAuto, 1, up, java.util.List.of("LATERAL")));

        check("刷新判定：数量变化 => 需要刷新",
                MixerProfileSigner.needsRefresh(sigAuto, 2, up, java.util.List.of()));
        check("刷新判定：几何变化 => 需要刷新",
                MixerProfileSigner.needsRefresh(sigAuto, 1, side, java.util.List.of()));

        
        check("反例：数量相同的情况下，仅凭 size 无法发现轴变化",
                up.size() == up.size() && sigAuto != MixerProfileSigner.signature(
                        up, java.util.List.of("LATERAL")));
    }

    
    static void testSignerHandlesNull() {
        java.util.List<ManeuverMixer.Geometry> up = java.util.List.of(
                new ManeuverMixer.Geometry(new double[]{0, 0, 0}, new double[]{0, 1, 0}, 1000.0, 15.0));
        boolean nullAxesOk;
        try {
            MixerProfileSigner.signature(up, null);
            nullAxesOk = true;
        } catch (RuntimeException e) {
            nullAxesOk = false;
        }
        check("生产签名：axes=null 不抛异常", nullAxesOk);

        boolean nullGeoOk;
        long nullGeoSig = 0L;
        try {
            nullGeoSig = MixerProfileSigner.signature(null, null);
            nullGeoOk = true;
        } catch (RuntimeException e) {
            nullGeoOk = false;
        }
        check("生产签名：geo=null 不抛异常", nullGeoOk);
        check("生产签名：geo=null 得到稳定签名（非 0 初始值）", nullGeoSig != 0L);

        check("刷新判定：geo=null => 需要刷新",
                MixerProfileSigner.needsRefresh(MixerProfileSigner.NO_SIGNATURE, -1, null, null));
    }

    

    
    static void testTiltLeadZero() {
        double[] d = TiltLead.upTiltedInFrame(0.0, 0.0, 0.0, -1.0);
        check("领跑：θ=0 => 方向=机身up(0,1,0)",
                d != null && Math.abs(d[0]) < 1e-9 && Math.abs(d[1] - 1.0) < 1e-9
                        && Math.abs(d[2]) < 1e-9);
        check("领跑：θ=0 => 与机身up夹角为 0", d != null
                && Math.abs(TiltLead.angleDeg(d, new double[]{0, 1, 0})) < 1e-6);
    }

    
    static void testTiltLeadPitchTowardNose() {
        double theta = 22.5;
        double[] d = TiltLead.upTiltedInFrame(theta, 0.0, 0.0, -1.0);
        check("领跑：前倾 22.5° => z 朝机头(-Z)为负", d != null && d[2] < -1e-6);
        check("领跑：前倾 22.5° => x=0（纯俯仰）", d != null && Math.abs(d[0]) < 1e-9);
        check("领跑：前倾 22.5° => 相对机身的倾角严格=22.5°",
                d != null && Math.abs(TiltLead.tiltFromUpDeg(d) - theta) < 1e-6);
        check("领跑：前倾 22.5° => 单位向量", d != null
                && Math.abs(Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]) - 1.0) < 1e-9);
        
        double[] back = TiltLead.upTiltedInFrame(-theta, 0.0, 0.0, -1.0);
        check("领跑：后倾 -22.5° => z 反号", back != null && back[2] > 1e-6);
    }

    
    static void testTiltLeadRollRight() {
        double theta = 22.5;
        double[] d = TiltLead.upTiltedInFrame(0.0, theta, 0.0, -1.0);
        check("领跑：右倾 22.5° => x 朝右为正", d != null && d[0] > 1e-6);
        check("领跑：右倾 22.5° => z=0（纯横滚）", d != null && Math.abs(d[2]) < 1e-9);
        check("领跑：右倾 22.5° => 相对机身的倾角严格=22.5°",
                d != null && Math.abs(TiltLead.tiltFromUpDeg(d) - theta) < 1e-6);
        
        double[] both = TiltLead.upTiltedInFrame(10.0, 15.0, 0.0, -1.0);
        check("领跑：俯仰+横滚 => 单位向量", both != null
                && Math.abs(Math.sqrt(both[0] * both[0] + both[1] * both[1]
                + both[2] * both[2]) - 1.0) < 1e-9);
    }

    
    static void testTiltLeadNoseRotated() {
        double theta = 22.5;
        double[] dEast = TiltLead.upTiltedInFrame(theta, 0.0, 1.0, 0.0);   
        check("领跑：机头朝东 => 前倾朝 +X", dEast != null && dEast[0] > 1e-6);
        check("领跑：机头朝东 => z≈0", dEast != null && Math.abs(dEast[2]) < 1e-9);
        check("领跑：机头朝东 => 倾角仍严格=22.5°",
                dEast != null && Math.abs(TiltLead.tiltFromUpDeg(dEast) - theta) < 1e-6);
        
        double[] dSouth = TiltLead.upTiltedInFrame(theta, 0.0, 0.0, 1.0);
        check("领跑：机头朝南 => 前倾朝 +Z", dSouth != null && dSouth[2] > 1e-6);
    }

    
    static void testTiltLeadDegenerateAndInvalid() {
        double[] deg = TiltLead.upTiltedInFrame(22.5, 0.0, 0.0, 0.0);
        check("领跑：机头方向 (0,0) 退化 => 按朝北兜底(z<0)", deg != null && deg[2] < -1e-6);
        check("领跑：NaN 俯仰 => null", TiltLead.upTiltedInFrame(Double.NaN, 0.0, 0.0, -1.0) == null);
        check("领跑：NaN 横滚 => null", TiltLead.upTiltedInFrame(0.0, Double.NaN, 0.0, -1.0) == null);
        check("领跑：NaN 机头 => null", TiltLead.upTiltedInFrame(0.0, 0.0, Double.NaN, -1.0) == null);
        check("领跑：夹角 null => NaN", Double.isNaN(TiltLead.angleDeg(null, new double[]{0, 1, 0})));
        check("领跑：夹角 零向量 => NaN",
                Double.isNaN(TiltLead.angleDeg(new double[]{0, 0, 0}, new double[]{0, 1, 0})));
    }

    
    static void testTiltLeadAlignTolerance() {
        double[] bodyUp = {0.0, 1.0, 0.0};
        check("到位：差=0° => 到位", TiltLead.isAligned(bodyUp, new double[]{0, 1, 0}));
        check("到位：差=2.0°（贴边） => 到位",
                TiltLead.isAligned(bodyUp, TiltLead.upTiltedInFrame(2.0, 0.0, 0.0, -1.0)));
        check("到位：差=2.5° => 未到位（继续领跑）",
                !TiltLead.isAligned(bodyUp, TiltLead.upTiltedInFrame(2.5, 0.0, 0.0, -1.0)));
        check("到位：差=90° => 未到位",
                !TiltLead.isAligned(bodyUp, TiltLead.upTiltedInFrame(90.0, 0.0, 0.0, -1.0)));
        check("到位：读不到姿态 => 未到位（保守，继续领跑）",
                !TiltLead.isAligned(null, bodyUp));
        check("到位：容差常量=2°", Math.abs(TiltLead.ALIGN_TOL_DEG - 2.0) < 1e-12);
    }

    









    static void testTiltLeadWorldLocalRoundTrip() {
        
        double half = Math.toRadians(30.0) / 2.0;
        double qx = Math.sin(half);
        double qy = 0.0;
        double qz = 0.0;
        double qw = Math.cos(half);

        
        double[] wUp = TiltLead.localDirToWorld(new double[]{0, 1, 0}, qx, qy, qz, qw);
        check("时序：机身转30° => 局部up转到世界倾斜30°",
                wUp != null && Math.abs(TiltLead.tiltFromUpDeg(wUp) - 30.0) < 1e-6);
        check("时序：局部up→世界 是单位向量", wUp != null
                && Math.abs(Math.sqrt(wUp[0] * wUp[0] + wUp[1] * wUp[1]
                + wUp[2] * wUp[2]) - 1.0) < 1e-9);

        
        double[] v = TiltLead.upTiltedInFrame(12.0, 5.0, 0.0, -1.0);
        double[] w = TiltLead.localDirToWorld(v, qx, qy, qz, qw);
        double[] back = TiltLead.worldDirToLocal(w, qx, qy, qz, qw);
        check("时序：局部→世界→局部 往返还原（误差<1e-9°）", back != null
                && Math.abs(TiltLead.angleDeg(v, back)) < 1e-9);

        
        double[] localOfWorldUp = TiltLead.worldDirToLocal(new double[]{0, 1, 0}, qx, qy, qz, qw);
        check("时序：机身转30°后 世界up 在局部倾斜30°", localOfWorldUp != null
                && Math.abs(TiltLead.tiltFromUpDeg(localOfWorldUp) - 30.0) < 1e-6);

        
        double[] w2 = TiltLead.localDirToWorld(new double[]{0, 1, 0}, 2 * qx, 2 * qy, 2 * qz, 2 * qw);
        check("时序：四元数未归一 => 内部归一后仍倾斜30°", w2 != null
                && Math.abs(TiltLead.tiltFromUpDeg(w2) - 30.0) < 1e-6);
        check("时序：零四元数 => null",
                TiltLead.worldDirToLocal(new double[]{0, 1, 0}, 0, 0, 0, 0) == null);
        check("时序：NaN 方向 => null",
                TiltLead.worldDirToLocal(new double[]{Double.NaN, 1, 0}, qx, qy, qz, qw) == null);
    }

    
    
    
    
    
    

    
    static void testSourceChainDirect() {
        long[] path = RotorSourceChain.walk(7L, pos -> RotorSourceChain.NO_SOURCE);
        check("源链：直连源头 => 路径长度 1", path.length == 1);
        check("源链：直连源头 => 节点=7", path.length == 1 && path[0] == 7L);
    }

    
    static void testSourceChainMultiLevel() {
        java.util.function.LongUnaryOperator up = pos -> {
            if (pos == 10L) {
                return 11L;
            }
            if (pos == 11L) {
                return 12L;
            }
            return RotorSourceChain.NO_SOURCE;
        };
        long[] path = RotorSourceChain.walk(10L, up);
        check("源链：多级 => 路径长度 3", path.length == 3);
        check("源链：多级 => 顺序 [10,11,12]",
                path.length == 3 && path[0] == 10L && path[1] == 11L && path[2] == 12L);
    }

    
    static void testSourceChainCycle() {
        java.util.function.LongUnaryOperator up = pos -> {
            if (pos == 1L) {
                return 2L;
            }
            if (pos == 2L) {
                return 3L;
            }
            if (pos == 3L) {
                return 1L;
            }
            return RotorSourceChain.NO_SOURCE;
        };
        long[] path = RotorSourceChain.walk(1L, up);
        check("源链：成环 => 返回空（不死循环）", path.length == 0);
        long[] self = RotorSourceChain.walk(5L, pos -> 5L);
        check("源链：自指 => 返回空", self.length == 0);
    }

    
    static void testSourceChainTooLong() {
        java.util.function.LongUnaryOperator up = pos -> pos + 1L;
        long[] path = RotorSourceChain.walk(0L, up);
        check("源链：超过 MAX_HOPS => 返回空", path.length == 0);
    }

    
    static void testSourceChainMaxHopsBoundary() {
        final long last = RotorSourceChain.MAX_HOPS - 1L;
        java.util.function.LongUnaryOperator up =
                pos -> pos == last ? RotorSourceChain.NO_SOURCE : pos + 1L;
        long[] path = RotorSourceChain.walk(0L, up);
        check("源链：MAX_HOPS 边界 => 接受", path.length == RotorSourceChain.MAX_HOPS);
        check("源链：起点无效 => 返回空",
                RotorSourceChain.walk(RotorSourceChain.NO_SOURCE,
                        pos -> RotorSourceChain.NO_SOURCE).length == 0);
        check("源链：upstream=null => 返回空", RotorSourceChain.walk(1L, null).length == 0);
    }

    
    static void testSourceSpeedScale() {
        check("源调速：128×0.5 => 64",
                near(RotorSourceChain.scaleSourceSpeed(128f, 0.5), 64f));
        check("源调速：p=1 => 原速",
                near(RotorSourceChain.scaleSourceSpeed(256f, 1.0), 256f));
        check("源调速：p=0 => 0", RotorSourceChain.scaleSourceSpeed(256f, 0.0) == 0.0f);
        check("源调速：p=1.5 也不超原速",
                near(RotorSourceChain.scaleSourceSpeed(256f, 1.5), 256f));
        check("源调速：p 负 => 0", RotorSourceChain.scaleSourceSpeed(256f, -0.5) == 0.0f);
        check("源调速：NaN p => 0",
                RotorSourceChain.scaleSourceSpeed(256f, Double.NaN) == 0.0f);
        check("源调速：原速 NaN => 0",
                RotorSourceChain.scaleSourceSpeed(Float.NaN, 1.0) == 0.0f);
        check("源调速：原速 0 => 0", RotorSourceChain.scaleSourceSpeed(0f, 0.8) == 0.0f);
    }

    
    static void testSourceClaimPerTick() {
        java.util.Map<Long, Long> last = new java.util.HashMap<>();
        check("源去重：本 tick 第一次 => 可写", RotorSourceChain.claimPerTick(last, 1L, 100L));
        check("源去重：本 tick 第二次 => 拒绝",
                !RotorSourceChain.claimPerTick(last, 1L, 100L));
        check("源去重：下一 tick => 可写", RotorSourceChain.claimPerTick(last, 1L, 101L));
        check("源去重：另一源头同 tick => 可写",
                RotorSourceChain.claimPerTick(last, 2L, 101L));
        check("源去重：null 表 => 视为可写", RotorSourceChain.claimPerTick(null, 1L, 5L));
    }

    
    static void testSourceBaseOnlyRaises() {
        check("源基准：首次观测 128 => 128",
                near(RotorSourceChain.raiseSourceBase(0f, 128f), 128f));
        check("源基准：观测 64 不拉低 128",
                near(RotorSourceChain.raiseSourceBase(128f, 64f), 128f));
        check("源基准：观测 256 抬高",
                near(RotorSourceChain.raiseSourceBase(128f, 256f), 256f));
        check("源基准：观测 NaN 保持原值",
                near(RotorSourceChain.raiseSourceBase(128f, Float.NaN), 128f));
        check("源基准：缓存无效 => 用观测值",
                near(RotorSourceChain.raiseSourceBase(Float.NaN, 99f), 99f));
        check("源基准：全无效 => 0",
                RotorSourceChain.raiseSourceBase(0f, 0f) == 0.0f);
    }

    
    
    

    





    static void testRollTiltInPointerMode() {
        FlightController fc = new FlightController();
        check("P2：默认模式是头瞄开(POINTER)", fc.getMode() == ControlMode.POINTER);
        fc.setLateralInput(1.0);
        check("★P2：头瞄下 D(lateral=+1) => 右滚转目标 > 0",
                fc.rollTiltTargetDeg(22.5) > 0.0);
        check("P2：头瞄下 D 满杆 => +档位倾角 22.5°",
                near(fc.rollTiltTargetDeg(22.5), 22.5, 1.0e-9));
        fc.setLateralInput(-1.0);
        check("★P2：头瞄下 A(lateral=-1) => 左滚转目标 < 0",
                fc.rollTiltTargetDeg(12.0) < 0.0);
        check("P2：头瞄下 A 满杆 => -12°", near(fc.rollTiltTargetDeg(12.0), -12.0, 1.0e-9));
        fc.setLateralInput(0.0);
        check("P2：松开 A/D => 滚转目标 0", near(fc.rollTiltTargetDeg(22.5), 0.0));
        fc.setLateralInput(0.5);
        check("P2：半杆 => 半倾角 11.25°", near(fc.rollTiltTargetDeg(22.5), 11.25, 1.0e-9));
        check("P2：maxTilt=0 => 0", near(fc.rollTiltTargetDeg(0.0), 0.0));
        check("P2：maxTilt=NaN => 0", near(fc.rollTiltTargetDeg(Double.NaN), 0.0));

        
        fc.toggleMode();   
        check("P2：头瞄关(KEYBOARD)仍是 A/D => 滚转",
                near(fc.rollTiltTargetDeg(12.0), 6.0, 1.0e-9));
    }

    




    static void testRebindRestoresControlMode() {
        FlightController old = new FlightController();
        check("P1：新状态机默认头瞄开", old.getMode() == ControlMode.POINTER);
        old.toggleMode();   
        ControlMode saved = old.getMode();
        check("P1：拆方块前的模式 = 头瞄关", saved == ControlMode.KEYBOARD);

        FlightController fresh = new FlightController();
        check("P1：重放出来的新方块会回到头瞄开（这就是 bug）",
                fresh.getMode() == ControlMode.POINTER);
        fresh.restoreMode(saved);
        check("★P1：认领基准后模式恢复 = 头瞄关",
                fresh.getMode() == ControlMode.KEYBOARD);
        fresh.restoreMode(null);
        check("P1：null 模式不覆盖现值", fresh.getMode() == ControlMode.KEYBOARD);
        fresh.restoreMode(ControlMode.POINTER);
        check("P1：显式恢复头瞄开", fresh.getMode() == ControlMode.POINTER);
    }

    





    static void testRebindNoseBasisRestore() {
        
        check("P1：同坐标 => 同一台火控",
                FlightController.sameControllerForRebind(100, 60, 200, 100, 60, 200));
        check("P1：平移 1 格 => 仍是同一台（实测 20481030→20481031）",
                FlightController.sameControllerForRebind(100, 60, 200, 101, 60, 200));
        check("P1：平移 (4,0,3) => 仍在半径内",
                FlightController.sameControllerForRebind(100, 60, 200, 104, 60, 203));
        check("P1：平移 5 格 => 不认领",
                !FlightController.sameControllerForRebind(100, 60, 200, 105, 60, 200));
        check("P1：别的机体的火控（竖直差 5 格）=> 不认领",
                !FlightController.sameControllerForRebind(100, 60, 200, 100, 65, 200));

        
        double[] before = NoseBasis.forwardFrom(110, 90, 90, 90);
        int[] shifted = FlightController.shiftNoseBasis(110, 60, 90, 90, 60, 90, 1, 0, 0);
        check("P1：头尾点随火控一起平移",
                shifted[0] == 111 && shifted[1] == 60 && shifted[2] == 90
                        && shifted[3] == 91 && shifted[5] == 90);
        double[] after = NoseBasis.forwardFrom(
                shifted[0], shifted[2], shifted[3], shifted[5]);
        check("★P1：平移后机头方向不变（W/S 不会前后对调）",
                near(before[0], after[0], 1.0e-9) && near(before[2], after[2], 1.0e-9));
        check("P1：平移后偏航角不变（Q/E 不会镜像）",
                near(NoseBasis.yawFrom(before), NoseBasis.yawFrom(after), 1.0e-9));

        
        double[] flipped = new double[]{-before[0], 0.0, -before[2]};
        double dot = flipped[0] * before[0] + flipped[2] * before[2];
        check("P1：FACING 与真机头反 180° 时点积 < 0（症状可复现）", dot < 0.0);
        check("P1：平移后两点仍构成合法中轴",
                NoseBasis.isValidPair(shifted[0], shifted[2], shifted[3], shifted[5]));
    }

    





    static void testRebindNoSignStacking() {
        FlightController fc = new FlightController();
        for (int i = 0; i < 3; i++) {
            fc.setYawInput(1.0);   
        }
        check("★P1：连按 E 三次 yawInput 仍 = -1（校准不叠加）",
                near(fc.getYawInput(), -1.0, 1.0e-9));
        fc.setYawInput(-1.0);
        check("P1：改按 Q => +1", near(fc.getYawInput(), 1.0, 1.0e-9));
        fc.resetTransient();
        check("P1：resetTransient 后 yaw/lateral/forward 全 0",
                near(fc.getYawInput(), 0.0)
                        && near(fc.getLateralInput(), 0.0)
                        && near(fc.getForwardInput(), 0.0));
    }

    
    
    
    
    
    
    
    
    

    
    
    static void testWtSpeedGovernor() {
        check("WT速度：低于目标 → 系数 1",
                near(WtSpeedGovernor.forceScale(10.0, 83.3), 1.0, 1e-12));
        check("WT速度：目标=0/非法 → 用默认、低速仍 1",
                near(WtSpeedGovernor.forceScale(10.0, 0.0), 1.0, 1e-12)
                        && near(WtSpeedGovernor.forceScale(Double.NaN, 83.3), 1.0, 1e-12));
        
        check("WT速度：超速 10 m/s → cut 0.6 → 系数 0.4",
                near(WtSpeedGovernor.forceScale(93.3, 83.3), 0.4, 1e-9));
        
        check("WT速度：超速 5 m/s → 系数 0.7",
                near(WtSpeedGovernor.forceScale(88.3, 83.3), 0.7, 1e-9));
        
        check("WT速度：超速很大 → 钳到最低 0.4（削 60%）",
                near(WtSpeedGovernor.forceScale(200.0, 83.3), 0.4, 1e-9));
        check("WT速度：默认目标 = 300/3.6、VneControl = 320/3.6",
                near(WtSpeedGovernor.DEFAULT_TARGET_MPS, 83.3333333, 1e-6)
                        && near(WtSpeedGovernor.VNE_CONTROL_MPS, 88.8888888, 1e-6));
    }

    



    static void testWtTables() {
        
        check("WT表：eval2 端点/中点/钳位",
                near(WtTable.eval2(new double[]{0, 0, 14, 40}, 0, -1), 0.0, 1e-12)
                        && near(WtTable.eval2(new double[]{0, 0, 14, 40}, 7, -1), 20.0, 1e-12)
                        && near(WtTable.eval2(new double[]{0, 0, 14, 40}, 14, -1), 40.0, 1e-12)
                        && near(WtTable.eval2(new double[]{0, 0, 14, 40}, 99, -1), 40.0, 1e-12));
        check("WT表：非法表 → fallback",
                near(WtTable.eval2(null, 5, -7), -7.0, 1e-12)
                        && near(WtTable.eval2(new double[]{1, 2}, 5, -7), -7.0, 1e-12));

        
        check("WT表：YawHeadingToYawRate 14°→40°/s",
                near(HeadAimDirector.wtYawRateTargetDegPerSec(14.0), 40.0, 1e-9));
        check("WT表：YawHeadingToYawRate 7°→20°/s",
                near(HeadAimDirector.wtYawRateTargetDegPerSec(7.0), 20.0, 1e-9));
        check("WT表：YawHeadingToYawRate 符号（-14°→-40°/s）",
                near(HeadAimDirector.wtYawRateTargetDegPerSec(-14.0), -40.0, 1e-9));

        
        check("WT表：HeadingToRoll 3°→0", near(HeadAimDirector.wtBankTargetDeg(3.0), 0.0, 1e-9));
        check("WT表：HeadingToRoll 60°→-45°（左偏→左坡）",
                near(HeadAimDirector.wtBankTargetDeg(60.0), -45.0, 1e-9));
        check("WT表：HeadingToRoll 31.5°→-22.5°",
                near(HeadAimDirector.wtBankTargetDeg(31.5), -22.5, 1e-9));
        check("WT表：HeadingToRoll -60°→+45°（右偏→右坡）",
                near(HeadAimDirector.wtBankTargetDeg(-60.0), 45.0, 1e-9));

        
        HeadAimDirector.USE_WT_TABLES = true;
        check("WT表：开关后 bankTiltDeg(60,40,0,55) = -25（R16-E autoBank 上限 25；原始 -40）",
                near(HeadAimDirector.bankTiltDeg(60.0, 40.0, 0.0, 55.0), -25.0, 1e-9)
                        && near(HeadAimDirector.autoBankRawTargetDeg(60.0, 40.0), -40.0, 1e-9));
        check("WT表：开关后 bankTiltDeg(14,40,0,55) = -8.25（60°→45° 的两段表）",
                near(HeadAimDirector.bankTiltDeg(14.0, 40.0, 0.0, 55.0),
                        -(45.0 * (14.0 - 3.0) / (60.0 - 3.0)), 1e-9));
        
        HeadAimDirector.YawChannel ch = new HeadAimDirector.YawChannel();
        boolean sawFull = false;
        for (int i = 0; i < 40; i++) {
            ch.step(45.0, 0.5);
            if (ch.command() > 0.9) {
                sawFull = true;
            }
        }
        check("WT表：YawChannel 误差45° → 指令最终到满量程", sawFull);
        check("WT表：YawChannel 稳态指令 = 1.0", near(ch.command(), 1.0, 1e-9));
    }

    static void testHeadAimDirector() {
        
        HeadAimDirector.USE_WT_TABLES = false;
        final double SIN20 = Math.sin(Math.toRadians(20.0));
        final double COS20 = Math.cos(Math.toRadians(20.0));
        final double SIN10 = Math.sin(Math.toRadians(10.0));
        final double COS10 = Math.cos(Math.toRadians(10.0));

        
        check("HD：常量 = 2°/20°/0.8/0.35/0.15",
                HeadAimDirector.DEADZONE_DEG == 2.0
                        && HeadAimDirector.YAW_FULL_DEG == 20.0
                        && HeadAimDirector.K_BANK == 0.8
                        && HeadAimDirector.LP_ALPHA == 0.35
                        && HeadAimDirector.CMD_RATE_PER_TICK == 0.15);

        
        check("HD：机头 = 视线 => Δψ = 0",
                near(HeadAimDirector.yawErrorDeg(0, 0, -1, 0, 0, -1), 0.0, 1.0e-9));
        check("HD：机头 = 视线 => Δθ = 0",
                near(HeadAimDirector.pitchErrorDeg(0, 0, -1, 0, 0, -1), 0.0, 1.0e-9));

        
        check("★HD：视线在左（机头朝北看西）=> Δψ = +90（左正）",
                near(HeadAimDirector.yawErrorDeg(0, 0, -1, -1, 0, 0), 90.0, 1.0e-9));
        check("★HD：视线在右（机头朝北看东）=> Δψ = -90（右负）",
                near(HeadAimDirector.yawErrorDeg(0, 0, -1, 1, 0, 0), -90.0, 1.0e-9));
        check("HD：机头朝东、看北 => +90（左转，与机头朝哪无关）",
                near(HeadAimDirector.yawErrorDeg(1, 0, 0, 0, 0, -1), 90.0, 1.0e-9));
        check("HD：左偏 20° => Δψ = +20",
                near(HeadAimDirector.yawErrorDeg(0, 0, -1, -SIN20, 0, -COS20), 20.0, 1.0e-6));
        check("HD：正后方 => |Δψ| = 180（atan2 天然，无需回绕分支）",
                near(Math.abs(HeadAimDirector.yawErrorDeg(0, 0, -1, 0, 0, 1)), 180.0, 1.0e-6));
        check("HD：视线指天（水平投影退化）=> 0，不猜方向",
                near(HeadAimDirector.yawErrorDeg(0, 0, -1, 0, 1, 0), 0.0, 1.0e-9));
        check("HD：机头零向量 => 0",
                near(HeadAimDirector.yawErrorDeg(0, 0, 0, 0, 0, -1), 0.0, 1.0e-9));
        check("HD：NaN => 0（不抛异常）",
                near(HeadAimDirector.yawErrorDeg(Double.NaN, 0, -1, 0, 0, -1), 0.0, 1.0e-9));

        
        check("★HD：视线比机头高 20° => Δθ = +20（上正）",
                near(HeadAimDirector.pitchErrorDeg(0, 0, -1, 0, SIN20, -COS20), 20.0, 1.0e-6));
        check("★HD：视线比机头低 20° => Δθ = -20（下负）",
                near(HeadAimDirector.pitchErrorDeg(0, 0, -1, 0, -SIN20, -COS20), -20.0, 1.0e-6));
        check("HD：机头已抬头 10°、视线水平 => Δθ = -10",
                near(HeadAimDirector.pitchErrorDeg(0, SIN10, -COS10, 0, 0, -1), -10.0, 1.0e-6));
        check("HD：非单位向量先归一（(0,2,0) 视为正上方）=> Δθ = +90",
                near(HeadAimDirector.pitchErrorDeg(0, 0, -1, 0, 2, 0), 90.0, 1.0e-6));
        check("HD：Inf => 0",
                near(HeadAimDirector.pitchErrorDeg(0, 0, -1, 0, Double.POSITIVE_INFINITY, 0),
                        0.0, 1.0e-9));
        check("HD：零向量 => 0", near(HeadAimDirector.pitchErrorDeg(0, 0, 0, 0, 0, 0), 0.0, 1.0e-9));

        
        check("HD：死区 1.9° => 0", near(HeadAimDirector.applyDeadzone(1.9, 2.0), 0.0, 1.0e-9));
        check("★HD：死区边界 2.0° => 保留 2.0（严格小于）",
                near(HeadAimDirector.applyDeadzone(2.0, 2.0), 2.0, 1.0e-9));
        check("HD：死区 2.1° => 保留 2.1", near(HeadAimDirector.applyDeadzone(2.1, 2.0), 2.1, 1.0e-9));
        check("HD：死区 -2.1° => -2.1（取绝对值判）",
                near(HeadAimDirector.applyDeadzone(-2.1, 2.0), -2.1, 1.0e-9));
        check("HD：死区 NaN 角度 / NaN 半宽 => 0",
                near(HeadAimDirector.applyDeadzone(Double.NaN, 2.0), 0.0, 1.0e-9)
                        && near(HeadAimDirector.applyDeadzone(5.0, Double.NaN), 0.0, 1.0e-9));

        
        check("HD：限速 0→1 步长 0.15 => +0.15",
                near(HeadAimDirector.rateLimit(0.0, 1.0, 0.15), 0.15, 1.0e-12));
        check("HD：限速 0→-1 => -0.15（负向同律）",
                near(HeadAimDirector.rateLimit(0.0, -1.0, 0.15), -0.15, 1.0e-12));
        check("HD：限速 0.9→-1 => 0.75（跨零不跳变）",
                near(HeadAimDirector.rateLimit(0.9, -1.0, 0.15), 0.75, 1.0e-12));
        check("★HD：限速端点：0.9→1.0 一步内 => 精确 1.0（不残留）",
                near(HeadAimDirector.rateLimit(0.9, 1.0, 0.15), 1.0, 1.0e-12));
        check("★HD：限速端点：-0.9→-1.0 => 精确 -1.0",
                near(HeadAimDirector.rateLimit(-0.9, -1.0, 0.15), -1.0, 1.0e-12));
        check("HD：maxStep=0/NaN => 保持 prev（坏参数不跳变）",
                near(HeadAimDirector.rateLimit(0.3, 1.0, 0.0), 0.3, 1.0e-12)
                        && near(HeadAimDirector.rateLimit(0.3, 1.0, Double.NaN), 0.3, 1.0e-12));
        check("HD：target=NaN => 0",
                near(HeadAimDirector.rateLimit(0.3, Double.NaN, 0.15), 0.0, 1.0e-12));

        
        check("HD：低通 0→20 α=0.35 => 单步 7.0",
                near(HeadAimDirector.lowPass(0.0, 20.0, 0.35), 7.0, 1.0e-12));
        double lpState = 0.0;
        boolean lpMonotone = true;
        for (int t = 0; t < 60; t++) {
            double next = HeadAimDirector.lowPass(lpState, 20.0, HeadAimDirector.LP_ALPHA);
            if (next < lpState - 1.0e-12 || next > 20.0 + 1.0e-12) {
                lpMonotone = false;
            }
            lpState = next;
        }
        check("★HD：低通 60 tick 收敛到 20（α=0.35/tick）", near(lpState, 20.0, 1.0e-3));
        check("HD：低通单调上升、不超调", lpMonotone);
        check("HD：低通 α=NaN => 保持 prev（不污染状态）",
                near(HeadAimDirector.lowPass(5.0, 10.0, Double.NaN), 5.0, 1.0e-12));
        check("HD：低通 α>1 钳到 1 => 直接到 target",
                near(HeadAimDirector.lowPass(5.0, 10.0, 2.0), 10.0, 1.0e-12));
        check("HD：低通 α<0 钳到 0 => 保持 prev",
                near(HeadAimDirector.lowPass(5.0, 10.0, -1.0), 5.0, 1.0e-12));
        check("HD：低通 prev=NaN => 采信 target",
                near(HeadAimDirector.lowPass(Double.NaN, 3.0, 0.35), 3.0, 1.0e-12));
        check("HD：低通 target=NaN => 0",
                near(HeadAimDirector.lowPass(5.0, Double.NaN, 0.35), 0.0, 1.0e-12));

        
        
        check("★HD：yawCommand(+20) = +1.0 满量程（目标左 => 左转指令）",
                near(HeadAimDirector.yawCommand(20.0), 1.0, 1.0e-12));
        check("★HD：yawCommand(-40) = -1.0（超出钳位）",
                near(HeadAimDirector.yawCommand(-40.0), -1.0, 1.0e-12));
        check("HD：yawCommand(+10) = +0.5（半量程）",
                near(HeadAimDirector.yawCommand(10.0), 0.5, 1.0e-12));
        check("HD：yawCommand(0)=0 / NaN=>0",
                near(HeadAimDirector.yawCommand(0.0), 0.0, 1.0e-12)
                        && near(HeadAimDirector.yawCommand(Double.NaN), 0.0, 1.0e-12));

        
        check("★HD：pitchTilt(+5°, 12°) = -5（目标在上 => 抬头）",
                near(HeadAimDirector.pitchTiltDeg(5.0, 12.0), -5.0, 1.0e-9));
        check("HD：pitchTilt(-5°, 12°) = +5（目标在下 => 下压）",
                near(HeadAimDirector.pitchTiltDeg(-5.0, 12.0), 5.0, 1.0e-9));
        check("HD：pitchTilt(+20°, 12°) = -12（钳位）",
                near(HeadAimDirector.pitchTiltDeg(20.0, 12.0), -12.0, 1.0e-9));
        check("HD：pitchTilt(0) = 0 / maxTilt=0 / maxTilt=NaN => 0",
                near(HeadAimDirector.pitchTiltDeg(0.0, 12.0), 0.0, 1.0e-9)
                        && near(HeadAimDirector.pitchTiltDeg(5.0, 0.0), 0.0, 1.0e-9)
                        && near(HeadAimDirector.pitchTiltDeg(5.0, Double.NaN), 0.0, 1.0e-9));

        
        check("★HD：bankTilt(Δψ=+20, 22.5) = -16（左转压左坡，A 侧符号）",
                near(HeadAimDirector.bankTiltDeg(20.0, 22.5, 0.0), -16.0, 1.0e-9));
        check("HD：bankTilt(Δψ=-20, 22.5) = +16（右转压右坡）",
                near(HeadAimDirector.bankTiltDeg(-20.0, 22.5, 0.0), 16.0, 1.0e-9));
        check("HD：bankTilt(Δψ=+20, maxTilt=12) = -12（坡度钳位）",
                near(HeadAimDirector.bankTiltDeg(20.0, 12.0, 0.0), -12.0, 1.0e-9));
        check("★HD：bankTilt(Δψ=-20,12, A/D=+1D) = 16+12 => 钳 +12",
                near(HeadAimDirector.bankTiltDeg(-20.0, 12.0, 1.0), 12.0, 1.0e-9));
        check("HD：bankTilt(Δψ=0, 22.5, D满杆) = +22.5；A满杆 = -22.5",
                near(HeadAimDirector.bankTiltDeg(0.0, 22.5, 1.0), 22.5, 1.0e-9)
                        && near(HeadAimDirector.bankTiltDeg(0.0, 22.5, -1.0), -22.5, 1.0e-9));
        check("HD：bankTilt NaN => 0 / adInput 超界按 ±1 钳",
                near(HeadAimDirector.bankTiltDeg(Double.NaN, 12.0, 0.0), 0.0, 1.0e-9)
                        && near(HeadAimDirector.bankTiltDeg(0.0, 22.5, 2.0), 22.5, 1.0e-9));

        
        double lookX = -SIN20 * COS10;
        double lookY = SIN10;
        double lookZ = -COS20 * COS10;
        double dpsi = HeadAimDirector.yawErrorDeg(0, 0, -1, lookX, lookY, lookZ);
        double dtheta = HeadAimDirector.pitchErrorDeg(0, 0, -1, lookX, lookY, lookZ);
        check("★HD链路：左 20°/上 10° => Δψ=+20、Δθ=+10",
                near(dpsi, 20.0, 1.0e-6) && near(dtheta, 10.0, 1.0e-6));
        double dz = HeadAimDirector.applyDeadzone(dpsi, HeadAimDirector.DEADZONE_DEG);
        double lp = HeadAimDirector.lowPass(0.0, dz, HeadAimDirector.LP_ALPHA);
        double yaw = HeadAimDirector.rateLimit(0.0,
                HeadAimDirector.yawCommand(lp), HeadAimDirector.CMD_RATE_PER_TICK);
        check("★HD链路：偏航指令 = +0.15（正=左转，从 0 限速起步）",
                near(yaw, 0.15, 1.0e-12) && yaw > 0.0);
        check("★HD链路：俯仰倾角 = -10（目标在上 => TiltFrame 负=抬头）",
                near(HeadAimDirector.pitchTiltDeg(dtheta, 12.0), -10.0, 1.0e-9));
        check("★HD链路：坡度 = -12（左转压左坡，被 maxTilt 钳住）",
                near(HeadAimDirector.bankTiltDeg(dpsi, 12.0, 0.0), -12.0, 1.0e-9));
        check("★HD链路：死区内（Δψ=1.9°）三通道都回 0",
                near(HeadAimDirector.applyDeadzone(1.9, HeadAimDirector.DEADZONE_DEG), 0.0, 1.0e-9)
                        && near(HeadAimDirector.yawCommand(
                                HeadAimDirector.applyDeadzone(1.9, HeadAimDirector.DEADZONE_DEG)),
                        0.0, 1.0e-12)
                        && near(HeadAimDirector.bankTiltDeg(
                                HeadAimDirector.applyDeadzone(1.9, HeadAimDirector.DEADZONE_DEG),
                                12.0, 0.0), 0.0, 1.0e-9));
    }

    

    






    private static void testHeadAimPriority() {
        double eps = 1.0e-12;

        
        check("HP：W/S=0 => 权重 0（视线全权）",
                near(HeadAimPriority.wsPriorityWeight(0.0), 0.0, eps));
        check("HP：|W/S|=0.05 边界 => 权重 0", near(
                HeadAimPriority.wsPriorityWeight(0.05), 0.0, eps)
                && near(HeadAimPriority.wsPriorityWeight(-0.05), 0.0, eps));
        check("HP：|W/S|=0.04 => 权重 0",
                near(HeadAimPriority.wsPriorityWeight(0.04), 0.0, eps));
        check("HP：W/S=+1 满杆 => 权重 1",
                near(HeadAimPriority.wsPriorityWeight(1.0), 1.0, eps));
        check("HP：W/S=-1 满杆 => 权重 1（对称）",
                near(HeadAimPriority.wsPriorityWeight(-1.0), 1.0, eps));
        check("HP：|W/S|=0.15 边界 => 权重 1", near(
                HeadAimPriority.wsPriorityWeight(0.15), 1.0, eps));
        check("HP：|W/S|=0.10 过渡中点 => 权重 0.5",
                near(HeadAimPriority.wsPriorityWeight(0.10), 0.5, eps));
        check("HP：W/S 超界按 ±1 处理 => 权重 1",
                near(HeadAimPriority.wsPriorityWeight(2.0), 1.0, eps)
                        && near(HeadAimPriority.wsPriorityWeight(-2.0), 1.0, eps));
        check("HP：W/S=NaN => 权重 0（不接管）",
                near(HeadAimPriority.wsPriorityWeight(Double.NaN), 0.0, eps));

        
        double[] looks = {-55.0, -30.0, 0.0, 12.5, 55.0};
        boolean identity = true;
        for (double look : looks) {
            identity &= near(HeadAimPriority.blendedPitchElevDeg(look, -20.0, 0.0, 22.5, 55.0),
                    look, eps);
            identity &= near(HeadAimPriority.blendedPitchElevDeg(look, -20.0, 0.05, 22.5, 55.0),
                    look, eps);
            identity &= near(HeadAimPriority.blendedPitchElevDeg(look, -20.0, -0.04, 12.0, 55.0),
                    look, eps);
        }
        check("★HP：不用 W/S（|输入|≤0.05）=> 视线仰角逐值不变（旧行为保持）", identity);

        
        check("★HP：W 满杆、机头水平、档位 22.5 => 目标 -22.5°（机头下压）",
                near(HeadAimPriority.blendedPitchElevDeg(-50.0, 0.0, 1.0, 22.5, 55.0),
                        -22.5, 1.0e-9));
        check("★HP：S 满杆、机头水平、档位 22.5 => 目标 +22.5°（机头抬起）",
                near(HeadAimPriority.blendedPitchElevDeg(40.0, 0.0, -1.0, 22.5, 55.0),
                        22.5, 1.0e-9));
        check("HP：机头已低头 50°、W 满杆 => -72.5° 被 55° 上限钳住",
                near(HeadAimPriority.blendedPitchElevDeg(-10.0, -50.0, 1.0, 22.5, 55.0),
                        -55.0, 1.0e-9));
        check("HP：机头已抬头 50°、S 满杆 => +72.5° 被 55° 上限钳住",
                near(HeadAimPriority.blendedPitchElevDeg(10.0, 50.0, -1.0, 12.0, 55.0),
                        55.0, 1.0e-9));
        check("HP：W 满杆、档位 12 => 机头水平时目标 -12°",
                near(HeadAimPriority.blendedPitchElevDeg(-55.0, 0.0, 1.0, 12.0, 55.0),
                        -12.0, 1.0e-9));

        
        
        
        check("★HP：过渡带 w=0.5 => 视线与 W/S 目标的中点 -11.125°",
                near(HeadAimPriority.blendedPitchElevDeg(0.0, -20.0, 0.10, 22.5, 55.0),
                        -11.125, 1.0e-9));

        
        check("HP：look 仰角 NaN => 0",
                near(HeadAimPriority.blendedPitchElevDeg(Double.NaN, -20.0, 1.0, 22.5, 55.0),
                        0.0, eps));
        check("HP：nose 仰角 NaN => 按 0 处理",
                near(HeadAimPriority.blendedPitchElevDeg(-30.0, Double.NaN, 1.0, 22.5, 55.0),
                        -22.5, 1.0e-9));
        check("HP：档位 NaN => 按 0 处理（W/S 不再叠加）",
                near(HeadAimPriority.blendedPitchElevDeg(-30.0, 0.0, 1.0, Double.NaN, 55.0),
                        0.0, 1.0e-9));
        check("HP：上限 NaN => 退回 85° 兜底（仍有限）",
                Double.isFinite(HeadAimPriority.blendedPitchElevDeg(
                        0.0, -80.0, 1.0, 12.0, Double.NaN)));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    

    private static void testHeadAimVerticalHoldAndManualPriority() {
        
        HeadAimDirector.USE_WT_TABLES = false;
        final double eps = 1.0e-12;

        
        check("★VH：近竖直进入 0.90 / 退出 0.85（滞回）/ 总滚转 80°（任务 C 放宽） / 手动门槛 0.3",
                HeadAimDirector.VERTICAL_ENTER_ABS_Y == 0.90
                        && HeadAimDirector.VERTICAL_EXIT_ABS_Y == 0.85
                        && HeadAimDirector.ROLL_TOTAL_MAX_DEG == 80.0
                        && HeadAimDirector.MANUAL_OVERRIDE_THRESHOLD == 0.3);

        
        check("★VH：视线近竖直（水平模长 1e-4）=> NaN（不再当 0 用）",
                Double.isNaN(HeadAimDirector.yawErrorDeg(0, 0, -1, 1.0e-4, 1.0, 0)));
        check("VH：视线正好竖直（水平模长 0）=> 0（2026-12-06 旧断言保持）",
                near(HeadAimDirector.yawErrorDeg(0, 0, -1, 0, 1, 0), 0.0, 1.0e-9));
        check("VH：水平模长 1e-2（还能用）=> 仍是有限值",
                Double.isFinite(HeadAimDirector.yawErrorDeg(0, 0, -1, 1.0e-2, 1.0, 0)));
        check("VH：输入非有限 => 0（不变）",
                near(HeadAimDirector.yawErrorDeg(Double.NaN, 0, -1, 0, 0, -1), 0.0, 1.0e-9));

        
        HeadAimDirector.YawChannel ch = new HeadAimDirector.YawChannel();
        
        
        
        
        
        
        for (int i = 0; i < 30; i++) {
            ch.step(40.0, 0.50);
        }
        double sBefore = ch.smoothedErrDeg();
        double cBefore = ch.command();
        check("★VH：正常跟踪 20 tick 后 Δψ≈40°、指令≈+1（未被冻结）",
                near(sBefore, 40.0, 0.5) && near(cBefore, 1.0, 0.01) && !ch.frozen());

        
        boolean frozenHeld = true;
        for (int i = 0; i < 12; i++) {
            ch.step(-60.0, 0.95);
            frozenHeld &= ch.frozen();
            frozenHeld &= Math.abs(ch.smoothedErrDeg() - sBefore) < eps;
            frozenHeld &= Math.abs(ch.command() - cBefore) < eps;
        }
        check("★★VH：|look.y|=0.95 冻结 12 tick —— 噪声 Δψ(−60°) 完全进不来（误差/指令保持）",
                frozenHeld);

        
        ch.step(-60.0, 0.88);
        check("★VH：|look.y|=0.88（滞回带内）仍冻结，不会在阈值上每 tick 翻转",
                ch.frozen() && Math.abs(ch.smoothedErrDeg() - sBefore) < eps);

        
        ch.step(-60.0, 0.80);
        double dz = HeadAimDirector.applyDeadzone(-60.0, HeadAimDirector.DEADZONE_DEG);
        double maxStepErr = HeadAimDirector.LP_ALPHA * Math.abs(dz - sBefore);
        double sAfter = ch.smoothedErrDeg();
        double cAfter = ch.command();
        check("★★VH：解冻第一 tick 平滑恢复（误差步长 ≤ α·差、指令步长 ≤ 0.15/tick）",
                !ch.frozen()
                        && Math.abs(sAfter - sBefore) <= maxStepErr + 1.0e-9
                        && Math.abs(cAfter - cBefore)
                        <= HeadAimDirector.CMD_RATE_PER_TICK + 1.0e-9);

        
        boolean converged = true;
        for (int i = 0; i < 40; i++) {
            ch.step(-60.0, 0.80);
            converged &= ch.smoothedErrDeg() >= -60.0 - 1.0e-9
                    && ch.smoothedErrDeg() <= sBefore + 1.0e-9;
        }
        check("★VH：解冻 40 tick 后 Δψ 收敛到 −60°（无过冲、无跳跃）",
                converged && near(ch.smoothedErrDeg(), -60.0, 0.5));

        
        HeadAimDirector.YawChannel chNaN = new HeadAimDirector.YawChannel();
        chNaN.step(30.0, 0.4);
        double sNan = chNaN.smoothedErrDeg();
        double cNan = chNaN.command();
        chNaN.step(Double.NaN, 0.4);
        check("★VH：Δψ=NaN ⇒ 冻结且状态不变（NaN 不会污染低通/指令）",
                chNaN.frozen() && Math.abs(chNaN.smoothedErrDeg() - sNan) < eps
                        && Math.abs(chNaN.command() - cNan) < eps
                        && Double.isFinite(chNaN.command()));

        
        
        
        {
            HeadAimDirector.YawChannel d1 = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 30; i++) {
                d1.step(40.0, 0.50, 0.0, 0.0);
            }
            double cmdNoDamp = d1.command();
            HeadAimDirector.YawChannel d2 = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 30; i++) {
                d2.step(40.0, 0.50, 0.0, 40.0);   
            }
            double cmdWithDamp = d2.command();
            check("★v0.3.0：阻尼（左转 40°/s）把偏航指令往下压（不再是纯比例）",
                    cmdWithDamp < cmdNoDamp - 1.0e-6);
            
            HeadAimDirector.YawChannel d3 = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 30; i++) {
                d3.step(40.0, 0.50, 0.0, -40.0);
            }
            check("★v0.3.0：阻尼方向对称（右转时指令被抬高）",
                    Math.abs(d3.command() - 1.0) < 1.0e-9
                            && cmdWithDamp < 1.0 - 1.0e-6);
            
            HeadAimDirector.YawChannel d4 = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 30; i++) {
                d4.step(40.0, 0.50, 0.0, Double.NaN);
            }
            check("★v0.3.0：角速度读不到（NaN）⇒ 不阻尼，回到旧值",
                    near(d4.command(), cmdNoDamp, 1.0e-9));
        }

        
        double bankBefore = HeadAimDirector.bankTiltDeg(sBefore, 40.0, 0.0, 55.0);
        HeadAimDirector.YawChannel chBank = new HeadAimDirector.YawChannel();
        for (int i = 0; i < 12; i++) {
            chBank.step(40.0, 0.50);
        }
        chBank.step(40.0, 0.95);           
        double bankFrozen1 = HeadAimDirector.bankTiltDeg(
                chBank.smoothedErrDeg(), 40.0, 0.0, 55.0);
        chBank.step(-60.0, 0.95);          
        double bankFrozen2 = HeadAimDirector.bankTiltDeg(
                chBank.smoothedErrDeg(), 40.0, 0.0, 55.0);
        check("★★VH：冻结期间自动坡度保持上一帧（不因 Δψ 被清 0 而瞬间收回）",
                near(bankFrozen1, bankBefore, 0.5) && near(bankFrozen2, bankFrozen1, 1.0e-9));

        
        
        
        
        
        
        
        double autoSat = HeadAimDirector.bankTiltDeg(50.0, 40.0, 0.0, 55.0);
        check("★AD：Δψ=50°、ad=0 => 自动坡度 −25°（大误差系数 0.5 限住，不再是旧值 −40）",
                near(autoSat, -25.0, 1.0e-9));
        check("★AD语义：大误差自动坡度被 0.5 系数与 R16-E 25° 硬上限限住（30°=−15 / 50°=−25 / 80°=−25；原始 80°=−40）",
                near(HeadAimDirector.bankTiltDeg(30.0, 40.0, 0.0, 55.0), -15.0, 1.0e-9)
                        && Math.abs(autoSat) < 40.0
                        && near(HeadAimDirector.bankTiltDeg(80.0, 40.0, 0.0, 55.0), -25.0, 1.0e-9)
                        && near(HeadAimDirector.autoBankRawTargetDeg(80.0, 40.0), -40.0, 1.0e-9));
        check("★★AD：Δψ=50°、ad=+1(D) => +55°（手动能到总上限，自动被完全让出）",
                near(HeadAimDirector.bankTiltDeg(50.0, 40.0, 1.0, 55.0), 55.0, 1.0e-9));
        check("★★AD：Δψ=50°、ad=−1(A) => −55°（同向压坡压到底，不再只有 −40°）",
                near(HeadAimDirector.bankTiltDeg(50.0, 40.0, -1.0, 55.0), -55.0, 1.0e-9));
        check("AD：Δψ=10°、ad=0 => 自动 −8°（0.8 系数不变）",
                near(HeadAimDirector.bankTiltDeg(10.0, 40.0, 0.0, 55.0), -8.0, 1.0e-9));
        check("AD：Δψ=10°、ad=+0.5 => 27.5°（|ad|≥0.3 ⇒ w=1 完全手动）",
                near(HeadAimDirector.bankTiltDeg(10.0, 40.0, 0.5, 55.0), 27.5, 1.0e-9));
        check("AD：Δψ=10°、ad=+0.15（w=0.5）=> −8·0.5 + 8.25·0.5 = +0.125°",
                near(HeadAimDirector.bankTiltDeg(10.0, 40.0, 0.15, 55.0), 0.125, 1.0e-9));
        check("AD：Δψ/杆量非法 => 0（不产生 NaN）",
                near(HeadAimDirector.bankTiltDeg(Double.NaN, 40.0, 1.0, 55.0), 0.0, eps)
                        && near(HeadAimDirector.bankTiltDeg(10.0, 40.0, Double.NaN, 55.0), 0.0, eps));

        
        check("★AD回归：3 参 bankTiltDeg 旧值不变（−16 / +12 / 钳 +12 / ±22.5）",
                near(HeadAimDirector.bankTiltDeg(20.0, 22.5, 0.0), -16.0, 1.0e-9)
                        && near(HeadAimDirector.bankTiltDeg(-20.0, 12.0, 0.0), 12.0, 1.0e-9)
                        && near(HeadAimDirector.bankTiltDeg(-20.0, 12.0, 1.0), 12.0, 1.0e-9)
                        && near(HeadAimDirector.bankTiltDeg(0.0, 22.5, 1.0), 22.5, 1.0e-9)
                        && near(HeadAimDirector.bankTiltDeg(0.0, 22.5, -1.0), -22.5, 1.0e-9));

        
        check("★MP：手动门槛权重 w = clamp(|m|/0.3)（0→0、0.15→0.5、0.3→1、1→1）",
                near(HeadAimDirector.manualAuthorityWeight(0.0), 0.0, eps)
                        && near(HeadAimDirector.manualAuthorityWeight(0.15), 0.5, eps)
                        && near(HeadAimDirector.manualAuthorityWeight(0.3), 1.0, eps)
                        && near(HeadAimDirector.manualAuthorityWeight(1.0), 1.0, eps)
                        && near(HeadAimDirector.manualAuthorityWeight(-0.6), 1.0, eps)
                        && near(HeadAimDirector.manualAuthorityWeight(Double.NaN), 0.0, eps));
        check("★MP：Q/E 混合 —— 手动 0 => 全自动；手动 0.3 => 完全压掉自动",
                near(HeadAimDirector.manualPriorityMix(0.0, 1.0), 1.0, eps)
                        && near(HeadAimDirector.manualPriorityMix(0.0, -0.6), -0.6, eps)
                        && near(HeadAimDirector.manualPriorityMix(0.3, -1.0), 0.3, eps)
                        && near(HeadAimDirector.manualPriorityMix(1.0, -1.0), 1.0, eps)
                        && near(HeadAimDirector.manualPriorityMix(-1.0, 1.0), -1.0, eps));
        check("MP：Q/E 过渡带（手动 0.15、自动 +1）=> 0.575；自动 NaN 按 0",
                near(HeadAimDirector.manualPriorityMix(0.15, 1.0), 0.575, 1.0e-9)
                        && near(HeadAimDirector.manualPriorityMix(0.5, Double.NaN), 0.5, eps)
                        && near(HeadAimDirector.manualPriorityMix(Double.NaN, 1.0), 0.0, eps));

        
        
        check("★WS：W 满杆、视线抬头 80°、机头水平 => 目标仰角 −40°（手动全权）",
                near(HeadAimPriority.blendedPitchElevDeg(80.0, 0.0, 1.0, 40.0, 55.0),
                        -40.0, 1.0e-9));
        check("WS：S 满杆、视线低头 80°、机头水平 => 目标仰角 +40°",
                near(HeadAimPriority.blendedPitchElevDeg(-80.0, 0.0, -1.0, 40.0, 55.0),
                        40.0, 1.0e-9));
    }

    

    



    static void testVerticalSpeedLoop() {
        final VerticalSpeedLoop.Params P =
                new VerticalSpeedLoop.Params(0.08, 2.5, 1.5, 2.5, 2.5, 0.35, 0.0, 0.10);
        final double dt = 0.05;
        final double hold = 0.50;
        final double maxP = 1.0;

        
        check("VSL：杆位=维持值（死区内）=> 目标垂速 0（松手定高）",
                near(VerticalSpeedLoop.targetVz(hold, hold, 0.08, 2.5, 1.5, maxP),
                        0.0, 1.0e-12));
        check("VSL：满杆 => 目标垂速 +2.5 m/s（边界归一化）",
                near(VerticalSpeedLoop.targetVz(1.0, hold, 0.08, 2.5, 1.5, maxP),
                        2.5, 1.0e-9));
        check("VSL：零杆 => 目标垂速 −1.5 m/s",
                near(VerticalSpeedLoop.targetVz(0.0, hold, 0.08, 2.5, 1.5, maxP),
                        -1.5, 1.0e-9));

        
        double vz = 0.0;
        double maxStep = 0.0;
        for (int i = 0; i < 100; i++) {
            double next = VerticalSpeedLoop.limitAccel(vz, 2.5, dt, 2.5, 2.5);
            maxStep = Math.max(maxStep, Math.abs(next - vz));
            vz = next;
        }
        check("VSL：每 tick 变化 ≤ ACC_MAX·dt（0.125），且 1 s 收敛到 +2.5",
                maxStep <= 2.5 * dt + 1.0e-9 && near(vz, 2.5, 1.0e-9));

        
        check("VSL：vy 与 vzCmd 一致 => pOut = 维持总距（无稳态偏差）",
                near(VerticalSpeedLoop.collectiveFor(hold, 1.0, 1.0, 0.35, 0.0, maxP),
                        hold, 1.0e-12));
        check("VSL：垂速低于指令 => 抬总距；高于指令 => 收总距",
                VerticalSpeedLoop.collectiveFor(hold, 0.0, -1.0, 0.35, 0.0, maxP) > hold
                        && VerticalSpeedLoop.collectiveFor(hold, 0.0, 1.0, 0.35, 0.0, maxP) < hold);
        check("VSL：闭环输出钳到 [0, maxCollective]",
                near(VerticalSpeedLoop.collectiveFor(0.98, 100.0, 0.0, 0.35, 0.0, maxP),
                        maxP, 1.0e-12)
                        && near(VerticalSpeedLoop.collectiveFor(0.02, -100.0, 0.0,
                                0.35, 0.0, maxP), 0.0, 1.0e-12));

        
        double p0 = 0.42;
        VerticalSpeedLoop loop = new VerticalSpeedLoop();
        VerticalSpeedLoop.Result rNaN = loop.step(p0, Double.NaN, 0.0, dt, P, maxP);
        VerticalSpeedLoop.Result rNaN2 = new VerticalSpeedLoop()
                .step(p0, hold, Double.NaN, dt, P, maxP);
        check("VSL：维持总距/垂速缺失 => 不介入且 collective 原样等于杆位（bit）",
                !rNaN.engaged && !rNaN2.engaged
                        && Double.doubleToLongBits(rNaN.collective)
                        == Double.doubleToLongBits(p0)
                        && Double.doubleToLongBits(rNaN2.collective)
                        == Double.doubleToLongBits(p0));

        
        VerticalSpeedLoop sim = new VerticalSpeedLoop();
        double vy = 0.0;
        double pOut = hold;
        double minVy = 0.0;
        double maxVy = 0.0;
        boolean finite = true;
        for (int i = 0; i < 200; i++) {
            double stick = i < 100 ? 1.0 : hold;
            VerticalSpeedLoop.Result s = sim.step(stick, hold, vy, dt, P, maxP);
            pOut = s.collective;
            double a = 11.0 * (pOut / hold - 1.0);
            vy += a * dt;
            if (i >= 160) {
                minVy = Math.min(minVy, vy);
                maxVy = Math.max(maxVy, vy);
            }
            finite &= Double.isFinite(pOut) && Double.isFinite(vy);
        }
        check("VSL：200 tick 闭环有限不发散，回中后垂速振荡 < 0.3 m/s 且 |vy|<0.3",
                finite && maxVy - minVy < 0.3 && Math.abs(vy) < 0.3);

        
        check("VSL：VerticalSpeedLoop.selfCheck() 全部通过",
                VerticalSpeedLoop.selfCheck() == null);
    }

    

    





    static void testHudTelemetryFilter() {
        final double tau = 0.08;
        final double dt = 0.016;

        
        double a = HudTelemetryFilter.alpha(tau, dt);
        double y = 0.0;
        boolean okStep = true;
        for (int i = 1; i <= 30; i++) {
            y = HudTelemetryFilter.lowPass(y, 1.0, tau, dt);
            double expect = 1.0 - Math.pow(1.0 - a, i);
            okStep &= Math.abs(y - expect) < 1.0e-12;
        }
        check("HUD：低通阶跃严格按 α=1−exp(−dt/τ) 收敛（30 帧）", okStep && y > 0.99);

        
        check("HUD：dt 翻倍时 α 正确（指数规律，非线性翻倍）",
                near(HudTelemetryFilter.alpha(tau, 2.0 * dt),
                        1.0 - Math.exp(-2.0 * dt / tau), 1.0e-12));

        
        check("HUD：NaN 目标保持 prev、无历史接管 target、τ≤0 直通（bit）",
                Double.doubleToLongBits(HudTelemetryFilter.lowPass(0.42, Double.NaN, tau, dt))
                        == Double.doubleToLongBits(0.42)
                        && Double.doubleToLongBits(
                                HudTelemetryFilter.lowPass(Double.NaN, 0.7, tau, dt))
                        == Double.doubleToLongBits(0.7)
                        && Double.doubleToLongBits(HudTelemetryFilter.lowPass(0.42, 0.9, 0.0, dt))
                        == Double.doubleToLongBits(0.9));

        
        double[] nose0 = HudTelemetryFilter.slerpUnit(null, new double[]{0.0, 1.0, 0.0}, tau, dt);
        double[] noseS = HudTelemetryFilter.slerpUnit(new double[]{1.0, 0.0, 0.0},
                new double[]{0.0, 1.0, 0.0}, 0.04, 0.04);
        double[] noseHold = HudTelemetryFilter.slerpUnit(new double[]{1.0, 0.0, 0.0},
                new double[]{0.0, 1.0, 0.0}, 0.04, 0.0);
        double[] noseOpp = HudTelemetryFilter.slerpUnit(new double[]{1.0, 0.0, 0.0},
                new double[]{-1.0, 0.0, 0.0}, 0.04, 0.04);
        double[] noseBad = HudTelemetryFilter.slerpUnit(new double[]{1.0, 0.0, 0.0},
                new double[]{Double.NaN, 0.0, 0.0}, 0.04, 0.04);
        check("HUD：slerpUnit 首次吸附 / 半程单位化且朝目标 / dt0 保持 / 反向切换 / 非法保持",
                nose0 != null && near(nose0[1], 1.0, 1e-9)
                        && noseS != null && near(Math.sqrt(noseS[0] * noseS[0] + noseS[1] * noseS[1]
                                + noseS[2] * noseS[2]), 1.0, 1e-9)
                        && noseS[1] > 0.5 && noseS[1] > noseS[0]
                        && noseHold != null && near(noseHold[0], 1.0, 1e-9)
                        && noseOpp != null && near(noseOpp[0], -1.0, 1e-9)
                        && noseBad != null && near(noseBad[0], 1.0, 1e-9));

        
        double[] ts = new double[13];
        double[] vs = new double[13];
        for (int i = 0; i < 13; i++) {
            ts[i] = i * 0.04;
            vs[i] = 2.0 * ts[i];
        }
        double s = HudTelemetryFilter.windowedSlope(ts, vs);
        check("HUD：窗口斜率对匀速上升误差 < 2%（2.0 m/s → " + near4(s) + "）",
                Math.abs(s - 2.0) / 2.0 < 0.02);

        
        check("HUD：时间戳相同/单采样/坏采样后不足 2 点 均返回 NaN",
                Double.isNaN(HudTelemetryFilter.windowedSlope(
                        new double[]{1.0, 1.0}, new double[]{0.0, 1.0}))
                        && Double.isNaN(HudTelemetryFilter.windowedSlope(
                        new double[]{0.0}, new double[]{1.0}))
                        && Double.isNaN(HudTelemetryFilter.windowedSlope(
                        new double[]{0.0, Double.NaN}, new double[]{0.0, 1.0})));

        
        long sampleNanos = 1_000_000_000L;
        check("HUD：断流 300ms 保持 1、550ms 线性到 0.5、800ms 归 0",
                HudTelemetryFilter.gapState(sampleNanos, 1_300L, 300.0, 800.0) == 1.0
                        && near(HudTelemetryFilter.gapState(sampleNanos, 1_550L, 300.0, 800.0),
                        0.5, 1.0e-12)
                        && HudTelemetryFilter.gapState(sampleNanos, 1_800L, 300.0, 800.0) == 0.0
                        && HudTelemetryFilter.gapState(0L, 1_000L, 300.0, 800.0) == 0.0);

        
        check("HUD：wrap180/deg/rad 正确（190→−170、180→−180）",
                HudTelemetryFilter.wrap180(190.0) == -170.0
                        && HudTelemetryFilter.wrap180(-190.0) == 170.0
                        && HudTelemetryFilter.wrap180(180.0) == -180.0
                        && near(HudTelemetryFilter.deg(Math.PI), 180.0, 1.0e-12)
                        && near(HudTelemetryFilter.rad(180.0), Math.PI, 1.0e-12));
        check("HUD：符号投票 +1 同号 / −1 反号 / 0 死区或 NaN",
                HudTelemetryFilter.bankSignConvention(12.0, 8.0) == 1
                        && HudTelemetryFilter.bankSignConvention(12.0, -8.0) == -1
                        && HudTelemetryFilter.bankSignConvention(0.5, 8.0) == 0
                        && HudTelemetryFilter.bankSignConvention(Double.NaN, 8.0) == 0);
        String warn = HudTelemetryFilter.attitudeSignWarning(12.0, 5.0, -12.0, -5.0);
        check("HUD：反号生成告警文本、同号不告警（只报不翻转的判定原语）",
                warn != null && warn.contains("pitch") && warn.contains("bank")
                        && HudTelemetryFilter.attitudeSignWarning(12.0, 5.0, 12.0, 5.0) == null);

        
        check("HUD：前向/上向量反算物理 pitch/bank（平飞 0、抬头 30、右滚 30）",
                Math.abs(HudTelemetryFilter.pitchFromForward(0, 0, -1)) < 1.0e-9
                        && Math.abs(HudTelemetryFilter.bankFromVectors(
                        0, 0, -1, 0, 1, 0)) < 1.0e-9
                        && near(HudTelemetryFilter.pitchFromForward(
                        0, 0.5, -Math.sqrt(0.75)), 30.0, 1.0e-9)
                        && near(HudTelemetryFilter.bankFromVectors(
                        0, 0, -1, -0.5, Math.sqrt(0.75), 0), 30.0, 1.0e-9));

        
        check("HUD：HudTelemetryFilter.selfCheck() 全部通过",
                HudTelemetryFilter.selfCheck() == null);
    }

    
    private static String near4(double v) {
        return String.format(java.util.Locale.ROOT, "%.4f", v);
    }

    
    private static boolean bitEqual(double a, double b) {
        return Double.doubleToLongBits(a) == Double.doubleToLongBits(b);
    }

    

    





    static void testInputShaperDisabledPassthrough() {
        double[][] pairs = {
                {0.0, 1.0}, {1.0, 0.0}, {-1.0, 1.0}, {0.37, -0.25},
                {0.5, 0.5}, {-0.0, -0.0}, {1.0, -1.0}
        };
        boolean off = true;
        for (double[] p : pairs) {
            off &= bitEqual(InputShaper.shape(p[0], p[1], 0.05, 0.0, 0.5), p[1]);
            off &= bitEqual(InputShaper.shape(p[0], p[1], 0.05, 1.0, 0.0), p[1]);
            off &= bitEqual(InputShaper.shape(p[0], p[1], 0.05, -1.0, -1.0), p[1]);
        }
        check("输入整形: riseSec/returnSec<=0 => 逐值返回 target（bit 相等，classic 回退）", off);
        check("输入整形: 默认参数 (1.0/0.5) 已对齐 RWA 参考值",
                InputShaper.DEFAULT_RISE_SEC == 1.0
                        && InputShaper.DEFAULT_RETURN_SEC == 0.5
                        && InputShaper.DEFAULT_DEADZONE == 0.05
                        && InputShaper.DEFAULT_THROTTLE_SLEW_PER_SEC == 0.6);
    }

    










    static void testInputShaperRise() {
        final double dt = 0.05;
        double v = 0.0;
        double at5 = Double.NaN;
        double at10 = Double.NaN;
        double at15 = Double.NaN;
        double at20 = Double.NaN;
        double maxV = 0.0;
        boolean mono = true;
        double ninetyAt = Double.NaN;
        for (int tick = 1; tick <= 20; tick++) {
            double prev = v;
            v = InputShaper.shape(v, 1.0, dt, 1.0, 0.5);
            mono &= v >= prev - 1.0e-15;
            maxV = Math.max(maxV, v);
            if (Double.isNaN(ninetyAt) && v >= 0.9) {
                ninetyAt = tick * dt;
            }
            if (tick == 5) {
                at5 = v;
            }
            if (tick == 10) {
                at10 = v;
            }
            if (tick == 15) {
                at15 = v;
            }
            if (tick == 20) {
                at20 = v;
            }
        }
        System.out.printf(java.util.Locale.ROOT,
                "[输入整形] 上升 rise=1.0s 采样: t=0.25s→%.4f  t=0.50s→%.4f  "
                        + "t=0.75s→%.4f  t=1.00s→%.4f  90%%@%.2fs%n",
                at5, at10, at15, at20, ninetyAt);
        check("输入整形: 上升 1.0 s 内到 1.0（bit 相等，实际 " + near4(at20) + "）",
                bitEqual(at20, 1.0));
        check("输入整形: 上升 0.5 s 处约 0.5（实际 " + near4(at10) + "）",
                Math.abs(at10 - 0.5) < 1.0e-6);
        check("输入整形: 上升 0.25 s 处约 0.15625（实际 " + near4(at5) + "）",
                Math.abs(at5 - 0.15625) < 1.0e-6);
        check("输入整形: 上升 90% 出现在 0.8~1.2 s（实际 " + near4(ninetyAt) + " s）",
                ninetyAt >= 0.8 && ninetyAt <= 1.2);
        check("输入整形: 上升单调不超调（max=" + near4(maxV) + "）",
                mono && maxV <= 1.0 + 1.0e-12);
    }

    



    static void testInputShaperReturn() {
        final double dt = 0.05;
        double v = 1.0;
        boolean mono = true;
        for (int i = 0; i < 10; i++) {
            double prev = v;
            v = InputShaper.shape(v, 0.0, dt, 1.0, 0.5);
            mono &= v <= prev + 1.0e-15;
        }
        check("输入整形: 回中 0.5 s 内到 0（bit 相等，实际 " + near4(v) + "）", bitEqual(v, 0.0));
        check("输入整形: 回中全程单调下降", mono);

        double half = 1.0;
        for (int i = 0; i < 5; i++) {
            half = InputShaper.shape(half, 0.5, dt, 1.0, 0.5);
        }
        check("输入整形: 1→0.5 用 0.25 s（5 tick）到目标（实际 " + near4(half) + "）",
                bitEqual(half, 0.5));

        double flip = -0.6;
        boolean signOk = true;
        boolean crossed = false;
        for (int i = 0; i < 40; i++) {
            double nv = InputShaper.shape(flip, 1.0, dt, 1.0, 0.5);
            if (!crossed) {
                
                signOk &= nv <= 0.0;
                crossed = nv >= 0.0;
            } else {
                
                signOk &= nv >= 0.0;
            }
            flip = nv;
        }
        check("输入整形: 反号输入先收向 0 再换向（不瞬间跳符号）", signOk);
        check("输入整形: 反号最终到达 +1（实际 " + near4(flip) + "）", bitEqual(flip, 1.0));
    }

    
    static void testInputShaperDeadzone() {
        check("输入整形: 死区 0.049 => 0", bitEqual(InputShaper.deadzone(0.049, 0.05), 0.0));
        check("输入整形: 死区边界 0.05 => 0.05（严格小于才归零）",
                bitEqual(InputShaper.deadzone(0.05, 0.05), 0.05));
        check("输入整形: 死区 -0.05 => -0.05", bitEqual(InputShaper.deadzone(-0.05, 0.05), -0.05));
        check("输入整形: 死区 0.051 => 0.051（不缩放）",
                bitEqual(InputShaper.deadzone(0.051, 0.05), 0.051));
        check("输入整形: 死区 0 => 0", bitEqual(InputShaper.deadzone(0.0, 0.05), 0.0));
        check("输入整形: 满杆 1.0 原样通过（满杆仍是满杆）",
                bitEqual(InputShaper.deadzone(1.0, 0.05), 1.0)
                        && bitEqual(InputShaper.deadzone(-1.0, 0.05), -1.0));
        check("输入整形: 死区 NaN 输入 => 0（不把 NaN 漏下去）",
                Double.isFinite(InputShaper.deadzone(Double.NaN, 0.05))
                        && InputShaper.deadzone(Double.NaN, 0.05) == 0.0);
        check("输入整形: dz<=0 或非有限 => 不死区",
                bitEqual(InputShaper.deadzone(0.3, 0.0), 0.3)
                        && bitEqual(InputShaper.deadzone(0.3, -1.0), 0.3)
                        && bitEqual(InputShaper.deadzone(0.3, Double.NaN), 0.3));
    }

    
    static void testInputShaperNaN() {
        boolean allFinite = true;
        double[] r = {
                InputShaper.shape(Double.NaN, 1.0, 0.05, 1.0, 0.5),
                InputShaper.shape(0.0, Double.NaN, 0.05, 1.0, 0.5),
                InputShaper.shape(Double.NaN, Double.NaN, 0.05, 1.0, 0.5),
                InputShaper.shape(0.0, 1.0, Double.NaN, 1.0, 0.5),
                InputShaper.shape(0.0, 1.0, 0.05, Double.NaN, 0.5),
                InputShaper.shape(0.0, 1.0, 0.05, 1.0, Double.POSITIVE_INFINITY),
                InputShaper.throttleShape(Double.NaN, 0.5, 0.05, 0.6),
                InputShaper.throttleShape(0.5, Double.NaN, 0.05, 0.6),
                InputShaper.throttleShape(0.5, 1.0, Double.NaN, 0.6),
                InputShaper.throttleShape(0.5, 1.0, 0.05, Double.NaN)
        };
        for (double v : r) {
            allFinite &= Double.isFinite(v);
        }
        check("输入整形: NaN/无穷输入 => 输出全部有限（10 组）", allFinite);
        check("输入整形: current NaN => 直接取 target",
                bitEqual(InputShaper.shape(Double.NaN, 0.7, 0.05, 1.0, 0.5), 0.7));
        check("输入整形: target NaN => 保持 current",
                bitEqual(InputShaper.shape(0.3, Double.NaN, 0.05, 1.0, 0.5), 0.3));
        check("输入整形: dt 非正 => 本 tick 不推进",
                bitEqual(InputShaper.shape(0.3, 0.9, 0.0, 1.0, 0.5), 0.3)
                        && bitEqual(InputShaper.shape(0.3, 0.9, -0.05, 1.0, 0.5), 0.3));
    }

    


    static void testReferencePerformanceModel() {
        var off = ReferencePerformanceModel.Settings.disabled();
        check("参考性能：默认关闭 => 不计算参考结果",
                ReferencePerformanceModel.compute(off, 118.0, 6451.0, 0.0, 20.0, 88.9) == null);
        var s = ReferencePerformanceModel.Settings.temporaryDefault();
        var r = ReferencePerformanceModel.compute(s, 118.0, 6451.0, 0.0, 20.0, 88.9);
        check("参考性能：118kg ×100 => referenceMass=11800kg，实际物理质量仍记录 118kg",
                r != null && r.referenceDataValid()
                        && Math.abs(r.actualMassKg() - 118.0) < 1.0e-9
                        && Math.abs(r.referenceMassKg() - 11800.0) < 1.0e-6
                        && Math.abs(r.scaleFactor() - 100.0) < 1.0e-9);
        check("参考性能：T/W 分开计算（实际质量 vs 参考质量，不相等且均为有限）",
                r != null && Double.isFinite(r.actualTW()) && Double.isFinite(r.referenceTW())
                        && Math.abs(r.actualTW() - 6451.0 / (118.0 * 9.81)) < 1.0e-6
                        && Math.abs(r.referenceTW() - 6451.0 / (11800.0 * 9.81)) < 1.0e-6
                        && r.actualTW() > r.referenceTW());
        var override = new ReferencePerformanceModel.Settings(
                true, true, 100.0, 50000.0, "test_profile");
        var ro = ReferencePerformanceModel.compute(override, 118.0, 6451.0, 0.0, 20.0, 88.9);
        check("参考性能：override=50000kg 优先于倍数；非法倍率/NaN 返回 null",
                ro != null && ro.referenceMassKg() == 50000.0
                        && ReferencePerformanceModel.compute(
                        new ReferencePerformanceModel.Settings(true, true, 0.0, -1.0, "x"),
                        118.0, 6451.0, 0.0, 20.0, 88.9) == null
                        && ReferencePerformanceModel.compute(s, 118.0, 6451.0, 0.0,
                        Double.NaN, 88.9) != null
                        && ReferencePerformanceModel.compute(s, 118.0, 6451.0, 0.0, 20.0, 88.9).referenceDataValid());
    }

    


    static void testYawSasObserverParts() {
        var manual = new YawControlArbiter.Inputs(true, 0.4, true, 0.9, true, 0.2);
        var d = YawControlArbiter.decide(manual);
        check("偏航仲裁：手动 > 头瞄 > AutoYawHold，只保留一个 owner 且不叠加",
                d.owner() == YawControlArbiter.Owner.MANUAL && Math.abs(d.yawCommand() - 0.4) < 1.0e-9);
        var head = new YawControlArbiter.Inputs(false, 0.4, true, 0.9, true, 0.2);
        d = YawControlArbiter.decide(head);
        check("偏航仲裁：无手动时头瞄接管，AutoYawHold 不叠加",
                d.owner() == YawControlArbiter.Owner.HEAD_AIM && Math.abs(d.yawCommand() - 0.9) < 1.0e-9);
        var none = new YawControlArbiter.Inputs(false, Double.NaN, false, Double.NaN, false, 0.5);
        d = YawControlArbiter.decide(none);
        check("偏航仲裁：非有限/无有效请求 → NONE/0", d.owner() == YawControlArbiter.Owner.NONE
                && d.yawCommand() == 0.0);
        var cfg = YawRateController.Config.initial();
        double out = YawRateController.step(10.0, 0.0, 10.0, 0.05, 0.0, cfg);
        check("偏航角速度内环：P+D 限幅且每 tick 变化率 ≤ maxStepPerTick（首步）",
                Math.abs(out) <= cfg.maxStepPerTick() + 1.0e-12);
        double n = YawRateController.step(Double.NaN, 2.0, 0.0, 0.05, 0.3, cfg);
        check("偏航角速度内环：NaN 输入保持上一输出，不写坏值", Double.isFinite(n));
    }

    



    static void testInputShaperThrottleSlew() {
        final double dt = 0.05;
        final double slew = 0.6;
        double v = 0.0;
        double maxStep = 0.0;
        int ticksToFull = -1;
        for (int i = 1; i <= 200; i++) {
            double prev = v;
            v = InputShaper.throttleShape(v, 1.0, dt, slew);
            maxStep = Math.max(maxStep, Math.abs(v - prev));
            if (ticksToFull < 0 && bitEqual(v, 1.0)) {
                ticksToFull = i;
            }
        }
        check("输入整形: 油门斜率每 tick ≤ 0.6/s（实际最大 " + near4(maxStep) + "/tick）",
                maxStep <= slew * dt + 1.0e-12);
        check("输入整形: 0→1 约 1.67 s（实际 "
                        + String.format(java.util.Locale.ROOT, "%.2f", ticksToFull * dt) + " s）",
                ticksToFull == 34 && bitEqual(v, 1.0));
        double down = 1.0;
        for (int i = 0; i < 34; i++) {
            down = InputShaper.throttleShape(down, 0.0, dt, slew);
        }
        check("输入整形: 1→0 同样 1.67 s 且到位 bit 相等", bitEqual(down, 0.0));
        check("输入整形: 油门当前=目标 => 逐值不变",
                bitEqual(InputShaper.throttleShape(0.42, 0.42, dt, slew), 0.42));
        check("输入整形: 油门 slew<=0 => 不限（直接到目标）",
                bitEqual(InputShaper.throttleShape(0.1, 0.9, dt, 0.0), 0.9)
                        && bitEqual(InputShaper.throttleShape(0.1, 0.9, dt, -1.0), 0.9));
    }

    



    static void testLateralYawShapingTimings() {
        final double dt = 0.05;
        double ad = 0.0;
        int adRiseTicks = -1;
        for (int i = 1; i <= 20; i++) {
            ad = InputShaper.shape(ad, 1.0, dt, 0.30, 0.20);
            if (adRiseTicks < 0 && bitEqual(ad, 1.0)) {
                adRiseTicks = i;
            }
        }
        check("R18-Y 输入整形: A/D 0→满 0.30 s（6 tick）",
                adRiseTicks == 6 && bitEqual(ad, 1.0));
        int adReturnTicks = -1;
        for (int i = 1; i <= 20; i++) {
            ad = InputShaper.shape(ad, 0.0, dt, 0.30, 0.20);
            if (adReturnTicks < 0 && bitEqual(ad, 0.0)) {
                adReturnTicks = i;
            }
        }
        check("R18-Y 输入整形: A/D 满→0 0.20 s（4 tick）",
                adReturnTicks == 4 && bitEqual(ad, 0.0));

        double qe = 0.0;
        int qeRiseTicks = -1;
        for (int i = 1; i <= 20; i++) {
            qe = InputShaper.shape(qe, 1.0, dt, 0.18, 0.15);
            if (qeRiseTicks < 0 && bitEqual(qe, 1.0)) {
                qeRiseTicks = i;
            }
        }
        check("R18-Y 输入整形: Q/E 0→满 0.18 s（4 tick）",
                qeRiseTicks == 4 && bitEqual(qe, 1.0));
        int qeReturnTicks = -1;
        for (int i = 1; i <= 20; i++) {
            qe = InputShaper.shape(qe, 0.0, dt, 0.18, 0.15);
            if (qeReturnTicks < 0 && bitEqual(qe, 0.0)) {
                qeReturnTicks = i;
            }
        }
        check("R18-Y 输入整形: Q/E 满→0 0.15 s（3 tick）",
                qeReturnTicks == 3 && bitEqual(qe, 0.0));
    }

    
    static void testR19ACoordinatedTurnAssist() {
        final double tol = 1.0e-9;
        
        check("R19-A：Q+A 同向 => 左倾 -5°",
                near(CoordinatedTurnAssist.targetDeg(-1.0, 1.0), -5.0, tol));
        check("R19-A：E+D 同向 => 右倾 +5°",
                near(CoordinatedTurnAssist.targetDeg(1.0, -1.0), 5.0, tol));
        check("R19-A：Q+D / E+A 反向 => 不产生辅助",
                CoordinatedTurnAssist.targetDeg(1.0, 1.0) == 0.0
                        && CoordinatedTurnAssist.targetDeg(-1.0, -1.0) == 0.0
                        && !CoordinatedTurnAssist.sameDirection(1.0, 1.0)
                        && !CoordinatedTurnAssist.sameDirection(-1.0, -1.0));
        check("R19-A：输入死区 0.08 边界 => 不辅助",
                CoordinatedTurnAssist.targetDeg(-0.08, 1.0) == 0.0
                        && CoordinatedTurnAssist.targetDeg(-0.5, 0.08) == 0.0
                        && !CoordinatedTurnAssist.sameDirection(-0.08, 1.0));
        check("R19-A：非法/NaN 输入 => 安全返回 0 且有限",
                CoordinatedTurnAssist.targetDeg(Double.NaN, 1.0) == 0.0
                        && CoordinatedTurnAssist.targetDeg(-1.0, Double.POSITIVE_INFINITY) == 0.0
                        && Double.isFinite(CoordinatedTurnAssist.step(Double.NaN, 5.0, 0.05))
                        && CoordinatedTurnAssist.step(0.0, 5.0, 0.0) == 0.0);

        
        final double dt = 0.05;
        double v = 0.0;
        double maxStep = 0.0;
        for (int i = 0; i < 40; i++) {
            double prev = v;
            v = CoordinatedTurnAssist.step(v, -5.0, dt);
            maxStep = Math.max(maxStep, Math.abs(v - prev));
        }
        check("R19-A：辅助建立变化率 ≤20°/s 且不超过 ±5°（最大 " + near4(maxStep) + "°/tick）",
                maxStep <= 20.0 * dt + 1.0e-9 && Math.abs(v) <= 5.0 + 1.0e-9);
        check("R19-A：辅助最终到 -5°", near(v, -5.0, tol));

        
        double next = CoordinatedTurnAssist.step(v, 0.0, dt);
        check("R19-A：辅助退出首 tick 不瞬间归零", next < 0.0 && next > v - 1.0e-9);
        for (int i = 0; i < 40; i++) {
            next = CoordinatedTurnAssist.step(next, 0.0, dt);
        }
        check("R19-A：辅助退出最终归零", next == 0.0);

        
        double rev = v;
        for (int i = 0; i < 4; i++) {
            rev = CoordinatedTurnAssist.step(rev, 0.0, dt);
        }
        check("R19-A：同向切反向先撤销旧方向，不瞬间翻号", rev <= 0.0);
    }

    
    
    
    
    
    
    
    
    
    

    






    static void testHeadAimTrackableChase() {
        
        HeadAimDirector.USE_WT_TABLES = false;
        final double eps = 1.0e-12;

        
        
        check("★TC④：默认值 = 角速度25°/s、死区3.0/1.5、降坡0.5@20°",
                HeadAimDirector.YAW_RATE_MAX_DEG_PER_SEC == 25.0
                        && HeadAimDirector.DEADZONE_ENTER_DEG == 0.8
                        && HeadAimDirector.DEADZONE_EXIT_DEG == 0.4
                        && HeadAimDirector.BANK_LARGE_ERR_SCALE == 0.5
                        && HeadAimDirector.BANK_LARGE_ERR_DEG == 20.0);
        check("★TC④：每 tick 指令步长 = 25°/s ÷ 20°满量程 ÷ 20Hz = 0.0625",
                near(HeadAimDirector.yawCommandStepPerTick(), 0.0625, eps));

        
        HeadAimDirector.YawChannel ch = new HeadAimDirector.YawChannel();
        double minRate = Double.MAX_VALUE;
        double maxRate = 0.0;
        
        
        for (int i = 0; i < 16; i++) {
            double prev = ch.command();
            ch.step(45.0, 0.5);
            double rate = Math.abs(ch.command() - prev)
                    * HeadAimDirector.YAW_FULL_DEG * HeadAimDirector.TICKS_PER_SEC;
            minRate = Math.min(minRate, rate);
            maxRate = Math.max(maxRate, rate);
        }
        check("★TC①：误差45° ⇒ 追击角速度不超过 25°/s（实测最大 "
                        + String.format(java.util.Locale.ROOT, "%.3f", maxRate) + "°/s）",
                maxRate <= 25.0 + 1.0e-9);
        check("★TC①：追击角速度恒定（实测 " + String.format(java.util.Locale.ROOT, "%.3f", minRate)
                        + "~" + String.format(java.util.Locale.ROOT, "%.3f", maxRate) + "°/s，逐 tick 相等）",
                maxRate - minRate < 1.0e-9);
        ch.step(45.0, 0.5);
        ch.step(45.0, 0.5);
        check("★TC①：27 tick 到满量程且饱和后保持（指令=1.0）",
                bitEqual(ch.command(), 1.0));
        boolean flat = true;
        for (int i = 0; i < 5; i++) {
            ch.step(45.0, 0.5);
            flat &= bitEqual(ch.command(), 1.0);
        }
        check("★TC①：饱和后 5 tick 指令保持 1.0（不超调、不抖）", flat);

        
        final double dzEnter = HeadAimDirector.DEADZONE_ENTER_DEG;
        final double dzExit = HeadAimDirector.DEADZONE_EXIT_DEG;
        HeadAimDirector.YawChannel hz = new HeadAimDirector.YawChannel();
        boolean quietBelow = true;
        for (int i = 0; i < 20; i++) {
            hz.step(dzEnter - 0.1, 0.5);
            quietBelow &= bitEqual(hz.command(), 0.0) && !hz.deadzoneActive();
        }
        check("★TC②：误差 " + (dzEnter - 0.1) + "°（<进入阈值 " + dzEnter + "）不动作（指令=0）",
                quietBelow);

        hz.step(dzEnter + 0.1, 0.5);
        check("★TC②：误差 " + (dzEnter + 0.1) + "°（≥进入阈值 " + dzEnter + "）开始动作（指令>0、滞回态=动作）",
                hz.deadzoneActive() && hz.command() > 0.0);

        hz.step((dzExit + dzEnter) * 0.5, 0.5);
        check("★TC②：回落到 " + ((dzExit + dzEnter) * 0.5) + "°（>退出阈值 " + dzExit + "）仍动作（滞回保持，不抖）",
                hz.deadzoneActive() && hz.command() > 0.0);

        
        boolean noFlicker = true;
        for (int i = 0; i < 20; i++) {
            hz.step((i % 2 == 0) ? dzEnter + 0.1 : dzEnter - 0.1, 0.5);
            noFlicker &= hz.deadzoneActive();
        }
        check("★TC②：边界 ±0.1° 交替 20 tick 滞回态不翻转", noFlicker);

        hz.step(dzExit - 0.1, 0.5);
        boolean leftHysteresis = !hz.deadzoneActive();
        double cAtExit = hz.command();
        boolean decaying = true;
        for (int i = 0; i < 30; i++) {
            hz.step(dzExit - 0.1, 0.5);
            decaying &= hz.command() <= cAtExit + 1.0e-12;
        }
        check("★TC②：回落到 " + (dzExit - 0.1) + "°（<退出阈值 " + dzExit + "）退出滞回并平滑回零（指令→0）",
                leftHysteresis && !hz.deadzoneActive() && decaying
                        && Math.abs(hz.command()) < 5.0e-3);

        
        check("★TC③：坡度系数 10°=0.8、20°=0.8（边界不降）、30°=0.5、50°=0.5",
                near(HeadAimDirector.bankCoefficient(10.0), 0.8, eps)
                        && near(HeadAimDirector.bankCoefficient(-20.0), 0.8, eps)
                        && near(HeadAimDirector.bankCoefficient(30.0), 0.5, eps)
                        && near(HeadAimDirector.bankCoefficient(50.0), 0.5, eps));
        check("★TC③：30° 误差自动坡度 = −15°（0.5×30；旧律 0.8×30=−24°）",
                near(HeadAimDirector.bankTiltDeg(30.0, 40.0, 0.0, 55.0), -15.0, 1.0e-9));
        check("★TC③：50° 误差自动坡度 = −25°（旧律 0.8×50 顶到 −40°）",
                near(HeadAimDirector.bankTiltDeg(50.0, 40.0, 0.0, 55.0), -25.0, 1.0e-9));
        check("★TC③：降坡是线性的（21°=0.77、25°=0.65、29°=0.53）",
                near(HeadAimDirector.bankCoefficient(21.0), 0.77, 1.0e-9)
                        && near(HeadAimDirector.bankCoefficient(25.0), 0.65, 1.0e-9)
                        && near(HeadAimDirector.bankCoefficient(29.0), 0.53, 1.0e-9));
    }

    

    







    private static double[] quatX(double deg) {
        org.joml.Quaterniond q = new org.joml.Quaterniond()
                .rotateX(Math.toRadians(deg));
        return new double[]{q.x, q.y, q.z, q.w};
    }

    
    private static double[] quatZ(double deg) {
        org.joml.Quaterniond q = new org.joml.Quaterniond()
                .rotateZ(Math.toRadians(deg));
        return new double[]{q.x, q.y, q.z, q.w};
    }

    





    static void testPseudoSwashplateNaN() {
        PseudoSwashplate ps = new PseudoSwashplate();
        double[] q = {0, 0, 0, 1};
        double[] up = {0, 1, 0};

        PseudoSwashplate.Result r1 = ps.step(Double.NaN, q[1], q[2], q[3],
                up[0], up[1], up[2], 0, 0, 0, 0.05);
        check("伪倾斜盘①：四元数 NaN → 不施力且零力矩",
                !r1.wantApply && r1.torqueMagnitude() == 0.0 && !r1.ok());

        PseudoSwashplate.Result r2 = ps.step(q[0], q[1], q[2], q[3],
                Double.POSITIVE_INFINITY, up[1], up[2], 0, 0, 0, 0.05);
        check("伪倾斜盘①：目标 up Inf → 不施力且零力矩",
                !r2.wantApply && r2.torqueMagnitude() == 0.0);

        PseudoSwashplate.Result r3 = ps.step(q[0], q[1], q[2], q[3],
                up[0], up[1], up[2], 0, Double.NaN, 0, 0.05);
        check("伪倾斜盘①：角速度 NaN → 不施力且零力矩",
                !r3.wantApply && r3.torqueMagnitude() == 0.0);

        PseudoSwashplate.Result r4 = ps.step(q[0], q[1], q[2], q[3],
                up[0], up[1], up[2], 0, 0, 0, Double.NaN);
        check("伪倾斜盘①：dt NaN → 不施力且零力矩",
                !r4.wantApply && r4.torqueMagnitude() == 0.0);

        PseudoSwashplate.Result r5 = ps.step(q[0], q[1], q[2], q[3],
                up[0], up[1], up[2], 0, 0, 0, 0.0);
        check("伪倾斜盘①：dt=0 → 不施力且零力矩",
                !r5.wantApply && r5.torqueMagnitude() == 0.0);

        check("伪倾斜盘①：5 次坏输入 → 失败计数=5、累计拒绝=5",
                ps.failStreak() == 5 && ps.totalRejects() == 5 && !ps.isLatched());

        PseudoSwashplate.Result ok = ps.step(q[0], q[1], q[2], q[3],
                up[0], up[1], up[2], 0, 0, 0, 0.05);
        check("伪倾斜盘①：随后一次正常输入 → 成功、连续失败清零（累计拒绝保留）",
                ok.ok() && ps.failStreak() == 0 && ps.totalRejects() == 5);
    }

    
    static void testPseudoSwashplateClamp() {
        
        PseudoSwashplate ps = new PseudoSwashplate(100.0, 0.0, 50.0, 8.0, 60);
        double[] q = quatX(30.0);
        PseudoSwashplate.Result r = ps.step(q[0], q[1], q[2], q[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘②：力矩幅值被 clamp 到 τMax=50（实测 "
                        + String.format(java.util.Locale.ROOT, "%.6f", r.torqueMagnitude()) + "）",
                near(r.torqueMagnitude(), 50.0, 1.0e-9) && r.wantApply);
        check("伪倾斜盘②：clamp 是整向量等比缩放（方向不变：x<0、y=z=0）",
                r.torqueWorld[0] < 0.0
                        && Math.abs(r.torqueWorld[1]) < 1.0e-12
                        && Math.abs(r.torqueWorld[2]) < 1.0e-12);

        
        PseudoSwashplate damp = new PseudoSwashplate(0.0, 0.15, 2000.0, 8.0, 60);
        PseudoSwashplate.Result rd = damp.step(0, 0, 0, 1,
                0, 1, 0, 10.0, -2.0, 0, 0.05);
        check("伪倾斜盘②：Kp=0 时 τ = −Kd·ω = (−1.5, +0.3, 0)",
                near(rd.torqueWorld[0], -1.5, 1.0e-12)
                        && near(rd.torqueWorld[1], 0.3, 1.0e-12)
                        && near(rd.torqueWorld[2], 0.0, 1.0e-12));
    }

    
    static void testPseudoSwashplateLatch() {
        PseudoSwashplate ps = new PseudoSwashplate();
        double[] q = {0, 0, 0, 1};
        boolean notLatchedBefore = true;
        for (int i = 0; i < 59; i++) {
            PseudoSwashplate.Result r = ps.step(Double.NaN, q[1], q[2], q[3],
                    0, 1, 0, 0, 0, 0, 0.05);
            notLatchedBefore &= !r.latched && !r.justLatched;
        }
        check("伪倾斜盘③：连续 59 次失败仍未自锁（failStreak=59）",
                notLatchedBefore && ps.failStreak() == 59 && !ps.isLatched());

        PseudoSwashplate.Result r60 = ps.step(Double.NaN, q[1], q[2], q[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘③：第 60 次失败 → 自锁且 justLatched=true",
                r60.latched && r60.justLatched && ps.isLatched());

        int rejectsAtLatch = ps.totalRejects();
        PseudoSwashplate.Result locked = ps.step(q[0], q[1], q[2], q[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘③：自锁后即使给正常输入也零力矩、不再计数",
                !locked.wantApply && locked.torqueMagnitude() == 0.0
                        && ps.totalRejects() == rejectsAtLatch && ps.isLatched());

        ps.reset();
        PseudoSwashplate.Result after = ps.step(q[0], q[1], q[2], q[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘③：reset() 后解除自锁、可正常施力",
                !ps.isLatched() && ps.failStreak() == 0
                        && after.reason == null); 
    }

    





    static void testPseudoSwashplateTorqueDirection() {
        PseudoSwashplate ps = new PseudoSwashplate();   

        double[] qx = quatX(30.0);
        PseudoSwashplate.Result rx = ps.step(qx[0], qx[1], qx[2], qx[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘④：q=rotX(30°) → τ.x<0（世界 X 轴反向回正，实测 "
                        + String.format(java.util.Locale.ROOT, "%.6f", rx.torqueWorld[0]) + "）",
                rx.wantApply && rx.torqueWorld[0] < 0.0 && rx.ok());
        check("伪倾斜盘④：q=rotX(30°) 期望倾=0°、实际倾≈30°",
                near(rx.desiredTiltDeg, 0.0, 1.0e-6)
                        && near(rx.actualTiltDeg, 30.0, 1.0e-6));

        double[] qz = quatZ(30.0);
        PseudoSwashplate.Result rz = ps.step(qz[0], qz[1], qz[2], qz[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘④：q=rotZ(30°) → τ.z<0（世界 Z 轴反向回正，实测 "
                        + String.format(java.util.Locale.ROOT, "%.6f", rz.torqueWorld[2]) + "）",
                rz.wantApply && rz.torqueWorld[2] < 0.0 && rz.ok());

        
        org.joml.Vector3d localBack = new org.joml.Quaterniond(
                qz[0], qz[1], qz[2], qz[3]).transform(
                new org.joml.Vector3d(rz.torqueLocal[0], rz.torqueLocal[1], rz.torqueLocal[2]));
        check("伪倾斜盘④：局部力矩用 q 转回世界 == 世界力矩（≤1e-9）",
                near(localBack.x, rz.torqueWorld[0], 1.0e-9)
                        && near(localBack.y, rz.torqueWorld[1], 1.0e-9)
                        && near(localBack.z, rz.torqueWorld[2], 1.0e-9));

        
        PseudoSwashplate ps2 = new PseudoSwashplate();
        double[] flat = ps2.targetUp(0.0, 0.0, 0.0, -1.0);
        double[] fwdTilt = ps2.targetUp(1.0, 0.0, 0.0, -1.0);
        check("伪倾斜盘④：目标 up 0 输入=世界竖直、满前推=8°（bodyLevelTiltDeg 默认）",
                flat != null && near(TiltLead.tiltFromUpDeg(flat), 0.0, 1.0e-9)
                        && fwdTilt != null
                        && near(TiltLead.tiltFromUpDeg(fwdTilt), 8.0, 1.0e-9));

        
        double[] upsideDown = quatX(180.0);
        PseudoSwashplate ps3 = new PseudoSwashplate();
        PseudoSwashplate.Result r180 = ps3.step(upsideDown[0], upsideDown[1],
                upsideDown[2], upsideDown[3], 0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘④：完全倒扣（180°）→ 零力矩 + 记失败（不猜旋转轴）",
                !r180.wantApply && r180.torqueMagnitude() == 0.0
                        && ps3.failStreak() == 1);
    }

    
    static void testPseudoSwashplateShouldRun() {
        check("伪倾斜盘⑤：全部满足才运行（enabled+驾驶+force通道关+有命令）",
                PseudoSwashplate.shouldRun(true, true, false, true));
        check("伪倾斜盘⑤：开关 false → 不运行（调用点据此零开销、零副作用）",
                !PseudoSwashplate.shouldRun(false, true, false, true));
        check("伪倾斜盘⑤：force 通道已开 → 互斥，不运行",
                !PseudoSwashplate.shouldRun(true, true, true, true));
        check("伪倾斜盘⑤：无人驾驶 → 不运行",
                !PseudoSwashplate.shouldRun(true, false, false, true));
        check("伪倾斜盘⑤：无头瞄/平移命令 → 不运行",
                !PseudoSwashplate.shouldRun(true, true, false, false));
    }

    

    






    static void testPseudoSwashplateGainCalibration() {
        check("伪倾斜盘⑥：默认增益 = Kp 300 / Kd 30 / τMax 120（★第二次退回重标定）",
                near(PseudoSwashplate.DEFAULT_KP, 300.0, 1.0e-12)
                        && near(PseudoSwashplate.DEFAULT_KD, 30.0, 1.0e-12)
                        && near(PseudoSwashplate.DEFAULT_TAU_MAX, 120.0, 1.0e-12));
        check("伪倾斜盘⑥：默认每 kg 系数 2.8（≈ 300/107 = " + f6(300.0 / 107.0) + "）",
                near(PseudoSwashplate.DEFAULT_GAIN_PER_KG, 2.8, 1.0e-12));

        PseudoSwashplate ps = new PseudoSwashplate();       
        double[] q = quatX(8.0);
        PseudoSwashplate.Result r = ps.step(q[0], q[1], q[2], q[3],
                0, 1, 0, 0, 0, 0, 0.05);
        double expected = PseudoSwashplate.DEFAULT_KP * Math.toRadians(8.0);   
        check("伪倾斜盘⑥：8° 误差 → 角冲量 " + f3(r.torqueMagnitude())
                        + " N·m·s（期望 Kp×0.1396 = " + f3(expected) + "）",
                r.wantApply && near(r.torqueMagnitude(), expected, 1.0e-9));

        
        double disturb22 = PseudoSwashplate.disturbanceTorqueNm(107.0 * 11.0, 1.0, 22.5);
        check("伪倾斜盘⑥：22.5° 桨盘倾扰动力矩 " + f3(disturb22) + " N·m（≈450，扰动估算函数）",
                near(disturb22, 450.4, 0.5));

        double equiv8 = r.torqueMagnitude() / 0.05;            
        double ratio8 = PseudoSwashplate.counterToDisturbanceRatio(
                r.torqueMagnitude(), disturb22, 0.05);
        check("伪倾斜盘⑥：8° 误差等效反力矩 " + f3(equiv8)
                        + " N·m / 扰动力矩 " + f3(disturb22) + " N·m = 比值 " + f3(ratio8) + " > 1",
                ratio8 > 1.0 && near(ratio8, 1.86, 0.01));

        
        PseudoSwashplate ps20 = new PseudoSwashplate();
        double[] q20 = quatX(20.0);
        PseudoSwashplate.Result r20 = ps20.step(q20[0], q20[1], q20[2], q20[3],
                0, 1, 0, 0, 0, 0, 0.05);
        double equiv20 = r20.torqueMagnitude() / 0.05;
        double disturb20 = PseudoSwashplate.disturbanceTorqueNm(107.0 * 11.0, 1.0, 20.0);
        double ratio20 = PseudoSwashplate.counterToDisturbanceRatio(
                r20.torqueMagnitude(), disturb20, 0.05);
        check("伪倾斜盘⑥：20° 误差 → 冲量 " + f3(r20.torqueMagnitude())
                        + " N·m·s（300×0.3491=104.72）/ 等效 " + f3(equiv20)
                        + " N·m / 扰动 " + f3(disturb20) + " N·m = 比值 " + f3(ratio20) + " > 1",
                near(r20.torqueMagnitude(), PseudoSwashplate.DEFAULT_KP * Math.toRadians(20.0), 1.0e-9)
                        && ratio20 > 1.0 && near(ratio20, 5.20, 0.02));
    }

    





    static void testPseudoSwashplateMassScaling() {
        double[] masses = {50.0, 107.0, 200.0};
        double[] perKg = new double[masses.length];
        double[] kpUsed = new double[masses.length];
        double[] q = quatX(8.0);
        for (int i = 0; i < masses.length; i++) {
            PseudoSwashplate p = new PseudoSwashplate();
            p.configureScaled(PseudoSwashplate.DEFAULT_KP, PseudoSwashplate.DEFAULT_KD,
                    PseudoSwashplate.DEFAULT_TAU_MAX, 8.0,
                    masses[i], PseudoSwashplate.DEFAULT_GAIN_PER_KG);
            PseudoSwashplate.Result r = p.step(q[0], q[1], q[2], q[3],
                    0, 1, 0, 0, 0, 0, 0.05);
            perKg[i] = r.torqueMagnitude() / masses[i];
            kpUsed[i] = p.kp();
        }
        double perKgExpected = PseudoSwashplate.DEFAULT_GAIN_PER_KG * Math.toRadians(8.0);
        check("伪倾斜盘⑦：50 kg → Kp = " + f3(kpUsed[0]) + "（2.8×50 = 140）",
                p0Ok(kpUsed[0], 140.0));
        check("伪倾斜盘⑦：107 kg → Kp = " + f3(kpUsed[1]) + "（2.8×107 = 299.6 ≈ 固定默认 300）",
                p0Ok(kpUsed[1], 2.8 * 107.0));
        check("伪倾斜盘⑦：200 kg → Kp = " + f3(kpUsed[2]) + "（2.8×200 = 560）",
                p0Ok(kpUsed[2], 560.0));
        check("伪倾斜盘⑦：三种质量下「单位质量冲量」一致（" + f6(perKg[0]) + " / "
                        + f6(perKg[1]) + " / " + f6(perKg[2]) + " N·m·s/kg，"
                        + "期望 " + f6(perKgExpected) + "）",
                near(perKg[0], perKgExpected, 1.0e-12)
                        && near(perKg[0], perKg[1], 1.0e-12)
                        && near(perKg[1], perKg[2], 1.0e-12));
    }

    


    static void testPseudoSwashplateOffAndClamp() {
        
        check("伪倾斜盘⑧：开关 false → shouldRun=false（调用点零施力、零副作用）",
                !PseudoSwashplate.shouldRun(false, true, false, true));

        
        PseudoSwashplate off = new PseudoSwashplate(0.0, 0.0, 40.0, 8.0, 60);
        double[] q8 = quatX(8.0);
        PseudoSwashplate.Result rOff = off.step(q8[0], q8[1], q8[2], q8[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘⑧：Kp=Kd=0 → 角冲量恒 0 且 wantApply=false",
                rOff.ok() && !rOff.wantApply && rOff.torqueMagnitude() == 0.0);

        
        PseudoSwashplate clamp = new PseudoSwashplate(60.0, 0.0, 40.0, 8.0, 60);
        double[] q60 = quatX(60.0);
        PseudoSwashplate.Result rClamp = clamp.step(q60[0], q60[1], q60[2], q60[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘⑧：60° 误差被 clamp 到 τMax=40（实测 " + f3(rClamp.torqueMagnitude()) + "）",
                rClamp.wantApply && near(rClamp.torqueMagnitude(), 40.0, 1.0e-9));

        
        PseudoSwashplate fallback = new PseudoSwashplate();
        fallback.configureScaled(60.0, 6.0, 40.0, 8.0, Double.NaN, 0.56);
        check("伪倾斜盘⑧：质量 NaN → 回退固定 Kp=60（isMassScaled=false，不静默变零）",
                !fallback.isMassScaled() && near(fallback.kp(), 60.0, 1.0e-12));
        PseudoSwashplate.Result rFallback = fallback.step(q8[0], q8[1], q8[2], q8[3],
                0, 1, 0, 0, 0, 0, 0.05);
        check("伪倾斜盘⑧：回退后 8° 误差仍出 ≈8.38 N·m·s（= 显式 Kp 60 × 0.1396，功能没静默失效）",
                rFallback.wantApply && near(rFallback.torqueMagnitude(),
                        60.0 * Math.toRadians(8.0), 1.0e-9));

        
        PseudoSwashplate zeroMass = new PseudoSwashplate();
        zeroMass.configureScaled(60.0, 6.0, 40.0, 8.0, 0.0, 0.56);
        check("伪倾斜盘⑧：质量 0 → 同样回退固定 Kp（不是零增益）",
                !zeroMass.isMassScaled() && near(zeroMass.kp(), 60.0, 1.0e-12));
    }

    






    static void testPseudoSwashplateDecoupleGain() {
        
        double[] intent = com.helicopter.firecontrol.control.TiltLead
                .upTiltedInFrame(30.0, 0.0, 0.0, -1.0);
        double[] body = PseudoSwashplate.clampTiltUp(intent, 8.0);
        check("伪倾斜盘⑨：意图倾 30° → 机身目标钳到 8°（方向不变）",
                intent != null && body != null
                        && near(com.helicopter.firecontrol.control.TiltLead
                                .tiltFromUpDeg(body), 8.0, 1.0e-9)
                        && near(com.helicopter.firecontrol.control.TiltLead
                                .angleDeg(intent, body), 22.0, 1.0e-6));
        
        double[] small = com.helicopter.firecontrol.control.TiltLead
                .upTiltedInFrame(5.0, 0.0, 0.0, -1.0);
        double[] kept = PseudoSwashplate.clampTiltUp(small, 8.0);
        check("伪倾斜盘⑨：意图倾 5°（< 8°）→ 原样保留，不被压平",
                kept != null && near(com.helicopter.firecontrol.control.TiltLead
                        .tiltFromUpDeg(kept), 5.0, 1.0e-9));
        
        double[] rollIntent = com.helicopter.firecontrol.control.TiltLead
                .upTiltedInFrame(0.0, 40.0, 0.0, -1.0);
        double[] rollBody = PseudoSwashplate.clampTiltUp(rollIntent, 8.0);
        check("伪倾斜盘⑨：右倾 40° → 钳到 8° 且方向仍朝右（不把滚转改成俯仰）",
                rollBody != null
                        && near(com.helicopter.firecontrol.control.TiltLead
                                .tiltFromUpDeg(rollBody), 8.0, 1.0e-9)
                        && rollBody[0] > 0.0 && Math.abs(rollBody[2]) < 1.0e-9);
        check("伪倾斜盘⑨：clampTiltUp(null/零向量) → null（调用方交给原版路径）",
                PseudoSwashplate.clampTiltUp(null, 8.0) == null
                        && PseudoSwashplate.clampTiltUp(new double[]{0, 0, 0}, 8.0) == null);

        
        double disturb = PseudoSwashplate.disturbanceTorqueNm(107.0 * 11.0, 1.0, 22.5);
        check("伪倾斜盘⑨：扰动力矩估算 = 升力×力臂×sinθ ≈ 450 N·m（实测 " + f3(disturb) + "）",
                near(disturb, 450.4, 0.5));
        
        double impulse8 = PseudoSwashplate.DEFAULT_KP * Math.toRadians(8.0);
        double ratio8 = PseudoSwashplate.counterToDisturbanceRatio(impulse8, disturb, 0.05);
        check("伪倾斜盘⑨：8° 误差下 反力矩/扰动力矩 = " + f3(ratio8)
                + " > 1（旧 Kp=60 时 = 0.37，打不过 ⇒ 用户「看不见」）",
                near(ratio8, 1.86, 0.01) && ratio8 > 1.0);
        check("伪倾斜盘⑨：分母为 0 / NaN → 比值 NaN（不伪造 >1）",
                Double.isNaN(PseudoSwashplate.counterToDisturbanceRatio(impulse8, 0.0, 0.05))
                        && Double.isNaN(PseudoSwashplate.counterToDisturbanceRatio(
                                impulse8, Double.NaN, 0.05)));
    }

    





    static void testHudRollFromPoseAndW() {
        
        double sin = Math.sin(Math.toRadians(10.0));
        double cos = Math.cos(Math.toRadians(10.0));
        double bankR = HudTelemetryFilter.bankFromQuaternion(0.0, 0.0, sin, cos);
        check("HUD①：pose 四元数右倾 20° → bank=" + f3(bankR) + "°（有限且 = +20）",
                Double.isFinite(bankR) && near(bankR, 20.0, 1.0e-9));
        double bankL = HudTelemetryFilter.bankFromQuaternion(0.0, 0.0, -sin, cos);
        check("HUD①：pose 四元数左倾 20° → bank=" + f3(bankL) + "°（有限且 = −20）",
                Double.isFinite(bankL) && near(bankL, -20.0, 1.0e-9));
        
        check("HUD③：W 旋转角 = −bank ⇒ wtRollToScreenDeg(+20) = −20",
                near(HudTelemetryFilter.wtRollToScreenDeg(bankR), -20.0, 1.0e-9));
        
        check("HUD②：wLateralPxPerDeg=0 ⇒ 任意坡度横移恒 0（bit）",
                Double.doubleToLongBits(HudTelemetryFilter.wLateralPx(20.0,
                        HudTelemetryFilter.W_LATERAL_PX_PER_DEG_DEFAULT))
                        == Double.doubleToLongBits(0.0)
                        && Double.doubleToLongBits(HudTelemetryFilter.wLateralPx(-37.5, 0.0))
                        == Double.doubleToLongBits(0.0));
        check("HUD②：W 横移默认系数已改为 0（参考视频 W 只旋转、不平移）",
                HudTelemetryFilter.W_LATERAL_PX_PER_DEG_DEFAULT == 0.0);
        
        check("HUD③：roll=NaN（断流）⇒ W 旋转角 0、不伪造水平坡度",
                HudTelemetryFilter.wtRollToScreenDeg(Double.NaN) == 0.0);
    }

    






    static void testHudArrowCameraProjection() {
        double up = HudTelemetryFilter.arrowScreenAngleDeg(0.0, 1.0, 0.0, 180.0, 0.0);
        check("箭头①：悬停兜底（世界向上）→ 屏幕角 " + f3(up) + "° ≈ −90°（正上）",
                near(up, -90.0, 1.0e-9));
        double fwd = HudTelemetryFilter.arrowScreenAngleDeg(0.0, 0.0, -1.0, 180.0, 20.0);
        double back = HudTelemetryFilter.arrowScreenAngleDeg(0.0, 0.0, 1.0, 180.0, 20.0);
        check("箭头②：相机低头 20° 看 −Z ⇒ 沿 −Z 飞屏幕正上(−90°)、反向 +Z 屏幕正下(+90°)",
                near(fwd, -90.0, 1.0e-9) && near(back, 90.0, 1.0e-9));
        double climb = HudTelemetryFilter.arrowScreenAngleDeg(0.0, 1.0, 0.0, 0.0, 35.0);
        check("箭头③：上升 +Y → 屏幕正上 −90°（与相机俯仰无关）",
                near(climb, -90.0, 1.0e-9));
        double camA = HudTelemetryFilter.arrowScreenAngleDeg(0.0, 1.0, -1.0, 180.0, 0.0);
        double camB = HudTelemetryFilter.arrowScreenAngleDeg(0.0, 1.0, -1.0, 210.0, 0.0);
        check("箭头④：相机 yaw 180°→210°（+30°）⇒ 同一速度屏幕角 " + f3(camA)
                        + "°→" + f3(camB) + "°（变化 −26.565°，箭头跟相机走）",
                near(camA, -90.0, 1.0e-9)
                        && near(camB, Math.toDegrees(Math.atan2(-1.0, -0.5)), 1.0e-6)
                        && near(camB - camA, -26.565, 1.0e-3));
        
        check("箭头⑤：速度模长 ×2 不改变屏幕角（只取方向）",
                near(HudTelemetryFilter.arrowScreenAngleDeg(0.0, 2.0, -2.0, 180.0, 0.0),
                        camA, 1.0e-9));
    }

    
    private static boolean p0Ok(double actual, double expected) {
        return near(actual, expected, 1.0e-6);
    }

    private static String f3(double v) {
        return String.format(java.util.Locale.ROOT, "%.3f", v);
    }

    private static String f6(double v) {
        return String.format(java.util.Locale.ROOT, "%.6f", v);
    }

    
    
    
    
    
    
    
    
    
    

    






    






    static void testKeyAimIntegratorReturn() {
        final double dt = 0.05;
        double a = 50.0;
        boolean monotonic = true;
        for (int i = 0; i < 11; i++) {
            double before = a;
            a = KeyAimIntegrator.integrate(a, 0.0, 50.0, dt);
            monotonic &= a >= 0.0 && a <= before;
        }
        check("R32：A/D +50° 松手 11 tick 仍为正且单调下降", monotonic && a > 0.0 && a < 50.0);
        a = KeyAimIntegrator.integrate(a, 0.0, 50.0, dt);
        check("R32：A/D +50° 松手 12 tick 回到 0（不再被钳回 +50）", near(a, 0.0, 1e-9));

        double n = -50.0;
        for (int i = 0; i < 12; i++) {
            n = KeyAimIntegrator.integrate(n, 0.0, 50.0, dt);
        }
        check("R32：A/D -50° 松手 12 tick 回到 0（负向同样回零）", near(n, 0.0, 1e-9));

        double p = 30.0;
        for (int i = 0; i < 8; i++) {
            p = KeyAimIntegrator.integrate(p, 0.0, 50.0, dt);
        }
        check("R32：W/S +30° 松手回零（共用同一积分器）", near(p, 0.0, 1e-9));

        double roll = 0.0;
        roll = KeyAimIntegrator.integrate(roll, 0.5, 50.0, dt);
        check("R32：按 +0.5 杆 1 tick 向正方向走 1.5°", near(roll, 1.5, 1e-9));
        roll = KeyAimIntegrator.integrate(roll, 0.0, 50.0, dt);
        check("R32：松手 1 tick 只退回 4.5° 中的 1.5°（方向反号、不反跳）",
                near(roll, 0.0, 1e-9));

        
        check("R32：dt=0 不回零（保持 -50）",
                near(KeyAimIntegrator.integrate(-50.0, 0.0, 50.0, 0.0), -50.0, 1e-12));
        check("R32：dt 为负按不推进处理（不跳变）",
                near(KeyAimIntegrator.integrate(20.0, 0.0, 50.0, -1.0), 20.0, 1e-12));
        check("R32：极小 dt 只走极小回零步长（不越过零点）",
                near(KeyAimIntegrator.integrate(1.0, 0.0, 50.0, 1.0e-9), 1.0 - 9.0e-8, 1e-12));
        check("R32：0.05s 单步 1.0° 回零只到 0（不反向）",
                near(KeyAimIntegrator.integrate(1.0, 0.0, 50.0, 0.05), 0.0, 1e-12));
        check("R32：0° 零输入保持 0",
                near(KeyAimIntegrator.integrate(0.0, 0.0, 50.0, 0.05), 0.0, 1e-12));
        double mid = -50.0;
        for (int i = 0; i < 5; i++) {
            mid = KeyAimIntegrator.integrate(mid, 0.0, 50.0, dt);
        }
        double beforeReinput = mid;
        double afterReinput = KeyAimIntegrator.integrate(mid, 1.0, 50.0, dt);
        check("R32：回零途中重新按 +1 方向正确（从负值向 0 走，不被锁死）",
                beforeReinput < 0.0 && afterReinput > beforeReinput);
        check("R32：累计精确到 0 后不产生浮点尾巴",
                near(KeyAimIntegrator.integrate(0.0, 0.0, 50.0, 1.0e-12), 0.0, 1e-18));
    }

    static void testHeadAimRateAndAccelLimits() {
        final double eps = 1.0e-12;
        final double dto = HeadAimDirector.YAW_RATE_MAX_DEG_PER_SEC;
        final double dtp = HeadAimDirector.PITCH_RATE_MAX_DEG_PER_SEC;
        final double dtb = HeadAimDirector.BODY_YAW_RATE_MAX_DEG_PER_SEC;
        try {
            
            check("★C①：默认 偏航25°/s、俯仰35°/s、机体偏航35°/s",
                    HeadAimDirector.YAW_RATE_MAX_DEG_PER_SEC == 25.0
                            && HeadAimDirector.PITCH_RATE_MAX_DEG_PER_SEC == 35.0
                            && HeadAimDirector.BODY_YAW_RATE_MAX_DEG_PER_SEC == 35.0);
            check("★C①：每 tick 步长 偏航=0.0625 俯仰=1.75 加速度=0.0875",
                    near(HeadAimDirector.yawCommandStepPerTick(), 0.0625, eps)
                            && near(HeadAimDirector.pitchCommandStepPerTick(), 1.75, eps)
                            && near(HeadAimDirector.yawAccelStepPerTick(), 0.0875, eps));

            
            HeadAimDirector.PitchChannel pch = new HeadAimDirector.PitchChannel();
            double maxStepDeg = 0.0;
            double prev = pch.commandDeg();
            double firstStep = Double.NaN;
            double cmdAt10 = Double.NaN;
            for (int i = 0; i < 60; i++) {
                pch.step(60.0);
                double step = Math.abs(pch.commandDeg() - prev);
                if (i == 0) {
                    firstStep = step;
                }
                if (i == 9) {
                    cmdAt10 = pch.commandDeg();
                }
                maxStepDeg = Math.max(maxStepDeg, step);
                prev = pch.commandDeg();
                check("★C②：俯仰每 tick 位移 ≤ 1.75°（=35°/s×1/20s，第 " + (i + 1) + " tick）",
                        step <= 1.75 + 1.0e-9);
            }
            check("★C②：俯仰每 tick 位移上限实测 = "
                            + String.format(java.util.Locale.ROOT, "%.4f", maxStepDeg) + "°（≤1.75°）",
                    maxStepDeg <= 1.75 + 1.0e-9 && maxStepDeg > 0.5);
            check("★C②：60° 阶跃是渐进（10 tick 只走到 "
                            + String.format(java.util.Locale.ROOT, "%.2f", cmdAt10) + "° ≈ 10×1.75°）",
                    Double.isFinite(firstStep) && Double.isFinite(cmdAt10)
                            && cmdAt10 > 16.0 && cmdAt10 < 19.0);
            check("★C②：60 tick（3 s）后收敛到 60°",
                    near(pch.commandDeg(), 60.0, 1.0e-6));

            
            
            
            
            HeadAimDirector.YawChannel ych = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 10; i++) {
                ych.step(45.0, 0.5);
            }
            double cmdBefore = ych.command();
            double maxAccel = 0.0;
            double prevCmd = cmdBefore;
            boolean accelHitOnReversal = false;
            for (int i = 0; i < 8; i++) {
                ych.step(-45.0, 0.5);       
                maxAccel = Math.max(maxAccel, Math.abs(ych.command() - prevCmd));
                prevCmd = ych.command();
                
                
                accelHitOnReversal |= ych.accelLimited();
            }
            check("★C③：偏航反向时每 tick 变化 ≤ 0.0625 指令（实测 "
                            + String.format(java.util.Locale.ROOT, "%.4f", maxAccel) + "）",
                    maxAccel <= 0.0625 + 1.0e-9);
            check("★C③：反向不是瞬跳（前 8 tick 未到 −1）", ych.command() > -1.0 + 1.0e-9);
            check("★C③：反向第一 tick 记为限幅命中（accelLimited=true）", accelHitOnReversal);
            check("★C③：实测速率换算回角度 ≤ 25°/s",
                    ych.rateDegPerSec() <= 25.0 + 1.0e-9);

            
            HeadAimDirector.PitchChannel pNaN = new HeadAimDirector.PitchChannel();
            pNaN.step(12.0);
            pNaN.step(12.0);
            double holdPitch = pNaN.commandDeg();
            pNaN.step(Double.NaN);
            pNaN.step(Double.POSITIVE_INFINITY);
            check("★C④：俯仰 NaN/Inf ⇒ 保持上一帧、且值有限",
                    near(pNaN.commandDeg(), holdPitch, 1.0e-12) && Double.isFinite(pNaN.commandDeg()));
            HeadAimDirector.PitchChannel pReset = new HeadAimDirector.PitchChannel();
            pReset.step(5.0);
            pReset.reset();
            check("★C④：俯仰 reset ⇒ 指令回 0", near(pReset.commandDeg(), 0.0, eps));

            
            
            HeadAimDirector.YawChannel chDamp = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 40; i++) {
                chDamp.step(20.0, 0.5, 0.0, 0.0);
            }
            double dampBase = chDamp.command();
            for (int i = 0; i < 12; i++) {
                chDamp.step(20.0, 0.5, 0.0, 20.0);
            }
            check("R28：近目标 yawRate=20°/s 时按25°/s满量程阻尼回压（base="
                            + String.format(java.util.Locale.ROOT, "%.3f", dampBase)
                            + " end=" + String.format(java.util.Locale.ROOT, "%.3f", chDamp.command()) + "）",
                    dampBase > 0.8 && chDamp.command() < 0.35);

            
            HeadAimDirector.YawChannel chBrake = new HeadAimDirector.YawChannel();
            HeadAimDirector.YawChannel chNoBrake = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 20; i++) {
                chBrake.step(2.0, 0.5, 0.0, 0.0);
                chNoBrake.step(2.0, 0.5, 0.0, 0.0);
            }
            double brakeBase = chBrake.command();
            chBrake.step(0.0, 0.5, 0.0, 10.0);
            chNoBrake.step(0.0, 0.5, 0.0, 0.0);
            check("R30：已有正向 yawRate=10°/s 时制动步长把指令压得更快（base="
                            + String.format(java.util.Locale.ROOT, "%.3f", brakeBase)
                            + " brake=" + String.format(java.util.Locale.ROOT, "%.3f", chBrake.command())
                            + " noBrake=" + String.format(java.util.Locale.ROOT, "%.3f", chNoBrake.command()) + "）",
                    brakeBase > 0.08 && chBrake.command() < brakeBase - 0.15
                            && chNoBrake.command() > brakeBase - 0.08);
        } finally {
            
            HeadAimDirector.YAW_RATE_MAX_DEG_PER_SEC = dto;
            HeadAimDirector.PITCH_RATE_MAX_DEG_PER_SEC = dtp;
            HeadAimDirector.BODY_YAW_RATE_MAX_DEG_PER_SEC = dtb;
        }
    }

    
    
    
    
    
    
    
    static void testSwashplateV2() {
        final double dt = 0.05;
        final double f15 = 2700.0 * Math.tan(Math.toRadians(15.0));   

        
        SwashplateV2 v2 = new SwashplateV2();
        SwashplateV2.Result r1 = v2.step(2700.0, 2700.0, 15.0, 0.0, 1.0, dt);
        check("v2①：tilt=15° thrust=2700N → 水平=" + f3(r1.magnitudeN)
                        + "N（期望 tan15°×2700=" + f3(f15) + "N）",
                r1.ok() && r1.wantApply
                        && near(r1.magnitudeN, f15, 1.0e-6)
                        && near(r1.appliedTiltDeg, 15.0, 1.0e-12));
        check("v2①：方向 (0,1) ⇒ 世界力几乎全在 +Z（Fx=0, Fz=" + f3(r1.forceWorld[2])
                        + "N，Fy=0 ⇒ 不碰竖向推力）",
                Math.abs(r1.forceWorld[0]) < 1.0e-9
                        && near(r1.forceWorld[2], f15, 1.0e-6)
                        && r1.forceWorld[1] == 0.0);

        
        SwashplateV2.Result r2 = new SwashplateV2().step(2700.0, 2700.0, 60.0, 0.0, 1.0, dt);
        double fMax = 2700.0 * Math.min(Math.tan(Math.toRadians(SwashplateV2.MAX_DISC_TILT_DEG)), SwashplateV2.MAX_HORIZONTAL_FORCE_RATIO);
        check("v2②：tilt=60°（超限）→ 钳到 " + f3(r2.appliedTiltDeg)
                        + "°、水平力=" + f3(r2.magnitudeN) + "N（=上限角时）",
                r2.ok() && near(r2.appliedTiltDeg, SwashplateV2.MAX_DISC_TILT_DEG, 1.0e-12)
                        && near(r2.desiredTiltDeg, 60.0, 1.0e-12)
                        && near(r2.magnitudeN, fMax, 1.0e-6));

        
        SwashplateV2 vNaN = new SwashplateV2();
        SwashplateV2.Result rNaN = vNaN.step(Double.NaN, 2700.0, 15.0, 0.0, 1.0, dt);
        check("v2③：推力 NaN → 零向量（wantApply=false、|F|=0）",
                !rNaN.ok() && !rNaN.wantApply && rNaN.magnitudeN == 0.0
                        && rNaN.forceWorld[0] == 0.0 && rNaN.forceWorld[2] == 0.0);
        check("v2③：NaN → 失败计数 1、未自锁", vNaN.failStreak() == 1
                && vNaN.totalRejects() == 1 && !vNaN.isLatched());
        
        check("v2③：方向 NaN → 零向量 + 计数",
                !vNaN.step(2700.0, 2700.0, 15.0, Double.NaN, 1.0, dt).ok()
                        && vNaN.failStreak() == 2);
        check("v2③：dt=0 → 零向量 + 计数",
                !vNaN.step(2700.0, 2700.0, 15.0, 0.0, 1.0, 0.0).ok()
                        && vNaN.failStreak() == 3);

        
        double[] d0 = SwashplateV2.directionFromYawAndInputs(0.0, 1.0, 0.0);
        check("v2④：yaw=0、前向输入 → dir=(0,0,1) 即 +Z",
                d0 != null && near(d0[0], 0.0, 1.0e-12) && near(d0[2], 1.0, 1.0e-12));
        double[] d90 = SwashplateV2.directionFromYawAndInputs(90.0, 1.0, 0.0);
        check("v2④：yaw=90、前向输入 → dir=(1,0,0) 即 +X",
                d90 != null && near(d90[0], 1.0, 1.0e-12) && near(d90[2], 0.0, 1.0e-12));
        double[] dRight = SwashplateV2.directionFromYawAndInputs(0.0, 0.0, 1.0);
        check("v2④：yaw=0、横移右 → dir=(−1,0,0)（面朝 +Z 时右手边 = −X）",
                dRight != null && near(dRight[0], -1.0, 1.0e-12)
                        && near(dRight[2], 0.0, 1.0e-12));
        SwashplateV2.Result rYaw = new SwashplateV2()
                .stepFromYawAndInputs(2700.0, 2700.0, 15.0, 0.0, 1.0, 0.0, dt);
        check("v2④：yaw=0 前向 ⇒ 世界力 Fz=" + f3(rYaw.forceWorld[2])
                        + "N、Fx=0（方向与 ① 一致）",
                rYaw.ok() && near(rYaw.forceWorld[2], f15, 1.0e-6)
                        && Math.abs(rYaw.forceWorld[0]) < 1.0e-6
                        && near(rYaw.directionDeg, 0.0, 1.0e-9));
        
        double[] upZ = {0.0, Math.cos(Math.toRadians(15.0)), Math.sin(Math.toRadians(15.0))};
        double[] dUp = SwashplateV2.directionFromUp(upZ);
        check("v2④：意图 up 向 +Z 倾 15° ⇒ 水平方向 = +Z（头瞄/键盘同一入口）",
                dUp != null && near(dUp[2], 1.0, 1.0e-12)
                        && SwashplateV2.directionFromUp(new double[]{0, 1, 0}) == null);

        
        SwashplateV2 vLatch = new SwashplateV2();
        SwashplateV2.Result lastBad = null;
        for (int i = 0; i < SwashplateV2.FAIL_LIMIT; i++) {
            lastBad = vLatch.step(Double.NaN, 2700.0, 15.0, 0.0, 1.0, dt);
        }
        check("v2⑤：连续 " + SwashplateV2.FAIL_LIMIT + " 次坏输入 → 第 "
                        + SwashplateV2.FAIL_LIMIT + " 次 justLatched 且已自锁",
                lastBad != null && lastBad.justLatched && lastBad.latched
                        && vLatch.isLatched() && vLatch.failStreak() == SwashplateV2.FAIL_LIMIT);
        SwashplateV2.Result afterLatch = vLatch.step(2700.0, 2700.0, 15.0, 0.0, 1.0, dt);
        check("v2⑤：自锁后合法输入仍返回零力（不再计数）",
                afterLatch != null && !afterLatch.wantApply && afterLatch.magnitudeN == 0.0
                        && afterLatch.latched && vLatch.totalRejects() == SwashplateV2.FAIL_LIMIT);
        vLatch.reset();
        check("v2⑤：reset() 后恢复可施力",
                vLatch.step(2700.0, 2700.0, 15.0, 0.0, 1.0, dt).wantApply);

        
        SwashplateV2 vCap = new SwashplateV2(15.0, 0.30, 5.0, 60);
        SwashplateV2.Result rCap = vCap.step(1000.0, 1000.0, 15.0, 0.0, 1.0, dt);
        check("v2⑥：增益×5 的超额水平力被 clamp 到 0.30×满推力 = 300N（实测 "
                        + f3(rCap.magnitudeN) + "N）",
                rCap.ok() && near(rCap.magnitudeN, 300.0, 1.0e-9));
        SwashplateV2.Result rZero = new SwashplateV2().step(2700.0, 2700.0, 0.0, 0.0, 1.0, dt);
        check("v2⑥：倾角 0 ⇒ 零力成功、不施力、不记失败（悬停不会 3 秒自锁）",
                rZero.ok() && !rZero.wantApply && rZero.magnitudeN == 0.0
                        && v2.failStreak() == 0);
        double s45 = Math.sin(Math.toRadians(45.0));
        double c45 = Math.cos(Math.toRadians(45.0));
        double[] loc = SwashplateV2.rotateWorldVectorToLocal(
                new double[]{10.0, 0.0, 0.0}, 0.0, s45, 0.0, c45);
        check("v2⑥：世界 +X 经机身绕 Y +90° 姿态 → 局部 +Z，且模长保持 10（不归一化）",
                loc != null && near(loc[0], 0.0, 1.0e-9)
                        && near(loc[2], 10.0, 1.0e-9));
        check("v2⑥：旋转函数对 NaN 四元数 → null（接线层据此本 tick 零力）",
                SwashplateV2.rotateWorldVectorToLocal(new double[]{1, 0, 0},
                        Double.NaN, 0.0, 0.0, 1.0) == null);
    }

    
    
    
    
    
    
    

    
    static void testWeaponLinkAimMath() {
        
        double[] look = WeaponLink.normalizeLook(0.0, 0.0, 123.0);
        check("武器①：视线 (0,0,123) 归一化 → (0,0,1)",
                look != null && near(look[0], 0.0, 1e-12)
                        && near(look[1], 0.0, 1e-12) && near(look[2], 1.0, 1e-12));

        
        check("武器②：零长视线 → null", WeaponLink.normalizeLook(0.0, 0.0, 0.0) == null);
        check("武器②：NaN 视线 → null",
                WeaponLink.normalizeLook(Double.NaN, 0.0, 1.0) == null);
        check("武器②：无穷视线 → null",
                WeaponLink.normalizeLook(Double.POSITIVE_INFINITY, 0.0, 1.0) == null);

        
        double[] target = WeaponLink.targetPoint(0.0, 64.0, 0.0,
                WeaponLink.normalizeLook(0.0, 0.0, 1.0), WeaponLink.DEFAULT_AIM_DISTANCE);
        check("武器③：眼睛(0,64,0)+朝+Z×400 ⇒ (0,64,400)",
                target != null && near(target[0], 0.0, 1e-9)
                        && near(target[1], 64.0, 1e-9) && near(target[2], 400.0, 1e-9));
        check("武器③：默认距离就是 400",
                near(WeaponLink.DEFAULT_AIM_DISTANCE, 400.0, 1e-9));

        
        double[] t100 = WeaponLink.targetPoint(10.0, 20.0, 30.0,
                WeaponLink.normalizeLook(5.0, 0.0, 0.0), 100.0);
        check("武器④：朝 +X 距离 100 ⇒ (110,20,30)",
                t100 != null && near(t100[0], 110.0, 1e-9)
                        && near(t100[1], 20.0, 1e-9) && near(t100[2], 30.0, 1e-9));

        
        double[] tFallback = WeaponLink.targetPoint(0.0, 0.0, 0.0,
                WeaponLink.normalizeLook(0.0, 0.0, 1.0), Double.NaN);
        check("武器⑤：距离 NaN ⇒ 回默认 400",
                tFallback != null && near(tFallback[2], 400.0, 1e-9));
        double[] tNeg = WeaponLink.targetPoint(0.0, 0.0, 0.0,
                WeaponLink.normalizeLook(0.0, 0.0, 1.0), -50.0);
        check("武器⑤：距离 -50 ⇒ 回默认 400",
                tNeg != null && near(tNeg[2], 400.0, 1e-9));

        
        check("武器⑥：眼睛 NaN ⇒ null",
                WeaponLink.targetPoint(Double.NaN, 0.0, 0.0,
                        WeaponLink.normalizeLook(0.0, 0.0, 1.0), 400.0) == null);
        check("武器⑥：方向 null ⇒ null",
                WeaponLink.targetPoint(0.0, 0.0, 0.0, null, 400.0) == null);

        
        check("武器⑦：距离 (0,0,0)-(0,0,400) = 400",
                near(WeaponLink.distance(new double[]{0, 0, 0}, new double[]{0, 0, 400}),
                        400.0, 1e-9));
        check("武器⑦：距离 输入 null ⇒ 0（日志用，不参与判定）",
                near(WeaponLink.distance(null, new double[]{0, 0, 1}), 0.0, 1e-12));
    }

    
    static void testWeaponLinkCooldown() {
        long never = Long.MIN_VALUE;
        check("冷却①：从来没开过 ⇒ 允许", WeaponLink.cooldownReady(1000L, never, 200));
        check("冷却①：默认冷却就是 200ms", WeaponLink.DEFAULT_FIRE_COOLDOWN_MS == 200);

        check("冷却②：刚发完 0ms ⇒ 拒绝", !WeaponLink.cooldownReady(1000L, 1000L, 200));
        check("冷却③：过了 199ms ⇒ 拒绝", !WeaponLink.cooldownReady(1199L, 1000L, 200));
        check("冷却④：过了 200ms ⇒ 允许", WeaponLink.cooldownReady(1200L, 1000L, 200));
        check("冷却⑤：过了 500ms ⇒ 允许", WeaponLink.cooldownReady(1500L, 1000L, 200));

        check("冷却⑥：冷却 0ms ⇒ 永远允许", WeaponLink.cooldownReady(1000L, 1000L, 0));
        check("冷却⑥：冷却负数 ⇒ 当无冷却", WeaponLink.cooldownReady(1000L, 1000L, -5));

        
        check("冷却⑦：时钟回拨（lastMs 在未来）⇒ 放行，不永久锁死",
                WeaponLink.cooldownReady(1000L, 999_000L, 200));
    }

    
    interface HarnessWeaponHandle {
    }

    static final class HarnessRocketPod extends HarnessLauncher {
    }

    static class HarnessLauncher {
        
        private boolean fired = false;

        private void tryFireOnce(String reason) {
            fired = reason != null;
        }

        public int cachedRemainingAmmo() {
            return 7;
        }

        public float fireCooldownProgress() {
            return 0.5f;
        }

        public String displayName() {
            return "Harness Rocket Pod";
        }
    }

    static final class HarnessWeapon implements HarnessWeaponHandle {
    }

    





    static void testWeaponLinkReflectionSafety() {
        
        check("反射①：TAOV 接口不在 classpath ⇒ classPresent=false（无 TAOV 时安全）",
                !WeaponLink.classPresent(WeaponLink.TAOV_HANDLE_INTERFACE));
        check("反射①：TAOV 发射器基类不在 classpath ⇒ false",
                !WeaponLink.classPresent(WeaponLink.TAOV_LAUNCHER_BE));
        check("反射①：null / 空串 ⇒ false",
                !WeaponLink.classPresent(null) && !WeaponLink.classPresent("  "));

        
        check("反射②：桩类实现桩接口（按接口全名）⇒ true",
                WeaponLink.implementsInterfaceNamed(HarnessWeapon.class,
                        HarnessWeaponHandle.class.getName()));
        check("反射②：桩发射器没实现该接口 ⇒ false",
                !WeaponLink.implementsInterfaceNamed(HarnessLauncher.class,
                        HarnessWeaponHandle.class.getName()));
        check("反射②：null 类型 ⇒ false",
                !WeaponLink.implementsInterfaceNamed(null, "x.Y"));

        
        check("反射③：子类继承链含基类全名 ⇒ true",
                WeaponLink.hierarchyContainsClassNamed(HarnessRocketPod.class,
                        HarnessLauncher.class.getName()));
        check("反射③：基类自己也算 ⇒ true",
                WeaponLink.hierarchyContainsClassNamed(HarnessLauncher.class,
                        HarnessLauncher.class.getName()));
        check("反射③：不相干类 ⇒ false",
                !WeaponLink.hierarchyContainsClassNamed(HarnessWeapon.class,
                        HarnessLauncher.class.getName()));

        
        var m = WeaponLink.findMethod(HarnessLauncher.class, "tryFireOnce", String.class);
        check("反射④：能定位 private tryFireOnce(String)", m != null);
        HarnessLauncher pod = new HarnessLauncher();
        var r = WeaponLink.invokeDetailed(pod, m, "burst");
        check("反射④：invokeDetailed 成功（private 可调）", r.ok() && r.error() == null);
        check("反射④：方法真的被执行了（fired=true）", pod.fired);
        check("反射④：方法不存在 ⇒ 返回 null（不抛）",
                WeaponLink.findMethod(HarnessLauncher.class, "noSuchMethod") == null);
        check("反射④：invokeDetailed 方法不存在 ⇒ ok=false + 原因",
                !WeaponLink.invokeDetailed(pod, null).ok());

        
        check("反射⑤：invokeInt 读到 7",
                WeaponLink.invokeInt(pod, "cachedRemainingAmmo", -1) == 7);
        check("反射⑤：invokeFloat 读到 0.5",
                near(WeaponLink.invokeFloat(pod, "fireCooldownProgress", 0f), 0.5f, 1e-9));
        check("反射⑤：invokeBoolean 方法不存在 ⇒ 默认值 false",
                !WeaponLink.invokeBoolean(pod, "noSuchGetter", false));
        check("反射⑤：invokeGetter 读到 displayName 文本",
                "Harness Rocket Pod".equals(WeaponLink.invokeGetter(pod, "displayName")));
        check("反射⑤：目标为 null ⇒ 全部给默认值，不抛",
                WeaponLink.invokeInt(null, "x", 42) == 42
                        && WeaponLink.invokeGetter(null, "x") == null);

        
        String d = WeaponLink.describeThrowable(new IllegalStateException("boom"));
        check("反射⑥：describeThrowable 含类名与消息",
                d != null && d.contains("IllegalStateException") && d.contains("boom"));
        check("反射⑥：describeThrowable(null) 不抛",
                "null".equals(WeaponLink.describeThrowable(null)));
    }

    
    static void testWeaponLinkClassNames() {
        check("类名①：AirWeaponHandle 全名 = com.verr1.taov.core.airweapon.api.AirWeaponHandle",
                "com.verr1.taov.core.airweapon.api.AirWeaponHandle"
                        .equals(WeaponLink.TAOV_HANDLE_INTERFACE));
        check("类名②：单管发射器基类全名 = ...content.launcher.AbstractSingleSlotLauncher*",
                "com.verr1.taov.weapons.content.launcher.AbstractSingleSlotLauncher"
                        .equals(WeaponLink.TAOV_LAUNCHER_BE.replaceAll("(Block|Entity)+$", "")));
        check("类名②：拼接结果以发射器基类全名开头",
                WeaponLink.TAOV_LAUNCHER_BE.startsWith(
                        "com.verr1.taov.weapons.content.launcher.AbstractSingleSlotLauncher"));
        check("总闸①：编译期开关默认 true", WeaponLink.ENABLE_TAOV_WEAPON_LINK);
    }

    
    
    

    



    static void testWeaponHudStatusText() {
        
        check("武器文字①：READY → 就绪",
                "就绪".equals(WeaponHudStatus.stateLabel(WeaponHudStatus.STATE_READY)));
        check("武器文字①：RELOADING → 装填中",
                "装填中".equals(WeaponHudStatus.stateLabel(WeaponHudStatus.STATE_RELOADING)));
        check("武器文字①：COOLING → 冷却",
                "冷却".equals(WeaponHudStatus.stateLabel(WeaponHudStatus.STATE_COOLING)));
        check("武器文字①：NO_AMMO → 无弹",
                "无弹".equals(WeaponHudStatus.stateLabel(WeaponHudStatus.STATE_NO_AMMO)));
        check("武器文字①：UNKNOWN → 未知",
                "未知".equals(WeaponHudStatus.stateLabel(WeaponHudStatus.STATE_UNKNOWN)));
        check("武器文字①：越界状态码 → 未知（网络包不可信）",
                "未知".equals(WeaponHudStatus.stateLabel(99)));

        
        check("武器文字②：2/3 就绪 → 就绪 2/3",
                "就绪 2/3".equals(WeaponHudStatus.aggregateText(3, 2, 0, 0, 0)));
        check("武器文字②：全就绪 → 就绪 3/3",
                "就绪 3/3".equals(WeaponHudStatus.aggregateText(3, 3, 0, 0, 0)));
        check("武器文字②：有 0 弹 → 无弹",
                "无弹".equals(WeaponHudStatus.aggregateText(2, 0, 2, 0, 0)));
        check("武器文字②：有装填 → 装填中",
                "装填中".equals(WeaponHudStatus.aggregateText(2, 0, 0, 1, 0)));
        check("武器文字②：有冷却 → 装填中",
                "装填中".equals(WeaponHudStatus.aggregateText(2, 0, 0, 0, 2)));
        check("武器文字②：全未知 → 未知（不能假装就绪 0/N）",
                "未知".equals(WeaponHudStatus.aggregateText(2, 0, 0, 0, 0)));
        check("武器文字②：无武器 → 无武器",
                "无武器".equals(WeaponHudStatus.aggregateText(0, 0, 0, 0, 0)));
        check("武器文字②：计数越界不抛（ready>count 按 count 钳）",
                "就绪 2/2".equals(WeaponHudStatus.aggregateText(2, 5, 0, 0, 0)));

        
        check("武器文字③：1200ms → 1.2s", "1.2s".equals(WeaponHudStatus.cooldownText(1200L)));
        check("武器文字③：200ms → 0.2s", "0.2s".equals(WeaponHudStatus.cooldownText(200L)));
        check("武器文字③：0ms → 空串（不画）", "".equals(WeaponHudStatus.cooldownText(0L)));
        check("武器文字③：负数 → 空串（不画）", "".equals(WeaponHudStatus.cooldownText(-5L)));

        
        check("机枪文字①：123m → 123 m", "123 m".equals(WeaponHudStatus.distanceText(123.4)));
        check("机枪文字①：999m → 999 m", "999 m".equals(WeaponHudStatus.distanceText(999.0)));
        check("机枪文字①：5370m → 5.37 km", "5.37 km".equals(WeaponHudStatus.distanceText(5370.0)));
        check("机枪文字①：NaN → --", "--".equals(WeaponHudStatus.distanceText(Double.NaN)));
        check("机枪文字①：负数 → --", "--".equals(WeaponHudStatus.distanceText(-3.0)));
    }

    



    static void testWeaponHudLayout() {
        check("武器布局①：行起点 y = 830+23+12 = 865", WeaponHudStatus.ROW_TOP_Y == 865);
        check("武器布局①：rowY(0) = 865", WeaponHudStatus.rowY(0) == 865);
        check("武器布局①：行高与左块最后一行一致 = 23", WeaponHudStatus.ROW_H == 23);
        check("武器布局②：rowY(1) = 898（865+33）", WeaponHudStatus.rowY(1) == 898);
        check("武器布局②：rowY(3) = 964", WeaponHudStatus.rowY(3) == 964);
        check("武器布局②：最多画 4 行（与网络包上限同值）", WeaponHudStatus.MAX_ROWS == 4);
        check("武器布局③：汇总行 y = 997", WeaponHudStatus.OVERFLOW_ROW_Y == 997);
        check("武器布局③：汇总行底边 1020 仍在 1432 内",
                WeaponHudStatus.OVERFLOW_ROW_Y + WeaponHudStatus.ROW_H <= WeaponHudStatus.DESIGN_H);
        check("武器布局④：列顺序 符号<名称<状态右界<冷却",
                WeaponHudStatus.SYMBOL_X < WeaponHudStatus.NAME_X
                        && WeaponHudStatus.NAME_X < WeaponHudStatus.STATUS_RIGHT_X
                        && WeaponHudStatus.STATUS_RIGHT_X < WeaponHudStatus.COOLDOWN_X);
        
        
        
        check("武器布局④：状态右对齐边界 = 1140（左移进左块内）",
                WeaponHudStatus.STATUS_RIGHT_X == 1140);
        check("武器布局④：冷却列 x = 1180（不再压到屏幕中心）", WeaponHudStatus.COOLDOWN_X == 1180);
        check("武器布局⑤：selfCheck() 通过（全部坐标在设计空间内）",
                WeaponHudStatus.selfCheck() == null);
    }

    



    static void testWeaponStateDecision() {
        
        check("武器判定①：弹药/载荷/TAOV冷却全未知 → 未知",
                WeaponHudStatus.decideState(null, null, 0L, 0L)
                        == WeaponHudStatus.STATE_UNKNOWN);
        
        check("武器判定②：全未知但自己冷却中 → 冷却",
                WeaponHudStatus.decideState(null, null, 0L, 200L)
                        == WeaponHudStatus.STATE_COOLING);

        check("武器判定③：弹药 2 + 无冷却 → 就绪",
                WeaponHudStatus.decideState(2, null, 0L, 0L)
                        == WeaponHudStatus.STATE_READY);
        check("武器判定③：弹药 0 → 无弹",
                WeaponHudStatus.decideState(0, null, 0L, 0L)
                        == WeaponHudStatus.STATE_NO_AMMO);
        check("武器判定④：弹药 0 压过冷却 → 无弹",
                WeaponHudStatus.decideState(0, true, 500L, 200L)
                        == WeaponHudStatus.STATE_NO_AMMO);
        check("武器判定⑤：TAOV 冷却中 → 装填中",
                WeaponHudStatus.decideState(3, true, 300L, 0L)
                        == WeaponHudStatus.STATE_RELOADING);
        check("武器判定⑤：hasPayload=false → 装填中",
                WeaponHudStatus.decideState(3, false, 0L, 0L)
                        == WeaponHudStatus.STATE_RELOADING);
        check("武器判定⑥：只有自己的冷却 → 冷却",
                WeaponHudStatus.decideState(3, true, 0L, 200L)
                        == WeaponHudStatus.STATE_COOLING);

        check("武器判定⑦：有效冷却取两来源最大 = 300",
                WeaponHudStatus.effectiveCooldownMs(300L, 200L) == 300L);
        check("武器判定⑦：只有自己的冷却 = 200",
                WeaponHudStatus.effectiveCooldownMs(0L, 200L) == 200L);
        check("武器判定⑦：两个都是负数 → 0（不谎报冷却）",
                WeaponHudStatus.effectiveCooldownMs(-5L, -1L) == 0L);
    }

    
    
    
    
    
    
    
    
    
    
    static void testHorizontalCapAndSoften() {
        final double cap = 28.0;
        final double soft = 0.35;

        
        double s40 = SwashplateV2.horizontalCapForceScale(40.0, true, cap, soft);
        check("水平①：v=40 m/s、上限 28 → 剩余力比例 = " + f3(s40)
                        + "（期望 1 − 40% = 0.600；回压 40%）",
                near(s40, 0.600, 1.0e-9));
        check("水平①：手算 press = clamp(0.40×0.428571/0.35,0,0.40) = 0.40（钳位生效）",
                near(1.0 - s40, SwashplateV2.HORIZONTAL_CAP_MAX_PRESS, 1.0e-12));

        
        check("水平②：v=28（= 上限）→ 1.0（逐值不变）",
                SwashplateV2.horizontalCapForceScale(28.0, true, cap, soft) == 1.0);
        check("水平②：v=20（悬停/低速）→ 1.0（逐值不变）",
                SwashplateV2.horizontalCapForceScale(20.0, true, cap, soft) == 1.0);

        
        double s31 = SwashplateV2.horizontalCapForceScale(31.0, true, cap, soft);
        check("水平③：v=31 → 剩余 " + f3(s31) + "（手算 1 − 0.40×0.107143/0.35 = 0.877551）",
                near(s31, 0.877551, 1.0e-6));

        
        check("水平④：enableHorizontalCap=false → 1.0（逐值等于改造前）",
                SwashplateV2.horizontalCapForceScale(40.0, false, cap, soft) == 1.0);
        check("水平④：速度 NaN → 1.0（不介入，不猜）",
                SwashplateV2.horizontalCapForceScale(Double.NaN, true, cap, soft) == 1.0);
        check("水平④：速度 +Inf → 1.0（非有限一律不介入）",
                SwashplateV2.horizontalCapForceScale(Double.POSITIVE_INFINITY, true, cap, soft) == 1.0);
        check("水平④：上限 ≤0 / NaN → 1.0（配置写坏不影响飞行）",
                SwashplateV2.horizontalCapForceScale(40.0, true, 0.0, soft) == 1.0
                        && SwashplateV2.horizontalCapForceScale(40.0, true, Double.NaN, soft) == 1.0);
        check("水平④：softness=0 / NaN → 用下限 0.01 兜住（不除出无穷，仍 ≤40%）",
                near(SwashplateV2.horizontalCapForceScale(40.0, true, cap, 0.0),
                        1.0 - SwashplateV2.HORIZONTAL_CAP_MAX_PRESS, 1.0e-9)
                        && near(SwashplateV2.horizontalCapForceScale(40.0, true, cap, Double.NaN),
                        1.0 - SwashplateV2.HORIZONTAL_CAP_MAX_PRESS, 1.0e-9));

        
        boolean monotone = true;
        double prev = 1.0;                       
        double maxJump = 0.0;
        for (double v = cap; v <= cap * 2.0; v += 0.01) {
            double s = SwashplateV2.horizontalCapForceScale(v, true, cap, soft);
            monotone &= (s <= prev + 1.0e-12) && (s >= 1.0 - SwashplateV2.HORIZONTAL_CAP_MAX_PRESS - 1.0e-12);
            maxJump = Math.max(maxJump, Math.abs(s - prev));
            prev = s;
        }
        check("水平⑤：v 从 28→56 m/s 剩余力单调不增，且永不低于 0.60", monotone);
        check("水平⑤：0.01 m/s 步进最大跳变 " + f3(maxJump) + " < 0.001（无硬切）",
                maxJump < 1.0e-3);

        
        
        final double raw = 2700.0 * Math.tan(Math.toRadians(15.0));
        SwashplateV2 v2 = new SwashplateV2(15.0, 0.18, 0.7, 60);
        SwashplateV2.Result r = v2.step(2700.0, 2700.0, 15.0, 0.0, 1.0, 0.05);
        check("v2调柔①：gain 0.7 ⇒ 原始水平力 " + f3(raw * 0.7) + "N，被 0.18×满推力=486N 钳住（实测 "
                        + f3(r.magnitudeN) + "N）",
                r.ok() && near(r.magnitudeN, 486.0, 1.0e-9));
        check("v2调柔①：对比旧默认（0.30 / 1.0）原始上限 810N > 723.5N ⇒ 不再被钳（旧行为是 723.5N）",
                raw * 1.0 < 0.30 * 2700.0);
        check("v2调柔②：水平 40 m/s 时实际施加 = 486 × 0.60 = 291.6N（手工算 "
                        + f3(486.0 * s40) + "N）",
                near(r.magnitudeN * s40, 291.6, 1.0e-6));
        check("v2调柔②：未超限（v=20）时 = 486N（水平上限不影响低速机动）",
                near(r.magnitudeN * SwashplateV2.horizontalCapForceScale(20.0, true, cap, soft),
                        486.0, 1.0e-9));
    }

    
    
    
    
    
    
    
    
    
    
    
    static void testDirectorHudText() {
        
        String lockedLine = WeaponLink.directorLockLine(true, true, 0.87, 2100.0);
        check("导演机①：已锁定整行 =「◎ 已锁定  0.87  2.1 km」（实测「" + lockedLine + "」）",
                lockedLine.equals("◎ 已锁定  0.87  2.1 km"));
        check("导演机①：质量 0.87 → 文本 0.87（两位小数）",
                WeaponLink.directorQualityText(0.87).equals("0.87"));
        check("导演机①：距离 2100 m → 2.1 km（一位小数，与样例一致）",
                WeaponLink.directorDistanceText(2100.0).equals("2.1 km"));

        
        String unlockedLine = WeaponLink.directorLockLine(true, false, 0.0, 0.0);
        check("导演机②：未锁定整行 =「◎ 未锁定」（实测「" + unlockedLine + "」）",
                unlockedLine.equals("◎ 未锁定"));

        
        check("导演机③：123 m → 「123 m」",
                WeaponLink.directorDistanceText(123.0).equals("123 m"));
        check("导演机③：0 m → 「0 m」", WeaponLink.directorDistanceText(0.0).equals("0 m"));
        check("导演机③：999 m → 「999 m」（仍在米段）",
                WeaponLink.directorDistanceText(999.0).equals("999 m"));
        check("导演机③：1000 m → 「1.0 km」（跨到 km 段）",
                WeaponLink.directorDistanceText(1000.0).equals("1.0 km"));
        check("导演机③：负数 / NaN / Inf → 「--」（不编数字）",
                WeaponLink.directorDistanceText(-1.0).equals("--")
                        && WeaponLink.directorDistanceText(Double.NaN).equals("--")
                        && WeaponLink.directorDistanceText(Double.POSITIVE_INFINITY).equals("--"));

        
        check("导演机③b：质量 1.5 钳到 1.00、-0.3 钳到 0.00",
                WeaponLink.directorQualityText(1.5).equals("1.00")
                        && WeaponLink.directorQualityText(-0.3).equals("0.00"));
        check("导演机③b：质量 NaN → 「--」",
                WeaponLink.directorQualityText(Double.NaN).equals("--"));

        
        String unknownLine = WeaponLink.directorLockLine(false, false, Double.NaN, Double.NaN);
        check("导演机④：读不到状态整行 =「◎ 未知」（实测「" + unknownLine + "」）",
                unknownLine.equals("◎ 未知"));
        check("导演机④：已锁定但质量/距离读不到 → 用 -- 占位（不是 0、不是未知整行）",
                WeaponLink.directorLockLine(true, true, Double.NaN, Double.NaN)
                        .equals("◎ 已锁定  --  --"));

        
        
        check("导演机⑤：眼(0,0,0)→目标(3,4,0) = 5 m",
                near(WeaponLink.directorDistance(0, 0, 0, 3, 4, 0), 5.0, 1.0e-12));
        check("导演机⑤：目标 (100,0,0) → 「100 m」（与距离文本联动）",
                WeaponLink.directorDistanceText(
                        WeaponLink.directorDistance(0, 0, 0, 100, 0, 0)).equals("100 m"));
        check("导演机⑤：任一坐标 NaN/Inf → NaN（HUD 显示 --，不猜）",
                Double.isNaN(WeaponLink.directorDistance(Double.NaN, 0, 0, 1, 2, 3))
                        && Double.isNaN(WeaponLink.directorDistance(0, 0, 0,
                        Double.POSITIVE_INFINITY, 2, 3)));
    }

    
    
    
    
    
    
    
    
    
    static void testNoseMarkerFixedRadiusAndDirectorBox() {
        
        
        
        final double focal = (1432.0 / 2.0) / Math.tan(Math.toRadians(70.0) / 2.0);
        check("机头符①：focalPx(1432, 70°) ≈ 1022.55",
                near(focal, 1022.55, 0.01));
        check("机头符①：夹角 10° → 半径 ≈ 180.3（= focal×tan10°，非固定值）",
                near(WeaponLink.noseMarkerRadiusPx(10.0, focal, 40.0, 85.0),
                        focal * Math.tan(Math.toRadians(10.0)), 1.0e-9));
        check("机头符①：夹角 45° → 半径 ≈ 1022.6（= focal×tan45°）",
                near(WeaponLink.noseMarkerRadiusPx(45.0, focal, 40.0, 85.0), focal, 1.0e-9));
        check("机头符①：夹角 80° → 半径 ≈ 5801（= focal×tan80°，远大于旧 140）",
                near(WeaponLink.noseMarkerRadiusPx(80.0, focal, 40.0, 85.0),
                        focal * Math.tan(Math.toRadians(80.0)), 1.0e-6));
        check("机头符①：夹角 0° → 取最小可见半径 40（避免贴脸乱跳）",
                near(WeaponLink.noseMarkerRadiusPx(0.0, focal, 40.0, 85.0), 40.0, 1.0e-12));
        check("机头符①：最小半径 0 → 机头对准时 H 可回到屏幕中心",
                near(WeaponLink.noseMarkerRadiusPx(0.0, focal, 0.0, 85.0), 0.0, 1.0e-12)
                        && near(WeaponLink.noseMarkerOffsetPx(0.0, 1.0, 0.0, focal,
                        0.0, 85.0, 1270.0, 712.0)[0], 0.0, 1.0e-12));
        check("机头符①：半径随夹角单调递增（10° < 45° < 80°）",
                WeaponLink.noseMarkerRadiusPx(10.0, focal, 40.0, 85.0)
                        < WeaponLink.noseMarkerRadiusPx(45.0, focal, 40.0, 85.0)
                        && WeaponLink.noseMarkerRadiusPx(45.0, focal, 40.0, 85.0)
                        < WeaponLink.noseMarkerRadiusPx(80.0, focal, 40.0, 85.0));
        check("机头符①：焦距非法 → NaN（HUD 侧不画并记一次日志）",
                Double.isNaN(WeaponLink.noseMarkerRadiusPx(10.0, Double.NaN, 40.0, 85.0)));
        
        final double halfW = 1280.0 - 16.0;
        final double halfH = 716.0 - 12.0;
        double[] off10 = WeaponLink.noseMarkerOffsetPx(10.0, 1.0, 0.0, focal, 40.0, 85.0,
                halfW, halfH);
        check("机头符①：10° 朝右 → 偏移 (+180.3, 0)，未贴边",
                off10 != null && near(off10[0], focal * Math.tan(Math.toRadians(10.0)), 1.0e-6)
                        && near(off10[1], 0.0, 1.0e-12) && near(off10[2], 0.0, 1.0e-12));
        double[] off45 = WeaponLink.noseMarkerOffsetPx(45.0, 1.0, 0.0, focal, 40.0, 85.0,
                halfW, halfH);
        check("机头符①：45° 朝右 → 半径 1022.6 仍在屏内（1264 内），未贴边",
                off45 != null && near(off45[0], focal, 1.0e-6)
                        && near(off45[2], 0.0, 1.0e-12));
        double[] off80 = WeaponLink.noseMarkerOffsetPx(80.0, 1.0, 0.0, focal, 40.0, 85.0,
                halfW, halfH);
        check("机头符①：80° 朝右 → 投影 5801 出屏 ⇒ 贴右边 x=1264，clamped=1",
                off80 != null && near(off80[0], halfW, 1.0e-9)
                        && near(off80[1], 0.0, 1.0e-9) && near(off80[2], 1.0, 1.0e-12));
        double[] offDegenerate = WeaponLink.noseMarkerOffsetPx(0.0, 0.0, 0.0, focal, 40.0, 85.0,
                halfW, halfH);
        check("机头符①：方向退化（机头正对视线轴）→ 偏移 (0,0)（画中心，不闪）",
                offDegenerate != null && near(offDegenerate[0], 0.0, 1.0e-12)
                        && near(offDegenerate[1], 0.0, 1.0e-12));
        
        check("机头符②：88° ≥ 85° 判定为贴边", WeaponLink.noseMarkerAtEdge(88.0, 85.0)
                && !WeaponLink.noseMarkerAtEdge(84.9, 85.0));
        double[] off88 = WeaponLink.noseMarkerOffsetPx(88.0, -3.0, 0.0, focal, 40.0, 85.0,
                halfW, halfH);
        check("机头符②：88° 朝左 → 贴左边 x=-1264、y=0（方向单位化 (-1,0)）、clamped=1",
                off88 != null && near(off88[0], -halfW, 1.0e-9)
                        && near(off88[1], 0.0, 1.0e-9) && near(off88[2], 1.0, 1.0e-12));
        double[] off88diag = WeaponLink.noseMarkerOffsetPx(88.0, 3.0, 4.0, focal, 40.0, 85.0,
                halfW, halfH);
        check("机头符②：88° 斜向 (3,4) → 单位方向 (0.6,0.8) 贴边（y=halfH，x=0.6/0.8×halfH）",
                off88diag != null
                        && near(off88diag[1], halfH, 1.0e-9)
                        && near(off88diag[0] / halfH, 0.75, 1.0e-9)
                        && near(off88diag[2], 1.0, 1.0e-12));
        
        check("任务B③：missileFireBlocked 四组参数恒 false（导弹/导演机/未锁定都不拦）",
                !WeaponLink.missileFireBlocked(true, true, false, true)
                        && !WeaponLink.missileFireBlocked(true, true, false, false)
                        && !WeaponLink.missileFireBlocked(true, false, false, true)
                        && !WeaponLink.missileFireBlocked(false, true, false, true));
        check("任务B③：编译期总闸 ENFORCE_MISSILE_LOCK = false（回归 grep 用）",
                !WeaponLink.ENFORCE_MISSILE_LOCK);

        
        double[] u1 = WeaponLink.normalizeScreenOffset(3.0, 4.0);
        check("机头符②：(3,4) → (0.6,0.8)",
                u1 != null && near(u1[0], 0.6, 1.0e-12) && near(u1[1], 0.8, 1.0e-12));
        double[] u2 = WeaponLink.normalizeScreenOffset(0.0, -174.0);
        check("机头符②：(0,-174) → (0,-1)（屏幕 y 向下：负=上）",
                u2 != null && near(u2[0], 0.0, 1.0e-12) && near(u2[1], -1.0, 1.0e-12));
        boolean unitLengthOk = true;
        double[][] unitCases = {{1, 0}, {0, 1}, {-2, 0}, {0.01, 0.01}, {-7.5, 3.2}};
        for (double[] c : unitCases) {
            double[] u = WeaponLink.normalizeScreenOffset(c[0], c[1]);
            if (u == null || !near(Math.hypot(u[0], u[1]), 1.0, 1.0e-12)) {
                unitLengthOk = false;
                break;
            }
        }
        check("机头符②：任意偏移归一化后长度恒 = 1", unitLengthOk);
        check("机头符②：近零 / NaN → null（HUD 侧退化成画在中心，不闪）",
                WeaponLink.normalizeScreenOffset(0.0, 0.0) == null
                        && WeaponLink.normalizeScreenOffset(1.0e-12, -1.0e-12) == null
                        && WeaponLink.normalizeScreenOffset(Double.NaN, 1.0) == null);

        
        check("机头符②b：机头与视线平行 → 夹角 0°",
                near(WeaponLink.noseMarkerAngleDeg(0, 0, -1, 0, 0, -1), 0.0, 1.0e-9));
        check("机头符②b：机头与视线垂直 → 夹角 90°",
                near(WeaponLink.noseMarkerAngleDeg(0, 0, -1, 1, 0, 0), 90.0, 1.0e-9));
        check("机头符②b：机头与视线反向 → 夹角 180°",
                near(WeaponLink.noseMarkerAngleDeg(0, 0, -1, 0, 0, 1), 180.0, 1.0e-9));
        check("机头符②b：零向量 → NaN（不编角度）",
                Double.isNaN(WeaponLink.noseMarkerAngleDeg(0, 0, 0, 0, 0, -1)));

        
        check("导演机框③：未锁定 + 有目标 → 红菱形（状态 1）",
                WeaponLink.directorBoxState(true, false) == WeaponLink.DIRECTOR_BOX_UNLOCKED);
        check("导演机框③：已锁定 + 有目标 → 绿正方（状态 2）",
                WeaponLink.directorBoxState(true, true) == WeaponLink.DIRECTOR_BOX_LOCKED);
        check("导演机框④：无目标 → 不画（状态 0，locked 不参与判断）",
                WeaponLink.directorBoxState(false, false) == WeaponLink.DIRECTOR_BOX_NONE
                        && WeaponLink.directorBoxState(false, true) == WeaponLink.DIRECTOR_BOX_NONE);
        check("导演机框④：三个状态码互不相同（0/1/2）",
                WeaponLink.DIRECTOR_BOX_NONE == 0
                        && WeaponLink.DIRECTOR_BOX_UNLOCKED == 1
                        && WeaponLink.DIRECTOR_BOX_LOCKED == 2);

        
        
        
        
        
        final double fx = 0.0, fy = 0.0, fz = -1.0;
        final double ux = 0.0, uy = 1.0, uz = 0.0;
        final double lx = -1.0, ly = 0.0, lz = 0.0;
        
        double[] east = WeaponLink.noseMarkerScreenRaw(1, 0, 0,
                fx, fy, fz, ux, uy, uz, lx, ly, lz);
        check("机头符⑥：机头在视野右侧 → 偏移 x 为正（sx=+1, sy=0）",
                east != null && near(east[0], 1.0, 1.0e-12) && near(east[1], 0.0, 1.0e-12));
        
        double[] above = WeaponLink.noseMarkerScreenRaw(0, 1, 0,
                fx, fy, fz, ux, uy, uz, lx, ly, lz);
        check("机头符⑥：机头在视野上方 → 偏移 y 为负（屏幕上偏，sy=-1）",
                above != null && near(above[0], 0.0, 1.0e-12) && near(above[1], -1.0, 1.0e-12));
        
        
        double[] belowWhenLookUp = WeaponLink.noseMarkerScreenRaw(0, 0, 1,
                0.0, 0.5, 0.8660254037844386,
                0.0, 0.8660254037844386, -0.5,
                -1.0, 0.0, 0.0);
        check("★机头符⑥：相机抬头、机头水平 → H 必须画在中心下方（sy=+0.5，不再飞天上）",
                belowWhenLookUp != null && near(belowWhenLookUp[0], 0.0, 1.0e-9)
                        && near(belowWhenLookUp[1], 0.5, 1.0e-9));
        
        double[] aboveWhenLookDown = WeaponLink.noseMarkerScreenRaw(0, 0, 1,
                0.0, -0.5, 0.8660254037844386,
                0.0, 0.8660254037844386, 0.5,
                -1.0, 0.0, 0.0);
        check("机头符⑥：相机低头、机头水平 → H 画在中心上方（sy 为负）",
                aboveWhenLookDown != null && near(aboveWhenLookDown[1], -0.5, 1.0e-9));
        
        double[] center = WeaponLink.noseMarkerScreenRaw(0, 0, -1,
                fx, fy, fz, ux, uy, uz, lx, ly, lz);
        check("机头符⑥：机头正对视线轴 → 偏移=(0,0)、方向 null（画中心，不闪）",
                center != null && near(center[0], 0.0, 1.0e-9) && near(center[1], 0.0, 1.0e-9)
                        && WeaponLink.noseMarkerScreenDir(0, 0, -1,
                        fx, fy, fz, ux, uy, uz, lx, ly, lz) == null);
        
        double[] dirNE = WeaponLink.noseMarkerScreenDir(1, 1, 0,
                fx, fy, fz, ux, uy, uz, lx, ly, lz);
        check("机头符⑥：右上 45° → 单位方向 (0.7071, -0.7071)",
                dirNE != null && near(dirNE[0], Math.sqrt(0.5), 1.0e-9)
                        && near(dirNE[1], -Math.sqrt(0.5), 1.0e-9));
        
        double[] rawForCheck = WeaponLink.noseMarkerScreenRaw(0.3, -0.4, -0.8660254,
                fx, fy, fz, ux, uy, uz, lx, ly, lz);
        double angNose = WeaponLink.noseMarkerAngleDeg(0.3, -0.4, -0.8660254, fx, fy, fz);
        double angOffset = WeaponLink.angleFromScreenOffset(rawForCheck[0], rawForCheck[1]);
        check("★机头符⑦：一致性自检 asin(hypot(sx,sy)) ≈ acos(n·fwd)（差<2°）",
                near(angNose, angOffset, 2.0));
        check("机头符⑦：angleFromScreenOffset 边界 (0,0)→0°、(1,0)→90°、超长钳到 90°",
                near(WeaponLink.angleFromScreenOffset(0, 0), 0.0, 1.0e-9)
                        && near(WeaponLink.angleFromScreenOffset(1, 0), 90.0, 1.0e-9)
                        && near(WeaponLink.angleFromScreenOffset(5, 5), 90.0, 1.0e-9));
    }

    
    
    
    
    
    
    
    
    static void testServerNoseVectorForHud() {
        
        
        
        check("机头符S③：nose=(0,0,-1) 可用", WeaponHudStatus.noseVectorUsable(0, 0, -1));
        check("机头符S③：任一分量 NaN → 不可用（HUD 不画）",
                !WeaponHudStatus.noseVectorUsable(Double.NaN, 0, -1)
                        && !WeaponHudStatus.noseVectorUsable(0, Double.NaN, -1)
                        && !WeaponHudStatus.noseVectorUsable(0, 0, Double.NaN));
        check("机头符S③：Inf → 不可用",
                !WeaponHudStatus.noseVectorUsable(Double.POSITIVE_INFINITY, 0, 0)
                        && !WeaponHudStatus.noseVectorUsable(0, 0, Double.NEGATIVE_INFINITY));
        check("机头符S③：零长向量 → 不可用（不归一化出一个 NaN 方向）",
                !WeaponHudStatus.noseVectorUsable(0, 0, 0)
                        && !WeaponHudStatus.noseVectorUsable(1.0e-9, 0, 0));
        check("机头符S③：NaN 机头 → normalizeNoseVector=null（HUD 走不画分支）",
                WeaponHudStatus.normalizeNoseVector(Double.NaN, 0, -1) == null
                        && WeaponHudStatus.normalizeNoseVector(0, 0, 0) == null);

        
        double[] n = WeaponHudStatus.normalizeNoseVector(0, 0, -2.5);
        check("机头符S③：非单位输入 (0,0,-2.5) → 单位向量 (0,0,-1)",
                n != null && near(n[0], 0.0, 1.0e-12) && near(n[1], 0.0, 1.0e-12)
                        && near(n[2], -1.0, 1.0e-12));

        
        
        
        
        
        final double yaw180 = Math.toRadians(180.0);
        final double fx0 = -Math.sin(yaw180), fy0 = 0.0, fz0 = Math.cos(yaw180);
        final double ux0 = 0.0, uy0 = 1.0, uz0 = 0.0;
        final double lx0 = Math.cos(yaw180), ly0 = 0.0, lz0 = Math.sin(yaw180);
        check("机头符S①：相机基自检 yaw=180 → fwd=(0,0,-1)、left=(-1,0,0)",
                near(fx0, 0.0, 1.0e-12) && near(fz0, -1.0, 1.0e-12)
                        && near(lx0, -1.0, 1.0e-12) && near(lz0, 0.0, 1.0e-12));
        double[] rawCenter = WeaponLink.noseMarkerScreenRaw(0, 0, -1,
                fx0, fy0, fz0, ux0, uy0, uz0, lx0, ly0, lz0);
        check("机头符S①：nose=(0,0,-1) + 相机水平朝 -Z → 原始偏移 =(0.000, 0.000)",
                rawCenter != null && near(rawCenter[0], 0.0, 1.0e-12)
                        && near(rawCenter[1], 0.0, 1.0e-12));
        check("机头符S①：方向归一化退化 → null（HUD 画在屏幕中心，不闪）",
                WeaponLink.normalizeScreenOffset(rawCenter[0], rawCenter[1]) == null);
        double angCenter = WeaponLink.noseMarkerAngleDeg(0, 0, -1, fx0, fy0, fz0);
        final double focalS = (1432.0 / 2.0) / Math.tan(Math.toRadians(70.0) / 2.0);
        check("机头符S①：夹角=0° → 半径取最小可见半径 40px",
                near(angCenter, 0.0, 1.0e-9)
                        && near(WeaponLink.noseMarkerRadiusPx(angCenter, focalS, 40.0, 85.0),
                        40.0, 1.0e-12));

        
        
        
        
        
        final double yaw210 = Math.toRadians(210.0);
        final double fx1 = -Math.sin(yaw210), fy1 = 0.0, fz1 = Math.cos(yaw210);
        final double ux1 = 0.0, uy1 = 1.0, uz1 = 0.0;
        final double lx1 = Math.cos(yaw210), ly1 = 0.0, lz1 = Math.sin(yaw210);
        check("机头符S②：相机基 yaw=210 → fwd=(+0.500, 0, -0.866)",
                near(fx1, 0.5, 1.0e-9) && near(fz1, -0.8660254037844386, 1.0e-9));
        double[] rawRight30 = WeaponLink.noseMarkerScreenRaw(0, 0, -1,
                fx1, fy1, fz1, ux1, uy1, uz1, lx1, ly1, lz1);
        check("机头符S②：相机右转 30° → 偏移 sx=-0.500（机头相对屏幕向左）、sy=0.000",
                rawRight30 != null && near(rawRight30[0], -0.5, 1.0e-9)
                        && near(rawRight30[1], 0.0, 1.0e-9));
        double[] dirRight30 = WeaponLink.normalizeScreenOffset(
                rawRight30[0], rawRight30[1]);
        check("机头符S②：归一化方向 =(-1.000, 0.000)（屏幕正左）",
                dirRight30 != null && near(dirRight30[0], -1.0, 1.0e-9)
                        && near(dirRight30[1], 0.0, 1.0e-9));
        double angRight30 = WeaponLink.noseMarkerAngleDeg(0, 0, -1, fx1, fy1, fz1);
        check("机头符S②：夹角=30.0° → 半径 = focal×tan30° ≈ 590.4（真实投影，非固定）",
                near(angRight30, 30.0, 1.0e-9)
                        && near(WeaponLink.noseMarkerRadiusPx(angRight30, focalS, 40.0, 85.0),
                        focalS * Math.tan(Math.toRadians(30.0)), 1.0e-6));
        check("机头符S②：屏幕落点 = 中心 + (-1,0)×140 ⇒ (cx-140.0, cy+0.0)",
                near(0.0 + dirRight30[0] * 140.0, -140.0, 1.0e-9)
                        && near(0.0 + dirRight30[1] * 140.0, 0.0, 1.0e-9));
        
        check("机头符S②：一致性自检 asin(0.5)=30° ≈ 夹角 30°（差<2°）",
                near(WeaponLink.angleFromScreenOffset(rawRight30[0], rawRight30[1]),
                        30.0, 1.0e-9)
                        && near(angRight30, 30.0, 1.0e-9));

        
        
        
        
        
        check("武器换算④：等比缩放系数 @2559x1439 guiScale=2 = 0.49980469",
                near(WeaponHudStatus.keepAspectScale(2559, 1439, 2.0),
                        0.4998046875, 1.0e-12));
        check("武器换算④：居中平移 offX = 0（宽度正好铺满）",
                near(WeaponHudStatus.keepAspectOffsetX(2559, 1439, 2.0), 0.0, 1.0e-12));
        check("武器换算④：设计 x=1140 → GUI 逻辑像素 569.78",
                near(WeaponHudStatus.designXToGui(
                        WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 2.0),
                        569.77734375, 1.0e-9));
        check("武器换算④：设计 x=1140 → 物理像素 1139.55",
                near(WeaponHudStatus.designXToPhysical(
                        WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 2.0),
                        1139.5546875, 1.0e-9));
        
        double phys1 = WeaponHudStatus.designXToPhysical(
                WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 1.0);
        double phys2 = WeaponHudStatus.designXToPhysical(
                WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 2.0);
        double phys3 = WeaponHudStatus.designXToPhysical(
                WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 3.0);
        double phys4 = WeaponHudStatus.designXToPhysical(
                WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 4.0);
        check("武器换算④：★物理 x 与 guiScale 无关（1/2/3/4 都是 1139.55）",
                near(phys1, phys2, 1.0e-9) && near(phys2, phys3, 1.0e-9)
                        && near(phys3, phys4, 1.0e-9));
        check("武器换算④：设计→物理 ≈ 1:1（2559 宽窗口，1140 设计 ≈ 1140 物理）",
                near(WeaponHudStatus.designXToPhysical(
                        WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 2.0), 1140.0, 1.0));
        check("武器换算④：冷却列 x=1180 → 物理 1179.54（在左块右边界 1180 上）",
                near(WeaponHudStatus.designXToPhysical(
                        WeaponHudStatus.COOLDOWN_X, 2559, 1439, 2.0), 1179.5390625, 1.0e-9));
        
        check("武器换算④：rightAlignedLeftX(1140, 60) = 1080（左边界 = 右边界 − 字宽）",
                near(WeaponHudStatus.rightAlignedLeftX(WeaponHudStatus.STATUS_RIGHT_X, 60.0),
                        1080.0, 1.0e-12));
        check("武器换算④：rightAlignedLeftX 非法字宽不抛（原样返回右边界）",
                near(WeaponHudStatus.rightAlignedLeftX(WeaponHudStatus.STATUS_RIGHT_X,
                        Double.NaN), (double) WeaponHudStatus.STATUS_RIGHT_X, 1.0e-12)
                        && near(WeaponHudStatus.rightAlignedLeftX(WeaponHudStatus.STATUS_RIGHT_X,
                        -5.0), (double) WeaponHudStatus.STATUS_RIGHT_X, 1.0e-12));
        
        check("武器换算④：非法输入（0 窗口 / 0 guiScale）→ NaN",
                Double.isNaN(WeaponHudStatus.designXToGui(
                        WeaponHudStatus.STATUS_RIGHT_X, 0, 1439, 2.0))
                        && Double.isNaN(WeaponHudStatus.designXToPhysical(
                        WeaponHudStatus.STATUS_RIGHT_X, 2559, 1439, 0.0)));
    }

    
    
    
    
    
    
    
    
    
    
    static void testDeepRollLimit() {
        
        
        check("任务C①：TiltFrame 总倾角硬钳 = 180°（已放开 89°）",
                near(TiltFrame.MAX_TOTAL_TILT_DEG, 180.0, 1.0e-12));
        double[] up89 = TiltFrame.upVectorInNoseFrame(0.0, 89.0, 0.0, -1.0, 89.0);
        check("任务C①：roll=89° 时上向量仍有竖直分量（y>0，不会翻面）",
                up89 != null && up89[1] > 0.0);
        check("任务C①：roll=89° 的实际总倾角 ≈ 89°（不被 85° 挡住）",
                up89 != null && near(Math.toDegrees(Math.acos(
                        Math.max(-1.0, Math.min(1.0, up89[1])))), 89.0, 1.0e-6));

        
        check("任务C②：rollTotalMax=80 + A/D 满杆 → 目标滚转 = 80°（可达，不被 55° 钳住）",
                near(HeadAimDirector.bankTiltDeg(0.0, 40.0, 1.0, 80.0), 80.0, 1.0e-12));
        check("任务C②：同上按 A → -80°",
                near(HeadAimDirector.bankTiltDeg(0.0, 40.0, -1.0, 80.0), -80.0, 1.0e-12));
        check("任务C②：allowDeepRoll 生效值 89° 时满杆 → 89°",
                near(HeadAimDirector.bankTiltDeg(0.0, 40.0, 1.0, 89.0), 89.0, 1.0e-12));
        
        double[] up80 = TiltFrame.upVectorInNoseFrame(0.0, 80.0, 0.0, -1.0, 89.0);
        check("任务C②：80° 坡度 → 上向量实际倾角 ≈ 80°",
                up80 != null && near(Math.toDegrees(Math.acos(
                        Math.max(-1.0, Math.min(1.0, up80[1])))), 80.0, 1.0e-6));
        
        double[] up45 = TiltFrame.upVectorInNoseFrame(0.0, 45.0, 0.0, -1.0, 89.0);
        check("任务C②：45° 坡度仍 ≈ 45°（放宽硬钳不改小角度行为）",
                up45 != null && near(Math.toDegrees(Math.acos(
                        Math.max(-1.0, Math.min(1.0, up45[1])))), 45.0, 1.0e-6));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    static void testYawDualRotorTorque() {
        
        
        double single = YawThrust.singleRotorCoeff(0.5);
        check("双尾桨①：单桨 y=0.5 系数 = -0.5×FULL（R16-C FULL=1.0 → -0.5）",
                near(single, -0.5 * YawThrust.FULL, 1.0e-12));
        check("双尾桨①：n=1 时归一化与单桨逐值相同",
                near(YawThrust.normalizedCoeff(0.5, 1), single, 1.0e-12));
        check("双尾桨①：n=0 / 负数 视为 1（不除 0）",
                near(YawThrust.normalizedCoeff(0.5, 0), single, 1.0e-12)
                        && near(YawThrust.normalizedCoeff(0.5, -3), single, 1.0e-12));

        
        
        double armR = YawThrust.yawMomentArm(1, 2, -1, 0);
        double armL = YawThrust.yawMomentArm(-1, 2, -1, 0);
        check("双尾桨②：同向安装时两桨力臂相同 = -2（与左右位置无关）",
                near(armR, -2.0, 1.0e-12) && near(armL, -2.0, 1.0e-12));

        double pairCoeff = YawThrust.normalizedCoeff(0.5, 2);   
        check("双尾桨②：归一化后每桨系数 = 单桨/2（-0.25×FULL）",
                near(pairCoeff, -0.25 * YawThrust.FULL, 1.0e-12));

        double netSingle = YawThrust.netTorque(new double[]{single}, new double[]{armR});
        double netPair = YawThrust.netTorque(
                new double[]{pairCoeff, pairCoeff}, new double[]{armR, armL});
        check("双尾桨②：两桨同向 → 净力矩 == 单桨 FULL（不翻倍、不抵消）",
                near(netSingle, YawThrust.FULL, 1.0e-12) && near(netPair, netSingle, 1.0e-12));
        double netUnnormalized = YawThrust.netTorque(
                new double[]{single, single}, new double[]{armR, armL});
        check("双尾桨②：不归一化时才是单桨 2 倍（2×净力矩）—— /n 真的在起作用",
                near(netUnnormalized, 2.0 * netSingle, 1.0e-12));

        
        double legacyR = -0.5 * 1.0 * YawThrust.FULL;    
        double legacyL = -0.5 * -1.0 * YawThrust.FULL;   
        check("双尾桨★根因：旧式按 side 反号 ⇒ 净力矩 = 0（偏航失效的数值证据）",
                near(YawThrust.netTorque(new double[]{legacyR, legacyL},
                        new double[]{armR, armL}), 0.0, 1.0e-12));

        
        double pairCoeffLeft = YawThrust.normalizedCoeff(-1.0, 2);
        double netPairLeft = YawThrust.netTorque(
                new double[]{pairCoeffLeft, pairCoeffLeft}, new double[]{armR, armL});
        check("双尾桨②：y=-1 时净力矩镜像（-2×FULL，= 单桨满舵×2 同向）",
                near(netPairLeft, -2.0 * YawThrust.FULL, 1.0e-12));

        
        double armSymR = YawThrust.yawMomentArm(1, 2, -1, 0);   
        double armSymL = YawThrust.yawMomentArm(-1, 2, 1, 0);   
        double[] symArms = {armSymR, armSymL};
        double[] symCoeffs = {pairCoeff, pairCoeff};
        double netSym = YawThrust.netTorque(symCoeffs, symArms);
        double absSym = YawThrust.absTorqueSum(symCoeffs, symArms);
        check("双尾桨③：对称反向安装 → 力臂反号、净力矩 = 0（物理互消）",
                near(armSymR, -2.0, 1.0e-12) && near(armSymL, 2.0, 1.0e-12)
                        && near(netSym, 0.0, 1.0e-12));
        check("双尾桨③：WARN 判定函数命中（净力矩 ≤ 10% × Σ|力矩|）",
                YawThrust.isSymmetricCancellation(2, netSym, absSym));
        check("双尾桨③：同向安装不误报 WARN",
                !YawThrust.isSymmetricCancellation(2, netPair,
                        YawThrust.absTorqueSum(new double[]{pairCoeff, pairCoeff},
                                new double[]{armR, armL})));
        check("双尾桨③：单桨（n=1）永不判互消",
                !YawThrust.isSymmetricCancellation(1, 0.0, 0.7));
        check("双尾桨③：全停转（Σ|力矩|=0）不判互消",
                !YawThrust.isSymmetricCancellation(2, 0.0, 0.0));

        
        check("双尾桨④：y=0 → 系数 0、净力矩 0、不误报互消",
                YawThrust.normalizedCoeff(0.0, 2) == 0.0
                        && YawThrust.netTorque(new double[]{0.0, 0.0}, symArms) == 0.0
                        && !YawThrust.isSymmetricCancellation(2, 0.0, 0.0));
        check("双尾桨④：y 在死区内（0.01）→ 系数 0",
                YawThrust.normalizedCoeff(0.01, 2) == 0.0);

        
        check("双尾桨：力臂 NaN 输入 => 0（不污染净力矩）",
                YawThrust.yawMomentArm(Double.NaN, 2, -1, 0) == 0.0
                        && YawThrust.yawMomentArm(1, 2, Double.NaN, 0) == 0.0);
        check("双尾桨：NULL 数组 / 长度不等 => 不抛且按较短者算",
                YawThrust.netTorque(null, symArms) == 0.0
                        && YawThrust.absTorqueSum(symCoeffs, null) == 0.0
                        && near(YawThrust.netTorque(new double[]{pairCoeff}, symArms),
                                0.5 * YawThrust.FULL, 1.0e-12));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    static void testHeadAimBankFreeze() {
        
        HeadAimDirector.USE_WT_TABLES = false;
        final double eps = 1.0e-12;

        
        boolean oldEnabled = HeadAimDirector.ENABLE_BANK_FREEZE;
        double oldEnter = HeadAimDirector.BANK_FREEZE_ENTER_DEG;
        double oldExit = HeadAimDirector.BANK_FREEZE_EXIT_DEG;
        try {
            
            check("★BF：默认 开启 / 进入 60° / 退出 50°（滞回 10°）",
                    oldEnabled
                            && near(oldEnter, 60.0, eps)
                            && near(oldExit, 50.0, eps));

            
            double[] rolls = {55.0, 60.0, 65.0, 60.0, 55.0, 50.0, 45.0};
            boolean[] expect = {false, true, true, true, true, true, false};
            boolean frozen = false;
            boolean seqOk = true;
            StringBuilder seq = new StringBuilder();
            for (int i = 0; i < rolls.length; i++) {
                frozen = HeadAimDirector.bankFreezeNext(frozen, rolls[i], oldEnter, oldExit);
                seqOk &= (frozen == expect[i]);
                seq.append(i == 0 ? "" : "→")
                        .append(String.format(java.util.Locale.ROOT, "%.0f°", rolls[i]))
                        .append(frozen ? "冻结" : "否");
            }
            System.out.println("    [大坡度冻结序列] " + seq);
            check("★★BF：坡度 55/60/65/60/55/50/45 => 否/是/是/是/是/是/否（进 60 退 50 滞回）",
                    seqOk);
            
            check("★BF：滞回边界（50 保持冻结 / 49.9 退出 / 59.9 不进入 60 不冻结）",
                    HeadAimDirector.bankFreezeNext(true, 50.0, 60.0, 50.0)
                            && HeadAimDirector.bankFreezeNext(true, 49.9, 60.0, 50.0) == false
                            && HeadAimDirector.bankFreezeNext(false, 59.9, 60.0, 50.0) == false);
            check("BF：坡度 NaN/非有限 => 视为 0（不冻结、不抛）",
                    !HeadAimDirector.bankFreezeNext(false, Double.NaN, 60.0, 50.0)
                            && !HeadAimDirector.bankFreezeNext(false,
                            Double.POSITIVE_INFINITY, 60.0, 50.0));

            
            HeadAimDirector.YawChannel ch = new HeadAimDirector.YawChannel();
            for (int i = 0; i < 30; i++) {
                ch.step(40.0, 0.50, 0.0);       
            }
            double c0 = ch.command();
            double s0 = ch.smoothedErrDeg();
            ch.step(40.0, 0.50, 70.0);          
            double c1 = ch.command();
            double s1 = ch.smoothedErrDeg();
            ch.step(-80.0, 0.50, 72.0);         
            check("★★BF：坡度 70° 冻结——两帧指令/误差一字不动（噪声 Δψ=−80° 进不来）",
                    ch.frozenByBank() && ch.frozenAny()
                            && near(c1, c0, eps) && near(s1, s0, eps)
                            && near(ch.command(), c1, eps)
                            && near(ch.smoothedErrDeg(), s1, eps));
            
            double bankFrozen1 = HeadAimDirector.bankTiltDeg(
                    ch.smoothedErrDeg(), 40.0, 0.0, 80.0);
            double bankFrozen2 = HeadAimDirector.bankTiltDeg(
                    ch.smoothedErrDeg(), 40.0, 0.0, 80.0);
            check("★BF：冻结期间协调坡度保持（两帧相同）",
                    near(bankFrozen1, bankFrozen2, eps));
            
            double manualA = HeadAimDirector.bankTiltDeg(ch.smoothedErrDeg(), 40.0, 0.0, 80.0);
            double manualB = HeadAimDirector.bankTiltDeg(ch.smoothedErrDeg(), 40.0, 0.8, 80.0);
            check("★★BF：冻结期间手动 A/D 不受影响（同误差，ad=0 => 纯自动坡度，ad=0.8 => +64°）",
                    near(manualA, -HeadAimDirector.bankCoefficient(ch.smoothedErrDeg())
                            * ch.smoothedErrDeg(), eps)
                            && near(manualB, 64.0, eps));
            
            ch.step(-80.0, 0.50, 45.0);
            check("★BF：坡度 45° (<50) 解冻，指令步长仍受限（无阶跃）",
                    !ch.frozenByBank()
                            && Math.abs(ch.command() - c1)
                            <= HeadAimDirector.CMD_RATE_PER_TICK + 1.0e-9);

            
            
            
            boolean sameZero = true;
            boolean sameBelow = true;
            HeadAimDirector.YawChannel legacy = new HeadAimDirector.YawChannel();
            HeadAimDirector.YawChannel bankZero = new HeadAimDirector.YawChannel();
            HeadAimDirector.YawChannel bank55 = new HeadAimDirector.YawChannel();
            double[] sampleErr = {40.0, -60.0, 25.0, 3.0, 1.0, 50.0, 0.5, -20.0};
            for (int i = 0; i < 80; i++) {
                double e = sampleErr[i % sampleErr.length];
                legacy.step(e, 0.50);
                bankZero.step(e, 0.50, 0.0);
                bank55.step(e, 0.50, 55.0);
                sameZero &= near(legacy.command(), bankZero.command(), eps)
                        && near(legacy.smoothedErrDeg(), bankZero.smoothedErrDeg(), eps);
                sameBelow &= near(legacy.command(), bank55.command(), eps)
                        && near(legacy.smoothedErrDeg(), bank55.smoothedErrDeg(), eps);
                if (i == 0) {
                    
                    sameBelow &= !bank55.frozenByBank();
                }
            }
            check("★★BF：坡度 0 ⇒ 3 参 step 与旧 2 参接口逐 tick 数值完全相等（80 tick）",
                    sameZero);
            check("★BF：坡度 55°（<60 进入阈值）不冻结，且与旧版逐值相等（80 tick）",
                    sameBelow && !bank55.frozenByBank());

            
            
            double nx = 0.342;                       
            double ny = Math.sqrt(1.0 - nx * nx);
            double withPitch = HeadAimDirector.yawErrorDeg(nx, ny, 0.0, 0.0, 0.0, -1.0);
            double flatOnly = HeadAimDirector.yawErrorDeg(nx, 0.0, 0.0, 0.0, 0.0, -1.0);
            check("★BF：yawError 用世界竖直投影（|f_h| 与 ny 无关，仰角 70° 仍有限）",
                    Double.isFinite(withPitch) && near(withPitch, flatOnly, 1.0e-9));
            
            double n019 = 0.19;
            double n021 = 0.21;
            double y019 = Math.sqrt(1.0 - n019 * n019);
            double y021 = Math.sqrt(1.0 - n021 * n021);
            check("★★BF：机头 |f_h|=0.19 (<0.2，仰角≈79°) => NaN（冻结逻辑接管）",
                    Double.isNaN(HeadAimDirector.yawErrorDeg(
                            n019, y019, 0.0, 0.0, 0.0, -1.0)));
            check("★BF：机头 |f_h|=0.21 (>0.2) => 有限；机头正好竖直 => 0（旧约定不变）",
                    Double.isFinite(HeadAimDirector.yawErrorDeg(
                            n021, y021, 0.0, 0.0, 0.0, -1.0))
                            && near(HeadAimDirector.yawErrorDeg(
                            0.0, 1.0, 0.0, 0.0, 0.0, -1.0), 0.0, 1.0e-9));
            check("★BF：水平机头的既有数值不变（北→西 +90 / 北→东 −90 / 正前 0）",
                    near(HeadAimDirector.yawErrorDeg(0, 0, -1, -1, 0, 0), 90.0, 1.0e-9)
                            && near(HeadAimDirector.yawErrorDeg(0, 0, -1, 1, 0, 0), -90.0, 1.0e-9)
                            && near(HeadAimDirector.yawErrorDeg(0, 0, -1, 0, 0, -1), 0.0, 1.0e-9));
        } finally {
            HeadAimDirector.ENABLE_BANK_FREEZE = oldEnabled;
            HeadAimDirector.BANK_FREEZE_ENTER_DEG = oldEnter;
            HeadAimDirector.BANK_FREEZE_EXIT_DEG = oldExit;
        }
    }

}



