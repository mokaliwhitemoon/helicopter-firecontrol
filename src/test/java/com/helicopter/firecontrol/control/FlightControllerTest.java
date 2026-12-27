package com.helicopter.firecontrol.control;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;






class FlightControllerTest {

    private FlightController fc;

    @BeforeEach
    void setUp() {
        fc = new FlightController();
    }

    

    @Test
    void 默认是头瞄模式() {
        assertEquals(ControlMode.POINTER, fc.getMode());
    }

    @Test
    void H键切换到头瞄再切回() {
        assertTrue(fc.toggleMode());
        assertEquals(ControlMode.KEYBOARD, fc.getMode());
        assertTrue(fc.toggleMode());
        assertEquals(ControlMode.POINTER, fc.getMode());
    }

    @Test
    void 按住C时H键被拒绝() {
        fc.pressFreeLook();
        assertFalse(fc.toggleMode(), "C 期间必须拒绝模式切换");
        assertEquals(ControlMode.POINTER, fc.getMode(), "模式不应改变");
    }

    

    @Test
    void 常态俯仰限制在正负75度() {
        assertEquals(75.0, fc.clampPitch(90.0), 0.001);
        assertEquals(-75.0, fc.clampPitch(-90.0), 0.001);
        assertEquals(30.0, fc.clampPitch(30.0), 0.001);
    }

    @Test
    void 解除限制后俯仰可到360度() {
        fc.setLimitOverride(true);
        assertEquals(90.0, fc.clampPitch(90.0), 0.001);
        assertEquals(-120.0, fc.clampPitch(-120.0), 0.001);
    }

    @Test
    void 解除限制后撤销又回到75度() {
        fc.setLimitOverride(true);
        assertEquals(90.0, fc.clampPitch(90.0), 0.001);
        fc.setLimitOverride(false);
        assertEquals(75.0, fc.clampPitch(90.0), 0.001);
    }

    

    @Test
    void 按住C期间拒绝所有飞控输入() {
        fc.pressFreeLook();
        assertTrue(fc.shouldRejectInput());

        
        fc.setPointerTarget(90.0, 45.0);
        assertEquals(0.0, fc.getTargetPitch(), 0.001, "C 期间目标姿态应冻结");

        
        fc.adjustThrustMultiplier(0.5);
        assertEquals(1.0, fc.getThrustMultiplier(), 0.001, "C 期间推力应冻结");

        
        fc.setLimitOverride(true);
        assertFalse(fc.isLimitOverride(), "C 期间不能解除限制");
    }

    @Test
    void 松开C后进入回正插值() {
        fc.pressFreeLook();
        fc.releaseFreeLook();

        assertFalse(fc.isFreeLookActive());
        assertTrue(fc.isReturningView(), "松开后应处于回正中");
    }

    @Test
    void 回正插值会逐渐完成() {
        fc.pressFreeLook();
        fc.releaseFreeLook();

        double progress = 0;
        int ticks = 0;
        while (fc.isReturningView() && ticks < 100) {
            progress = fc.tickViewReturn();
            ticks++;
        }

        assertFalse(fc.isReturningView(), "最终应该回正完成");
        assertEquals(1.0, progress, 0.001);
        assertTrue(ticks < 20, "回正应该很快，实际用了 " + ticks + " tick");
    }

    

    @Test
    void WASD可提升推力但不超过上限() {
        double v = fc.adjustThrustMultiplier(0.5);
        assertEquals(1.5, v, 0.001);

        fc.adjustThrustMultiplier(100.0);
        assertEquals(FlightLimits.MAX_THRUST_MULTIPLIER, fc.getThrustMultiplier(), 0.001,
                "不应超过常态上限");
    }

    @Test
    void 解除限制后推力上限更高() {
        fc.setLimitOverride(true);
        fc.adjustThrustMultiplier(100.0);
        assertTrue(fc.getThrustMultiplier() > FlightLimits.MAX_THRUST_MULTIPLIER,
                "解除限制后应能超过常态上限");
    }

    @Test
    void 推力不会降到负数() {
        fc.adjustThrustMultiplier(-100.0);
        assertEquals(0.0, fc.getThrustMultiplier(), 0.001);
    }

    

    @Test
    void 滚轮首次锁定当前高度() {
        double target = fc.scrollAltitude(0, 64.0);
        assertTrue(fc.isAltitudeLocked());
        assertEquals(64.0, target, 0.001);
    }

    @Test
    void 滚轮累加高度() {
        fc.scrollAltitude(5, 64.0);
        double target = fc.scrollAltitude(5, 64.0);
        assertEquals(74.0, target, 0.001);
    }

    @Test
    void 取消高度锁定() {
        fc.scrollAltitude(5, 64.0);
        fc.cancelAltitudeLock();
        assertFalse(fc.isAltitudeLocked());
    }

    @Test
    void 按住C时滚轮被拒绝() {
        fc.scrollAltitude(10, 64.0);
        double before = fc.getLockedAltitude();

        fc.pressFreeLook();
        fc.scrollAltitude(10, 64.0);
        assertEquals(before, fc.getLockedAltitude(), 0.001, "C 期间滚轮应无效");
    }
}
