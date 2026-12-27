package com.helicopter.firecontrol.control;

import java.util.List;




















public final class WtHeliController {

    
    public static final double IDLE = 0.5;

    private WtHeliController() {
    }

    public static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    public static double clamp1(double v) {
        return clamp(v, -1.0, 1.0);
    }

    
    public static double angleDiff(double target, double current) {
        
        
        double x = target - current + 180.0;
        double m = ((x % 360.0) + 360.0) % 360.0;
        return m - 180.0;
    }

    
    
    
    public static final class TelemetryState {
        public boolean valid = false;
        
        public double pitchDeg = 0.0;
        
        public double rollDeg = 0.0;
        
        public double yawDeg = 0.0;
        
        public double pitchRate = 0.0;
        public double rollRate = 0.0;
        public double yawRate = 0.0;
        public double altitudeM = 0.0;
        
        public double verticalSpeed = 0.0;
        public double iasKmh = 0.0;
        public double groundSpeed = 0.0;
        
        public Double posX = null;
        public Double posY = null;
        public double throttle = 0.5;
        public boolean havePos = false;
    }

    
    
    
    public static final class HoverCommand {
        public double roll = 0.0;
        public double pitch = 0.0;
        public double yaw = 0.0;
        public double throttle = IDLE;
        public String mode = "OFF";
        public boolean valid = false;

        public HoverCommand clamped() {
            HoverCommand c = new HoverCommand();
            c.roll = clamp1(roll);
            c.pitch = clamp1(pitch);
            c.yaw = clamp1(yaw);
            c.throttle = clamp(throttle, 0.0, 1.0);
            c.mode = mode;
            c.valid = valid;
            return c;
        }
    }

    
    
    
    public static final class Pid {
        public double kp;
        public double ki;
        public double kd;
        public double outMin = -1.0;
        public double outMax = 1.0;
        public double integralLimit = 0.5;
        private double integral = 0.0;
        private double prevErr = 0.0;
        private boolean first = true;

        public Pid() {
        }

        public Pid(double kp, double ki, double kd) {
            this.kp = kp;
            this.ki = ki;
            this.kd = kd;
        }

        public Pid(double kp, double ki, double kd, double outMin, double outMax) {
            this(kp, ki, kd);
            this.outMin = outMin;
            this.outMax = outMax;
        }

        public double update(double err, double dt) {
            if (dt <= 0.0) {
                return 0.0;
            }
            
            if (Math.abs(err) < 30.0) {
                integral = clamp(integral + err * dt, -integralLimit, integralLimit);
            }
            double deriv = first ? 0.0 : (err - prevErr) / dt;
            first = false;
            prevErr = err;
            double out = kp * err + ki * integral + kd * deriv;
            return clamp(out, outMin, outMax);
        }

        public void reset() {
            integral = 0.0;
            prevErr = 0.0;
            first = true;
        }
    }

    
    
    
    public static final class HoverConfig {
        public double altTargetM = 50.0;
        
        public Double yawTargetDeg = null;
        
        public Double posTargetX = null;
        public Double posTargetY = null;

        
        public double kAlt = 0.012;            
        public double kVspeed = 0.03;          
        public double altDeadbandM = 0.4;
        public double[] kYaw = {0.006, 0.0008, 0.002};   
        public double yawDeadbandDeg = 0.6;
        public double[] kPos = {0.9, 0.0, 0.5};          
        public double kRateDamp = 0.02;                  
        public double maxTiltCmd = 0.45;                 
    }

    
    
    
    public static final class ControllerStats {
        public int ticks = 0;
        public double altErrM = 0.0;
        public double yawErrDeg = 0.0;
        public String lastMode = "OFF";
    }

    
    
    
    public static final class Controller {
        public HoverConfig config;
        public final Pid yawPid;
        public final Pid pitchPid;
        public final Pid rollPid;
        public final ControllerStats stats = new ControllerStats();
        private double ctrlThr = IDLE;
        private Double yawLatched = null;
        private double[] posLatched = null;
        private Double prevTime = null;
        private String mode = "OFF";

        public Controller() {
            this(new HoverConfig());
        }

        public Controller(HoverConfig config) {
            this.config = config != null ? config : new HoverConfig();
            this.yawPid = new Pid(this.config.kYaw[0], this.config.kYaw[1], this.config.kYaw[2]);
            this.pitchPid = new Pid(this.config.kPos[0], this.config.kPos[1], this.config.kPos[2],
                    -this.config.maxTiltCmd, this.config.maxTiltCmd);
            this.rollPid = new Pid(this.config.kPos[0], this.config.kPos[1], this.config.kPos[2],
                    -this.config.maxTiltCmd, this.config.maxTiltCmd);
        }

        public void setMode(String mode) {
            if (!"OFF".equals(mode) && !"HOVER".equals(mode) && !"TRANSIT".equals(mode)) {
                throw new IllegalArgumentException("unknown mode " + mode);
            }
            if (!mode.equals(this.mode)) {
                
                
                yawPid.reset();
                pitchPid.reset();
                rollPid.reset();
                yawLatched = null;
                posLatched = null;
                ctrlThr = IDLE;
                prevTime = null;
            }
            this.mode = mode;
        }

        public String mode() {
            return mode;
        }

        public HoverCommand update(TelemetryState st, double now) {
            double dt = prevTime == null ? 0.0 : clamp(now - prevTime, 0.0, 0.2);
            prevTime = now;
            stats.ticks++;
            stats.lastMode = mode;

            if ("OFF".equals(mode) || !st.valid) {
                return new HoverCommand();
            }

            HoverConfig cfg = config;
            HoverCommand cmd = new HoverCommand();
            cmd.mode = mode;
            cmd.valid = true;

            
            double altErr = cfg.altTargetM - st.altitudeM;
            stats.altErrM = altErr;
            if (Math.abs(altErr) <= cfg.altDeadbandM) {
                altErr = 0.0;
            }
            ctrlThr = clamp(ctrlThr + cfg.kAlt * altErr * dt - cfg.kVspeed * st.verticalSpeed * dt,
                    0.0, 1.0);
            cmd.throttle = ctrlThr;

            
            Double yawTarget = resolveYawTarget(st);
            if (yawTarget != null) {
                double yawErr = angleDiff(yawTarget, st.yawDeg);
                stats.yawErrDeg = yawErr;
                if (Math.abs(yawErr) <= cfg.yawDeadbandDeg) {
                    
                    
                    cmd.yaw = 0.0;
                } else {
                    cmd.yaw = yawPid.update(yawErr, dt);
                }
            }

            
            if ("HOVER".equals(mode)) {
                double[] t = resolvePosTarget(st);
                if (t != null && st.posX != null && st.posY != null) {
                    
                    double dx = t[0] - st.posX;
                    double dy = t[1] - st.posY;
                    double h = Math.toRadians(st.yawDeg);
                    
                    double fwd = Math.sin(h) * dx - Math.cos(h) * dy;
                    double right = Math.cos(h) * dx + Math.sin(h) * dy;
                    
                    
                    
                    
                    double fwdE = Math.abs(fwd) < 0.002 ? 0.0 : fwd;
                    double rightE = Math.abs(right) < 0.002 ? 0.0 : right;
                    cmd.pitch = -pitchPid.update(fwdE, dt);   
                    cmd.roll = rollPid.update(rightE, dt);    
                } else {
                    cmd.pitch = clamp(-cfg.kRateDamp * st.pitchRate, -0.3, 0.3);
                    cmd.roll = clamp(-cfg.kRateDamp * st.rollRate, -0.3, 0.3);
                }
            } else if ("TRANSIT".equals(mode)) {
                
                cmd.pitch = clamp(-0.02 * st.pitchDeg, -0.2, 0.2);
            }

            return cmd.clamped();
        }

        private Double resolveYawTarget(TelemetryState st) {
            if (config.yawTargetDeg != null) {
                return config.yawTargetDeg;
            }
            if ("HOVER".equals(mode)) {
                if (yawLatched == null) {
                    yawLatched = st.yawDeg;
                }
                return yawLatched;
            }
            return null;
        }

        
        private double[] resolvePosTarget(TelemetryState st) {
            HoverConfig cfg = config;
            if (cfg.posTargetX != null && cfg.posTargetY != null) {
                return new double[]{cfg.posTargetX, cfg.posTargetY};
            }
            if (posLatched == null && st.posX != null && st.posY != null) {
                posLatched = new double[]{st.posX, st.posY};
            }
            if (posLatched == null) {
                return null;
            }
            return posLatched;
        }
    }

    
    
    
    public static final class FlightOutputs {
        public double deadzone;

        public FlightOutputs() {
            this(0.03);
        }

        public FlightOutputs(double deadzone) {
            this.deadzone = deadzone;
        }

        public List<String> opsFor(HoverCommand cmd, double currentThrottle) {
            java.util.ArrayList<String> held = new java.util.ArrayList<>();
            if ("OFF".equals(cmd.mode)) {
                return held;
            }
            HoverCommand c = cmd.clamped();
            if (c.roll > deadzone) {
                held.add("roll_right");
            } else if (c.roll < -deadzone) {
                held.add("roll_left");
            }
            if (c.pitch > deadzone) {
                held.add("pitch_down");
            } else if (c.pitch < -deadzone) {
                held.add("pitch_up");
            }
            if (c.yaw > deadzone) {
                held.add("yaw_right");
            } else if (c.yaw < -deadzone) {
                held.add("yaw_left");
            }
            double delta = c.throttle - currentThrottle;
            if (delta > deadzone * 2) {
                held.add("throttle_up");
            } else if (delta < -deadzone * 2) {
                held.add("throttle_dn");
            }
            return held;
        }
    }
}
