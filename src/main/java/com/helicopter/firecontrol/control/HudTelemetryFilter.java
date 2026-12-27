package com.helicopter.firecontrol.control;

import java.util.Locale;































public final class HudTelemetryFilter {

    
    public static final double SIGN_DEADBAND_DEG = 2.0;

    private HudTelemetryFilter() {
    }

    
    
    
    










    public static double[] slerpUnit(double[] current, double[] target, double tauSec, double dtSec) {
        double[] t = normalize(target);
        if (t == null) {
            return normalize(current);
        }
        double[] c = normalize(current);
        if (c == null) {
            return t;
        }
        if (!Double.isFinite(dtSec) || !Double.isFinite(tauSec) || dtSec <= 0.0 || tauSec <= 0.0) {
            return c;
        }
        double dot = Math.max(-1.0, Math.min(1.0, c[0] * t[0] + c[1] * t[1] + c[2] * t[2]));
        if (dot < -0.999) {
            return t;
        }
        double theta = Math.acos(dot);
        if (theta < 1.0e-4) {
            return t;
        }
        double u = 1.0 - Math.exp(-dtSec / tauSec);
        double s = Math.sin(theta);
        double w1 = Math.sin((1.0 - u) * theta) / s;
        double w2 = Math.sin(u * theta) / s;
        double[] out = {w1 * c[0] + w2 * t[0], w1 * c[1] + w2 * t[1], w1 * c[2] + w2 * t[2]};
        return normalize(out) == null ? t : out;
    }

    private static double[] normalize(double[] v) {
        if (v == null || v.length < 3
                || !Double.isFinite(v[0]) || !Double.isFinite(v[1]) || !Double.isFinite(v[2])) {
            return null;
        }
        double n = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (!(n > 1.0e-9) || !Double.isFinite(n)) {
            return null;
        }
        return new double[]{v[0] / n, v[1] / n, v[2] / n};
    }

    
    
    

    



















    public static double lowPass(double prev, double target, double tauSec, double dtSec) {
        if (!Double.isFinite(target)) {
            return prev;                       
        }
        if (!Double.isFinite(prev)) {
            return target;                     
        }
        if (!Double.isFinite(tauSec) || tauSec <= 0.0) {
            return target;                     
        }
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return prev;                       
        }
        double a = 1.0 - Math.exp(-dtSec / tauSec);
        if (!(a > 0.0)) {
            return prev;                       
        }
        if (a >= 1.0) {
            return target;
        }
        double out = prev + a * (target - prev);
        return Double.isFinite(out) ? out : prev;
    }

    






    public static double alpha(double tauSec, double dtSec) {
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return Double.NaN;
        }
        if (!Double.isFinite(tauSec) || tauSec <= 0.0) {
            return 1.0;
        }
        return 1.0 - Math.exp(-dtSec / tauSec);
    }

    
    
    

    














    public static double windowedSlope(double[] tSec, double[] values) {
        if (tSec == null || values == null || tSec.length != values.length) {
            return Double.NaN;
        }
        return windowedSlope(tSec, values, tSec.length);
    }

    





    public static double windowedSlope(double[] tSec, double[] values, int count) {
        if (tSec == null || values == null || tSec.length != values.length) {
            return Double.NaN;
        }
        final int n = Math.min(Math.min(tSec.length, values.length), Math.max(0, count));
        if (n < 2) {
            return Double.NaN;
        }
        double t0 = Double.NaN;
        int used = 0;
        double st = 0.0, sv = 0.0;
        for (int i = 0; i < n; i++) {
            double t = tSec[i];
            double v = values[i];
            if (!Double.isFinite(t) || !Double.isFinite(v)) {
                continue;                       
            }
            if (used == 0) {
                t0 = t;
            }
            double dt = t - t0;                 
            used++;
            st += dt;
            sv += v;
        }
        if (used < 2) {
            return Double.NaN;
        }
        final double invN = 1.0 / used;
        final double tMean = st * invN;
        final double vMean = sv * invN;
        double varT = 0.0;
        double covTV = 0.0;
        for (int i = 0; i < n; i++) {
            double t = tSec[i];
            double v = values[i];
            if (!Double.isFinite(t) || !Double.isFinite(v)) {
                continue;
            }
            double dt = (t - t0) - tMean;
            varT += dt * dt;
            covTV += dt * (v - vMean);
        }
        if (!(varT > 1.0e-12)) {
            return Double.NaN;                  
        }
        double slope = covTV / varT;
        return Double.isFinite(slope) ? slope : Double.NaN;
    }

    
    
    

    



















    public static double gapState(long lastSampleNanos, long nowMs, double holdMs, double fadeMs) {
        if (lastSampleNanos <= 0L) {
            return 0.0;                         
        }
        if (!Double.isFinite(holdMs) || !Double.isFinite(fadeMs)) {
            return 0.0;
        }
        double lastMs = lastSampleNanos / 1.0e6;
        double gap = nowMs - lastMs;
        if (!(gap >= 0.0)) {
            return 1.0;                         
        }
        if (gap <= holdMs) {
            return 1.0;
        }
        if (fadeMs <= holdMs) {
            return 0.0;                         
        }
        double conf = (fadeMs - gap) / (fadeMs - holdMs);
        return Math.max(0.0, Math.min(1.0, conf));
    }

    
    
    

    
    public static double deg(double rad) {
        return Double.isFinite(rad) ? Math.toDegrees(rad) : rad;
    }

    
    public static double rad(double deg) {
        return Double.isFinite(deg) ? Math.toRadians(deg) : deg;
    }

    






    public static double wrap180(double deg) {
        if (!Double.isFinite(deg)) {
            return deg;
        }
        double d = deg % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        } else if (d < -180.0) {
            d += 360.0;
        }
        return d;
    }

    











    public static int signAgreement(double hudDeg, double physDeg, double deadbandDeg) {
        if (!Double.isFinite(hudDeg) || !Double.isFinite(physDeg)) {
            return 0;
        }
        double db = Double.isFinite(deadbandDeg) ? Math.max(0.0, deadbandDeg) : 0.0;
        if (Math.abs(hudDeg) < db || Math.abs(physDeg) < db) {
            return 0;
        }
        return (hudDeg > 0.0) == (physDeg > 0.0) ? 1 : -1;
    }

    
    public static int bankSignConvention(double hudBankDeg, double physBankDeg) {
        return signAgreement(hudBankDeg, physBankDeg, SIGN_DEADBAND_DEG);
    }

    





    public static String attitudeSignWarning(double hudPitch, double hudBank,
                                             double physPitch, double physBank) {
        boolean pitchBad = signAgreement(hudPitch, physPitch, SIGN_DEADBAND_DEG) < 0;
        boolean bankBad = signAgreement(hudBank, physBank, SIGN_DEADBAND_DEG) < 0;
        if (!pitchBad && !bankBad) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        if (pitchBad) {
            sb.append(String.format(Locale.ROOT, "pitch: hud=%+.1f phys=%+.1f",
                    hudPitch, physPitch));
        }
        if (bankBad) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(String.format(Locale.ROOT, "bank: hud=%+.1f phys=%+.1f",
                    hudBank, physBank));
        }
        return sb.toString();
    }

    
    
    

    





    public static double pitchFromForward(double fx, double fy, double fz) {
        double len = Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (!(len > 1.0e-9) || !Double.isFinite(len)) {
            return Double.NaN;
        }
        double s = fy / len;
        s = Math.max(-1.0, Math.min(1.0, s));
        return Math.toDegrees(Math.asin(s));
    }

    















    public static double bankFromVectors(double fx, double fy, double fz,
                                         double ux, double uy, double uz) {
        double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (!(fl > 1.0e-9) || !(ul > 1.0e-9)
                || !Double.isFinite(fl) || !Double.isFinite(ul)) {
            return Double.NaN;
        }
        double nfx = fx / fl, nfy = fy / fl, nfz = fz / fl;
        double nux = ux / ul, nuy = uy / ul, nuz = uz / ul;

        
        double rux = -nfy * nfx;
        double ruy = 1.0 - nfy * nfy;
        double ruz = -nfy * nfz;
        double rl = Math.sqrt(rux * rux + ruy * ruy + ruz * ruz);
        if (!(rl > 1.0e-6)) {
            return Double.NaN;                  
        }
        rux /= rl;
        ruy /= rl;
        ruz /= rl;

        
        double ud = nux * nfx + nuy * nfy + nuz * nfz;
        double pux = nux - nfx * ud;
        double puy = nuy - nfy * ud;
        double puz = nuz - nfz * ud;
        double pl = Math.sqrt(pux * pux + puy * puy + puz * puz);
        if (!(pl > 1.0e-6)) {
            return Double.NaN;                  
        }
        pux /= pl;
        puy /= pl;
        puz /= pl;

        
        double rx = nfy * ruz - nfz * ruy;
        double ry = nfz * rux - nfx * ruz;
        double rz = nfx * ruy - nfy * rux;

        double cos = pux * rux + puy * ruy + puz * ruz;
        double sin = -(pux * rx + puy * ry + puz * rz);
        if (Math.abs(cos) < 1.0e-12 && Math.abs(sin) < 1.0e-12) {
            return Double.NaN;
        }
        return Math.toDegrees(Math.atan2(sin, cos));
    }

    










    public static double bankFromQuaternion(double qx, double qy, double qz, double qw) {
        double qn = Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
        if (!Double.isFinite(qn) || qn < 1.0e-12) {
            return Double.NaN;
        }
        qx /= qn;
        qy /= qn;
        qz /= qn;
        qw /= qn;
        
        double[] f = rotateByQuat(0.0, 0.0, -1.0, qx, qy, qz, qw);
        double[] u = rotateByQuat(0.0, 1.0, 0.0, qx, qy, qz, qw);
        if (f == null || u == null) {
            return Double.NaN;
        }
        return bankFromVectors(f[0], f[1], f[2], u[0], u[1], u[2]);
    }

    
    private static double[] rotateByQuat(double vx, double vy, double vz,
                                         double qx, double qy, double qz, double qw) {
        double tx = 2.0 * (qy * vz - qz * vy);
        double ty = 2.0 * (qz * vx - qx * vz);
        double tz = 2.0 * (qx * vy - qy * vx);
        double rx = vx + qw * tx + (qy * tz - qz * ty);
        double ry = vy + qw * ty + (qz * tx - qx * tz);
        double rz = vz + qw * tz + (qx * ty - qy * tx);
        if (!Double.isFinite(rx) || !Double.isFinite(ry) || !Double.isFinite(rz)) {
            return null;
        }
        return new double[]{rx, ry, rz};
    }

    










    public static double wtRollToScreenDeg(double bankDeg) {
        return Double.isFinite(bankDeg) ? -bankDeg : 0.0;
    }

    








    public static double wLateralPx(double bankDeg, double pxPerDeg) {
        if (!Double.isFinite(bankDeg) || !Double.isFinite(pxPerDeg)) {
            return 0.0;
        }
        double v = bankDeg * pxPerDeg;
        
        return v == 0.0 ? 0.0 : v;
    }

    




    public static final double W_LATERAL_PX_PER_DEG_DEFAULT = 0.0;

    





















    public static double arrowScreenAngleDeg(double vx, double vy, double vz,
                                             double camYawDeg, double camPitchDeg) {
        if (!Double.isFinite(vx) || !Double.isFinite(vy) || !Double.isFinite(vz)
                || !Double.isFinite(camYawDeg) || !Double.isFinite(camPitchDeg)) {
            return -90.0;
        }
        double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (!(len > 1.0e-9)) {
            return -90.0;   
        }
        double[] b = cameraBasis(camYawDeg, camPitchDeg);
        double sRight = vx * b[0] + vy * b[1] + vz * b[2];
        double sUp = vx * b[3] + vy * b[4] + vz * b[5];
        if (Math.abs(sRight) < 1.0e-9 && Math.abs(sUp) < 1.0e-9) {
            return -90.0;   
        }
        double deg = Math.toDegrees(Math.atan2(-sUp, sRight));
        if (deg <= -180.0) {
            deg += 360.0;
        }
        return deg;
    }

    










    public static double[] cameraBasis(double camYawDeg, double camPitchDeg) {
        double yaw = Math.toRadians(camYawDeg);
        double pitch = Math.toRadians(camPitchDeg);
        double sy = Math.sin(yaw), cy = Math.cos(yaw);
        double sp = Math.sin(pitch), cp = Math.cos(pitch);
        return new double[]{
                -cy, 0.0, -sy,
                -sy * sp, cp, cy * sp,
                -sy * cp, -sp, cy * cp};
    }

    
    
    

    





    public static String selfCheck() {
        StringBuilder err = new StringBuilder();

        
        double tau = 0.08;
        double dt = 0.016;
        double a = alpha(tau, dt);
        double expectA = 1.0 - Math.exp(-dt / tau);
        if (Math.abs(a - expectA) > 1.0e-12) {
            err.append("α 公式错：实际=").append(a).append(" 期望=").append(expectA).append("；");
        }
        double y = 0.0;
        boolean okStep = true;
        for (int i = 1; i <= 25; i++) {
            y = lowPass(y, 1.0, tau, dt);
            double expect = 1.0 - Math.pow(1.0 - a, i);
            if (Math.abs(y - expect) > 1.0e-12) {
                okStep = false;
                break;
            }
        }
        if (!okStep || y < 0.98) {
            err.append("低通阶跃不收敛：y=").append(y).append("；");
        }
        
        double a2 = alpha(tau, dt * 2.0);
        if (Math.abs(a2 - (1.0 - Math.exp(-2.0 * dt / tau))) > 1.0e-12) {
            err.append("dt 变化的 α 不正确；");
        }
        
        if (Double.doubleToLongBits(lowPass(0.3, 0.9, tau, 0.0))
                != Double.doubleToLongBits(0.3)) {
            err.append("dt=0 应保持 prev；");
        }
        if (Double.doubleToLongBits(lowPass(0.3, 0.9, 0.0, dt))
                != Double.doubleToLongBits(0.9)) {
            err.append("τ=0 应直通 target；");
        }

        
        final int n = 13;                        
        double[] ts = new double[n];
        double[] vs = new double[n];
        for (int i = 0; i < n; i++) {
            ts[i] = i * 0.04;
            vs[i] = 2.0 * ts[i];                 
        }
        double sClean = windowedSlope(ts, vs);
        if (!(Math.abs(sClean - 2.0) / 2.0 < 0.02)) {
            err.append("窗口斜率（无噪声）误差 >2%：").append(sClean).append("；");
        }
        
        double[] vsNoisy = new double[n];
        for (int i = 0; i < n; i++) {
            vsNoisy[i] = 2.0 * ts[i] + 0.1 * Math.sin(i * 2.3);
        }
        double sNoisy = windowedSlope(ts, vsNoisy);
        if (!(Math.abs(sNoisy - 2.0) / 2.0 < 0.20)) {
            err.append("窗口斜率（带噪）误差 >20%：").append(sNoisy).append("；");
        }
        if (!Double.isNaN(windowedSlope(new double[]{1.0, 1.0},
                new double[]{0.0, 1.0}))) {
            err.append("时间戳相同应返回 NaN；");
        }
        if (!Double.isNaN(windowedSlope(new double[]{0.0}, new double[]{1.0}))) {
            err.append("单采样应返回 NaN；");
        }
        if (!Double.isNaN(windowedSlope(new double[]{0.0, Double.NaN},
                new double[]{0.0, 1.0}))) {
            err.append("坏采样不应参与拟合（剩 1 点应 NaN）；");
        }

        
        long sampleNanos = 1_000_000_000L;       
        if (gapState(sampleNanos, 1_100L, 300.0, 800.0) != 1.0) {
            err.append("断流 100ms 应保持 1.0；");
        }
        if (gapState(sampleNanos, 1_300L, 300.0, 800.0) != 1.0) {
            err.append("断流 300ms 边界应保持 1.0；");
        }
        double mid = gapState(sampleNanos, 1_550L, 300.0, 800.0);
        if (Math.abs(mid - 0.5) > 1.0e-12) {
            err.append("断流 550ms 应淡出到 0.5，实际=").append(mid).append("；");
        }
        if (gapState(sampleNanos, 1_800L, 300.0, 800.0) != 0.0) {
            err.append("断流 800ms 应为 0；");
        }
        if (gapState(0L, 1_000L, 300.0, 800.0) != 0.0) {
            err.append("从未采到应为 0；");
        }
        if (gapState(sampleNanos, 900L, 300.0, 800.0) != 1.0) {
            err.append("时钟回退应按 1.0；");
        }

        
        if (Double.doubleToLongBits(lowPass(0.42, Double.NaN, 0.08, 0.016))
                != Double.doubleToLongBits(0.42)) {
            err.append("NaN 目标应保持 prev（bit）；");
        }
        if (Double.doubleToLongBits(lowPass(Double.NaN, 0.7, 0.08, 0.016))
                != Double.doubleToLongBits(0.7)) {
            err.append("无历史时应直接接管 target；");
        }
        if (Double.doubleToLongBits(lowPass(0.42, 0.9, Double.NaN, 0.016))
                != Double.doubleToLongBits(0.9)) {
            err.append("τ=NaN 应直通；");
        }

        
        if (Math.abs(deg(Math.PI) - 180.0) > 1.0e-12
                || Math.abs(rad(180.0) - Math.PI) > 1.0e-12) {
            err.append("deg/rad 换算错；");
        }
        if (wrap180(190.0) != -170.0 || wrap180(-190.0) != 170.0
                || wrap180(180.0) != -180.0 || wrap180(0.0) != 0.0) {
            err.append("wrap180 错；");
        }
        if (!Double.isNaN(wrap180(Double.NaN))) {
            err.append("wrap180(NaN) 应 NaN；");
        }
        if (bankSignConvention(12.0, 8.0) != 1
                || bankSignConvention(12.0, -8.0) != -1
                || bankSignConvention(0.5, 8.0) != 0
                || bankSignConvention(Double.NaN, 8.0) != 0) {
            err.append("符号投票错；");
        }
        String warn = attitudeSignWarning(12.0, 5.0, -12.0, -5.0);
        if (warn == null || !warn.contains("pitch: hud=+12.3")
                && !warn.contains("pitch: hud=+12.0")) {
            err.append("姿态符号告警文本错：").append(warn).append("；");
        }
        if (attitudeSignWarning(12.0, 5.0, 12.0, 5.0) != null) {
            err.append("同号不应告警；");
        }

        
        
        if (Math.abs(pitchFromForward(0.0, 0.0, -1.0)) > 1.0e-9
                || Math.abs(bankFromVectors(0.0, 0.0, -1.0, 0.0, 1.0, 0.0)) > 1.0e-9) {
            err.append("平飞姿态反算应为 0；");
        }
        
        if (Math.abs(pitchFromForward(0.0, 0.5, -Math.sqrt(0.75)) - 30.0) > 1.0e-9) {
            err.append("抬头 30° 反算错；");
        }
        
        
        
        if (Math.abs(bankFromVectors(0.0, 0.0, -1.0, -0.5, Math.sqrt(0.75), 0.0)
                - 30.0) > 1.0e-9) {
            err.append("右滚 30° 反算错；");
        }
        
        if (Math.abs(Math.abs(bankFromVectors(0.0, 0.0, -1.0, 0.0, -1.0, 0.0)) - 180.0)
                > 1.0e-9) {
            err.append("倒飞反算应 ±180；");
        }

        
        
        double b30 = bankFromQuaternion(0.0, 0.0, Math.sin(Math.toRadians(15.0)),
                Math.cos(Math.toRadians(15.0)));
        if (!Double.isFinite(b30) || Math.abs(b30 - 30.0) > 1.0e-9) {
            err.append("四元数右滚 30° 反算错：").append(b30).append("；");
        }
        
        double bm20 = bankFromQuaternion(0.0, 0.0, Math.sin(Math.toRadians(-10.0)),
                Math.cos(Math.toRadians(-10.0)));
        if (!Double.isFinite(bm20) || Math.abs(bm20 + 20.0) > 1.0e-9) {
            err.append("四元数左滚 20° 反算错：").append(bm20).append("；");
        }
        
        double bp = bankFromQuaternion(Math.sin(Math.toRadians(17.5)), 0.0, 0.0,
                Math.cos(Math.toRadians(17.5)));
        if (!Double.isFinite(bp) || Math.abs(bp) > 1.0e-9) {
            err.append("四元数纯俯仰 35° 的 roll 应为 0：").append(bp).append("；");
        }
        if (!Double.isNaN(bankFromQuaternion(0.0, 0.0, 0.0, 0.0))) {
            err.append("零四元数的 roll 应 NaN（不伪造 0）；");
        }

        
        if (wtRollToScreenDeg(20.0) != -20.0 || wtRollToScreenDeg(-8.5) != 8.5
                || wtRollToScreenDeg(Double.NaN) != 0.0) {
            err.append("W 旋转角应为 −bank（NaN→0 不画旋转）；");
        }
        if (Double.doubleToLongBits(wLateralPx(20.0, W_LATERAL_PX_PER_DEG_DEFAULT))
                != Double.doubleToLongBits(0.0)) {
            err.append("默认 wLateralPxPerDeg=0 时 W 横移必须恒 0（bit）；");
        }
        if (W_LATERAL_PX_PER_DEG_DEFAULT != 0.0) {
            err.append("W 横移默认系数必须是 0（参考视频 W 只旋转、不平移）；");
        }

        
        
        if (Math.abs(arrowScreenAngleDeg(0.0, 1.0, 0.0, 180.0, 0.0) + 90.0) > 1.0e-9
                || Math.abs(arrowScreenAngleDeg(0.0, 1.0, 0.0, 0.0, 0.0) + 90.0) > 1.0e-9
                || Math.abs(arrowScreenAngleDeg(0.0, 1.0, 0.0, 180.0, 20.0) + 90.0) > 1.0e-9) {
            err.append("箭头①：世界向上/悬停兜底应恒为屏幕正上 −90°；");
        }
        
        
        double fwdAng = arrowScreenAngleDeg(0.0, 0.0, -1.0, 180.0, 20.0);
        double backAng = arrowScreenAngleDeg(0.0, 0.0, 1.0, 180.0, 20.0);
        if (Math.abs(fwdAng + 90.0) > 1.0e-9 || Math.abs(backAng - 90.0) > 1.0e-9) {
            err.append("箭头②：前飞/后飞屏幕上下错：").append(fwdAng).append("/")
                    .append(backAng).append("；");
        }
        
        if (Math.abs(arrowScreenAngleDeg(0.0, 1.0, 0.0, 0.0, 35.0) + 90.0) > 1.0e-9) {
            err.append("箭头③：上升 +Y 应为屏幕正上；");
        }
        
        
        double camA = arrowScreenAngleDeg(0.0, 1.0, -1.0, 180.0, 0.0);
        double camB = arrowScreenAngleDeg(0.0, 1.0, -1.0, 210.0, 0.0);
        double expectB = Math.toDegrees(Math.atan2(-1.0, -0.5));
        if (Math.abs(camA + 90.0) > 1.0e-9
                || Math.abs(camB - expectB) > 1.0e-6
                || Math.abs((camB - camA) + 26.565) > 1.0e-3) {
            err.append("箭头④：相机 yaw+30° 时同一速度屏幕角应变化 −26.565°（实际 ")
                    .append(camA).append("→").append(camB).append("）；");
        }
        
        double[] b0 = cameraBasis(0.0, 0.0);
        if (Math.abs(b0[0] + 1.0) > 1.0e-12 || Math.abs(b0[1]) > 1.0e-12
                || Math.abs(b0[3]) > 1.0e-12 || Math.abs(b0[4] - 1.0) > 1.0e-12) {
            err.append("箭头⑤：相机基 yaw=0/pitch=0 应为 right=(-1,0,0)、up=(0,1,0)；");
        }

        return err.length() == 0 ? null : err.toString();
    }
}
