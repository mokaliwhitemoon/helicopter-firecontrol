package com.helicopter.firecontrol.control;


















































public final class VerticalSpeedLoop {

    
    private static final double MIN_SPAN = 0.02;

    



    public static final class Params {
        
        public final double deadband;
        
        public final double vzMaxUp;
        
        public final double vzMaxDown;
        
        public final double accMaxUp;
        
        public final double accMaxDown;
        
        public final double kp;
        
        public final double ki;
        
        public final double kiOutputLimit;

        public Params(double deadband, double vzMaxUp, double vzMaxDown,
                      double accMaxUp, double accMaxDown,
                      double kp, double ki, double kiOutputLimit) {
            this.deadband = deadband;
            this.vzMaxUp = vzMaxUp;
            this.vzMaxDown = vzMaxDown;
            this.accMaxUp = accMaxUp;
            this.accMaxDown = accMaxDown;
            this.kp = kp;
            this.ki = ki;
            this.kiOutputLimit = kiOutputLimit;
        }

        
        public boolean valid() {
            return Double.isFinite(deadband) && deadband >= 0.0
                    && Double.isFinite(vzMaxUp) && vzMaxUp >= 0.0
                    && Double.isFinite(vzMaxDown) && vzMaxDown >= 0.0
                    && Double.isFinite(accMaxUp) && accMaxUp >= 0.0
                    && Double.isFinite(accMaxDown) && accMaxDown >= 0.0
                    && Double.isFinite(kp) && kp >= 0.0
                    && Double.isFinite(ki) && ki >= 0.0
                    && Double.isFinite(kiOutputLimit) && kiOutputLimit >= 0.0;
        }
    }

    





    public static final class Result {
        public final boolean engaged;
        public final boolean inDeadband;
        public final String reason;
        public final double pilotCollective;
        public final double holdCollective;
        public final double targetVz;
        public final double commandedVz;
        public final double measuredVz;
        public final double collective;
        public final double integral;

        private Result(boolean engaged, boolean inDeadband, String reason,
                       double pilotCollective, double holdCollective,
                       double targetVz, double commandedVz, double measuredVz,
                       double collective, double integral) {
            this.engaged = engaged;
            this.inDeadband = inDeadband;
            this.reason = reason;
            this.pilotCollective = pilotCollective;
            this.holdCollective = holdCollective;
            this.targetVz = targetVz;
            this.commandedVz = commandedVz;
            this.measuredVz = measuredVz;
            this.collective = collective;
            this.integral = integral;
        }

        private static Result notEngaged(String reason, double pilotCollective,
                                         double holdCollective, double measuredVz) {
            return new Result(false, false, reason, pilotCollective, holdCollective,
                    Double.NaN, Double.NaN, measuredVz, pilotCollective, Double.NaN);
        }
    }

    
    private double commandedVz = 0.0;

    
    private double integral = 0.0;

    
    public void reset() {
        commandedVz = 0.0;
        integral = 0.0;
    }

    
    public double commandedVz() {
        return commandedVz;
    }

    
    public double integral() {
        return integral;
    }

    
    
    

    

























    public static double targetVz(double pilotCollective, double holdCollective, double deadband,
                                  double vzMaxUp, double vzMaxDown, double maxCollective) {
        if (!Double.isFinite(pilotCollective) || !Double.isFinite(holdCollective)
                || !Double.isFinite(deadband) || !Double.isFinite(vzMaxUp)
                || !Double.isFinite(vzMaxDown) || !Double.isFinite(maxCollective)
                || !(deadband >= 0.0) || !(vzMaxUp >= 0.0) || !(vzMaxDown >= 0.0)
                || !(maxCollective > 0.0)) {
            return Double.NaN;
        }
        double err = pilotCollective - holdCollective;
        if (Math.abs(err) <= deadband) {
            return 0.0;   
        }
        if (err > 0.0) {
            double span = Math.max(MIN_SPAN, maxCollective - holdCollective - deadband);
            double frac = Math.min(1.0, (err - deadband) / span);
            double out = vzMaxUp * frac;
            return Double.isFinite(out) ? Math.min(vzMaxUp, out) : Double.NaN;
        }
        double span = Math.max(MIN_SPAN, holdCollective - deadband);
        double frac = Math.min(1.0, (-err - deadband) / span);
        double out = -vzMaxDown * frac;
        return Double.isFinite(out) ? Math.max(-vzMaxDown, out) : Double.NaN;
    }

    
    
    

    









    public static double limitAccel(double currentVz, double targetVz, double dtSec,
                                    double accMaxUp, double accMaxDown) {
        if (!Double.isFinite(targetVz)) {
            return currentVz;   
        }
        if (!Double.isFinite(currentVz)) {
            return 0.0;          
        }
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return currentVz;
        }
        double delta = targetVz - currentVz;
        double acc = delta >= 0.0 ? accMaxUp : accMaxDown;
        if (!Double.isFinite(acc) || acc <= 0.0) {
            return targetVz;     
        }
        double step = acc * dtSec;
        if (!Double.isFinite(step) || step <= 0.0) {
            return currentVz;
        }
        if (delta > step) {
            delta = step;
        } else if (delta < -step) {
            delta = -step;
        }
        double out = currentVz + delta;
        return Double.isFinite(out) ? out : currentVz;
    }

    
    
    

    















    public static double collectiveFor(double holdCollective, double commandedVz,
                                       double measuredVz, double kp, double integral,
                                       double maxCollective) {
        if (!Double.isFinite(holdCollective) || !Double.isFinite(commandedVz)
                || !Double.isFinite(measuredVz) || !Double.isFinite(kp)
                || !Double.isFinite(maxCollective)
                || !(kp >= 0.0) || !(maxCollective > 0.0)) {
            return Double.NaN;
        }
        double err = commandedVz - measuredVz;
        double integralUsed = Double.isFinite(integral) ? integral : 0.0;
        double out = holdCollective + kp * err + integralUsed;
        if (!Double.isFinite(out)) {
            return Double.NaN;
        }
        return Math.max(0.0, Math.min(maxCollective, out));
    }

    
    
    

    













    public Result step(double pilotCollective, double holdCollective, double measuredVz,
                       double dtSec, Params params, double maxCollective) {
        if (params == null || !params.valid()) {
            return Result.notEngaged("参数非法", pilotCollective, holdCollective, measuredVz);
        }
        if (!Double.isFinite(pilotCollective)) {
            return Result.notEngaged("杆位不可读", pilotCollective, holdCollective, measuredVz);
        }
        if (!Double.isFinite(holdCollective)) {
            return Result.notEngaged("维持总距不可读", pilotCollective, holdCollective, measuredVz);
        }
        if (!Double.isFinite(measuredVz)) {
            return Result.notEngaged("垂速不可读", pilotCollective, holdCollective, measuredVz);
        }
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return Result.notEngaged("时间步非法", pilotCollective, holdCollective, measuredVz);
        }
        if (!Double.isFinite(maxCollective) || !(maxCollective > 0.0)) {
            return Result.notEngaged("总距上限非法", pilotCollective, holdCollective, measuredVz);
        }

        double target = targetVz(pilotCollective, holdCollective, params.deadband,
                params.vzMaxUp, params.vzMaxDown, maxCollective);
        if (!Double.isFinite(target)) {
            return Result.notEngaged("目标垂速非法", pilotCollective, holdCollective, measuredVz);
        }

        
        double nextVz = limitAccel(commandedVz, target, dtSec,
                params.accMaxUp, params.accMaxDown);
        if (!Double.isFinite(nextVz)) {
            return Result.notEngaged("垂速限幅输出非法", pilotCollective, holdCollective, measuredVz);
        }

        
        double integralNext = integral;
        if (params.ki > 0.0 && params.kiOutputLimit > 0.0) {
            double raw = integral + params.ki * (nextVz - measuredVz) * dtSec;
            if (Double.isFinite(raw)) {
                integralNext = Math.max(-params.kiOutputLimit,
                        Math.min(params.kiOutputLimit, raw));
            }
        }

        double collective = collectiveFor(holdCollective, nextVz, measuredVz,
                params.kp, integralNext, maxCollective);
        if (!Double.isFinite(collective)) {
            return Result.notEngaged("闭环输出非法", pilotCollective, holdCollective, measuredVz);
        }

        
        commandedVz = nextVz;
        integral = integralNext;

        boolean deadband = Math.abs(pilotCollective - holdCollective) <= params.deadband;
        return new Result(true, deadband, "", pilotCollective, holdCollective,
                target, nextVz, measuredVz, collective, integralNext);
    }

    
    
    

    





    public static String selfCheck() {
        StringBuilder err = new StringBuilder();
        
        Params p = new Params(0.08, 2.5, 1.5, 2.5, 2.5, 0.35, 0.0, 0.10);
        double dt = 0.05;
        double hold = 0.50;
        double maxP = 1.0;

        
        if (!near(targetVz(hold, hold, p.deadband, p.vzMaxUp, p.vzMaxDown, maxP), 0.0, 1e-12)) {
            err.append("死区中心应给 0 垂速；");
        }
        if (!near(targetVz(hold + 0.07, hold, p.deadband, p.vzMaxUp, p.vzMaxDown, maxP),
                0.0, 1e-12)) {
            err.append("死区内（+0.07）应给 0 垂速；");
        }
        if (!(targetVz(hold + 0.09, hold, p.deadband, p.vzMaxUp, p.vzMaxDown, maxP) > 0.0)) {
            err.append("出死区应立即给正垂速；");
        }

        
        if (!near(targetVz(1.0, hold, p.deadband, p.vzMaxUp, p.vzMaxDown, maxP),
                p.vzMaxUp, 1e-9)) {
            err.append("满杆应给满爬升率；");
        }
        if (!near(targetVz(0.0, hold, p.deadband, p.vzMaxUp, p.vzMaxDown, maxP),
                -p.vzMaxDown, 1e-9)) {
            err.append("零杆应给满下降率；");
        }

        
        double vz = 0.0;
        double maxStep = 0.0;
        for (int i = 0; i < 100; i++) {
            double next = limitAccel(vz, p.vzMaxUp, dt, p.accMaxUp, p.accMaxDown);
            maxStep = Math.max(maxStep, Math.abs(next - vz));
            vz = next;
        }
        if (maxStep > p.accMaxUp * dt + 1e-9) {
            err.append("单 tick 垂速变化超加速度上限；");
        }
        if (!near(vz, p.vzMaxUp, 1e-9)) {
            err.append("加速度限幅应最终到达目标垂速；");
        }

        
        if (!near(collectiveFor(hold, 1.2, 1.2, p.kp, 0.0, maxP), hold, 1e-12)) {
            err.append("vy 与指令一致时输出应等于维持总距；");
        }
        if (!(collectiveFor(hold, 0.0, -1.0, p.kp, 0.0, maxP) > hold)) {
            err.append("垂速低于指令应抬总距；");
        }
        if (!(collectiveFor(hold, 0.0, 1.0, p.kp, 0.0, maxP) < hold)) {
            err.append("垂速高于指令应收总距；");
        }
        if (!near(collectiveFor(0.98, 100.0, 0.0, p.kp, 0.0, maxP), maxP, 1e-12)
                || !near(collectiveFor(0.02, -100.0, 0.0, p.kp, 0.0, maxP), 0.0, 1e-12)) {
            err.append("闭环输出应钳到总距范围；");
        }

        
        VerticalSpeedLoop loop = new VerticalSpeedLoop();
        double p0 = 0.42;
        VerticalSpeedLoop.Result r = loop.step(p0, Double.NaN, 0.0, dt, p, maxP);
        if (r.engaged || Double.doubleToLongBits(r.collective)
                != Double.doubleToLongBits(p0)) {
            err.append("维持总距缺失应原样返回杆位；");
        }
        VerticalSpeedLoop.Result r2 = new VerticalSpeedLoop().step(p0, hold, Double.NaN, dt, p, maxP);
        if (r2.engaged || Double.doubleToLongBits(r2.collective)
                != Double.doubleToLongBits(p0)) {
            err.append("垂速缺失应原样返回杆位；");
        }

        
        
        
        
        
        VerticalSpeedLoop sim = new VerticalSpeedLoop();
        double g = 11.0;
        double vy = 0.0;
        double pOut = hold;
        double minOut = 1.0;
        double maxOut = 0.0;
        double minVy = 0.0;
        double maxVy = 0.0;
        for (int i = 0; i < 200; i++) {
            double stick = i < 100 ? 1.0 : hold;
            VerticalSpeedLoop.Result s = sim.step(stick, hold, vy, dt, p, maxP);
            if (!s.engaged) {
                err.append("闭环模拟意外未介入；");
                break;
            }
            pOut = s.collective;
            double a = g * (pOut / hold - 1.0);
            vy += a * dt;
            if (i >= 160) {
                minOut = Math.min(minOut, pOut);
                maxOut = Math.max(maxOut, pOut);
                minVy = Math.min(minVy, vy);
                maxVy = Math.max(maxVy, vy);
            }
            if (Math.abs(pOut) > maxP + 1e-9 || !Double.isFinite(vy)) {
                err.append("闭环模拟发散（tick=").append(i).append("）；");
                break;
            }
        }
        if (err.length() == 0) {
            if (maxVy - minVy > 0.3) {
                err.append("回中稳定后垂速振荡过大：").append(maxVy - minVy).append("；");
            }
            if (maxOut - minOut > 0.10) {
                err.append("回中稳定后总距振荡过大：").append(maxOut - minOut).append("；");
            }
            if (Math.abs(vy) > 0.3) {
                err.append("回中 100 tick 后垂速未收敛：").append(vy).append("；");
            }
        }
        return err.length() == 0 ? null : err.toString();
    }

    
    private static boolean near(double a, double b, double tol) {
        return Double.isFinite(a) && Math.abs(a - b) <= tol;
    }
}
