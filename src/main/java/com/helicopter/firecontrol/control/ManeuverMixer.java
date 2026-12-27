package com.helicopter.firecontrol.control;

import java.util.ArrayList;
import java.util.List;











































public final class ManeuverMixer {

    






    public static final class Speed {
        
        public static final double VERTICAL = 5.0;
        
        public static final double LATERAL = 4.0;
        
        public static final double LONGITUDINAL = 6.0;
        
        public static final double YAW_RATE = 60.0;
        
        public static final double PITCH_RATE = 45.0;

        private Speed() {
        }
    }

    
    private static final double TICKS_PER_SECOND = 20.0;

    





    private static final double FRESHNESS_SLACK = 1.5;

    
    public record Geometry(double[] offset, double[] normal, double maxThrust, double halfAngleDeg) {
    }

    
    public record Profile(
            
            int bindingIndex,
            
            double liftWeight,
            
            double lateralWeight,
            
            double longitudinalWeight,
            
            double yawWeight,
            
            double pitchWeight) {

        
        public boolean canLift() {
            return liftWeight > 1.0e-6;
        }

        
        public boolean canMoveHorizontally() {
            return lateralWeight > 1.0e-6 || longitudinalWeight > 1.0e-6;
        }
    }

    
    public record Output(double[][] forces, String warning) {

        
        public boolean anyForce() {
            for (double[] f : forces) {
                if (f[0] * f[0] + f[1] * f[1] + f[2] * f[2] > 1.0e-12) {
                    return true;
                }
            }
            return false;
        }

        
        public boolean hasWarning() {
            return warning != null && !warning.isEmpty();
        }
    }

    
    public static final class Mixer {
        
        private double[][] lastUnit = new double[0][];

        
        public double[][] lastUnit() {
            return lastUnit;
        }

        
        private void remember(double[][] forces) {
            double[][] next = new double[forces.length][];
            for (int i = 0; i < forces.length; i++) {
                double[] f = forces[i];
                double mag = Math.sqrt(f[0] * f[0] + f[1] * f[1] + f[2] * f[2]);
                next[i] = mag > 1.0e-9
                        ? new double[]{f[0] / mag, f[1] / mag, f[2] / mag}
                        : null;
            }
            this.lastUnit = next;
        }

        
        public void forget() {
            this.lastUnit = new double[0][];
        }
    }

    private ManeuverMixer() {
    }

    

    









    public static List<Profile> analyze(List<Geometry> geometries) {
        return analyze(geometries, null);
    }

    












    public static List<Profile> analyze(List<Geometry> geometries,
                                        List<String> axes) {
        List<Profile> out = new ArrayList<>(geometries.size());
        for (int i = 0; i < geometries.size(); i++) {
            Geometry g = geometries.get(i);
            double[] n = normalize(g.normal());
            
            double up = Math.abs(n[1]);
            double side = Math.abs(n[0]);
            double front = Math.abs(n[2]);

            
            double armSide = Math.abs(g.offset()[0]);
            double armFront = Math.abs(g.offset()[2]);
            double armUp = Math.abs(g.offset()[1]);

            
            
            
            
            
            
            
            double yaw = Math.abs(g.offset()[2] * n[0] - g.offset()[0] * n[2]);
            
            double pitch = up * armFront + front * armUp;

            double liftW = up * up;
            double lateralW = side * side;
            double longW = front * front;

            
            
            String axis = (axes != null && i < axes.size()) ? axes.get(i) : null;
            if (axis != null) {
                switch (axis) {
                    case "LIFT" -> {
                        liftW = 1.0;
                        lateralW = 0.0;
                        longW = 0.0;
                    }
                    case "LATERAL" -> {
                        liftW = 0.0;
                        lateralW = 1.0;
                        longW = 0.0;
                    }
                    case "LONGITUDINAL" -> {
                        liftW = 0.0;
                        lateralW = 0.0;
                        longW = 1.0;
                    }
                    
                    default -> {
                    }
                }
            }

            out.add(new Profile(i,
                    liftW,
                    lateralW,
                    longW,
                    yaw,
                    pitch));
        }
        return out;
    }

    

    








    public record Inputs(double lift, double lateral, double longitudinal, double yaw, double pitch) {
        public static Inputs idle() {
            return new Inputs(0, 0, 0, 0, 0);
        }

        
        public boolean any() {
            return Math.abs(lift) > 1.0e-6 || Math.abs(lateral) > 1.0e-6
                    || Math.abs(longitudinal) > 1.0e-6 || Math.abs(yaw) > 1.0e-6
                    || Math.abs(pitch) > 1.0e-6;
        }
    }

    


















    public static Output resolve(List<Geometry> geometries,
                                 List<Profile> profiles,
                                 Inputs inputs,
                                 double mass,
                                 double gravity,
                                 Mixer mixer) {
        int count = geometries.size();
        double[][] forces = new double[count][3];
        if (count == 0) {
            return new Output(forces, "没有绑定任何推力器 —— 手持扳手右键火控方块开始绑定螺旋桨");
        }

        
        
        
        
        double hoverForce = 0.0;
        if (mass > 0 && gravity > 0) {
            double weight = 0.0;
            for (Profile p : profiles) {
                weight += p.liftWeight();
            }
            if (weight > 1.0e-6) {
                hoverForce = mass * gravity;   
            }
        }
        if (!Double.isFinite(hoverForce)) {
            hoverForce = 0.0;
        }

        
        
        
        
        
        double verticalTotal = 0.0;
        if (mass > 0) {
            verticalTotal = mass * Speed.VERTICAL * clampInput(inputs.lift());
            
        }
        double lateralTotal = mass > 0 ? mass * Speed.LATERAL * clampInput(inputs.lateral()) : 0.0;
        double longitudinalTotal = mass > 0 ? mass * Speed.LONGITUDINAL * clampInput(inputs.longitudinal()) : 0.0;

        String warning = null;

        

        boolean hasLift = false;
        boolean hasLateral = false;
        boolean hasLongitudinal = false;
        for (Profile p : profiles) {
            if (p.canLift()) {
                hasLift = true;
            }
            if (p.lateralWeight() > 1.0e-6) {
                hasLateral = true;
            }
            if (p.longitudinalWeight() > 1.0e-6) {
                hasLongitudinal = true;
            }
        }

        
        
        if (!hasLift) {
            warning = "没有负责上下（升力）的螺旋桨 —— 需要陀螺仪螺旋桨轴承，且必须朝上安装";
        }

        
        double needLift = hoverForce + verticalTotal;
        boolean liftApplied = distribute(geometries, profiles, 1, needLift, forces, mixer, 0.0);

        
        
        
        
        
        
        if (hasLift && !liftApplied && needLift > 1.0e-9 && warning == null) {
            warning = "升力桨全部朝向反方向，未被分配到任何升力 —— "
                    + "螺旋桨只能朝自己法线正向吹，请把升力桨翻转到朝上";
        }

        if (Math.abs(lateralTotal) > 1.0e-9) {
            if (hasLateral) {
                distribute(geometries, profiles, 0, lateralTotal, forces, mixer, 0.0);
            } else if (warning == null) {
                
                warning = "没有可控制左右的螺旋桨（需要普通螺旋桨轴承朝东西方向）";
            }
        }

        if (Math.abs(longitudinalTotal) > 1.0e-9) {
            if (hasLongitudinal) {
                distribute(geometries, profiles, 2, longitudinalTotal, forces, mixer, 0.0);
            } else if (hasLateral) {
                
                distribute(geometries, profiles, 2, longitudinalTotal, forces, mixer, 0.0);
            } else if (warning == null) {
                warning = "没有可控制前后的螺旋桨";
            }
        }

        
        
        
        if (Math.abs(inputs.pitch()) > 1.0e-6 && mass > 0) {
            double pitchForceTotal = mass * Speed.PITCH_RATE * clampInput(inputs.pitch());
                distribute(geometries, profiles, 3, pitchForceTotal, forces, mixer, 0.0);
        }

        
        if (Math.abs(inputs.yaw()) > 1.0e-6) {
            distributeYaw(geometries, profiles, inputs.yaw(), forces, mixer);
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        for (int i = 0; i < count; i++) {
            if (!isFinite(forces[i])) {
                forces[i][0] = 0.0;
                forces[i][1] = 0.0;
                forces[i][2] = 0.0;
                continue;
            }
            double max = geometries.get(i).maxThrust();
            double mag = Math.sqrt(forces[i][0] * forces[i][0]
                    + forces[i][1] * forces[i][1] + forces[i][2] * forces[i][2]);
            if (!(max > 1.0e-9)) {
                
                forces[i][0] = 0.0;
                forces[i][1] = 0.0;
                forces[i][2] = 0.0;
                continue;
            }
            if (mag > max) {
                double s = max / mag;
                forces[i][0] *= s;
                forces[i][1] *= s;
                forces[i][2] *= s;
            }
        }

        mixer.remember(forces);
        return new Output(forces, warning);
    }

    








    private static boolean distribute(List<Geometry> geometries, List<Profile> profiles,
                                   int axisIndex, double totalForce,
                                   double[][] forces, Mixer mixer, double unused) {
        if (Math.abs(totalForce) < 1.0e-9) {
            return false;
        }
        double dirSign = totalForce >= 0 ? 1.0 : -1.0;
        double absTotal = Math.abs(totalForce);

        
        int count = geometries.size();
        double[] w = new double[count];
        double weightSum = 0.0;
        double[] targetDir = switch (axisIndex) {
            case 0 -> new double[]{dirSign, 0, 0};
            case 1 -> new double[]{0, dirSign, 0};
            case 2 -> new double[]{0, 0, dirSign};
            default -> new double[]{0, dirSign, 0};
        };

        for (int i = 0; i < count; i++) {
            Profile p = profiles.get(i);
            Geometry g = geometries.get(i);
            double capability = switch (axisIndex) {
                case 0 -> p.lateralWeight();
                case 1 -> p.liftWeight();
                case 2 -> p.longitudinalWeight();
                default -> p.pitchWeight();
            };
            if (capability <= 1.0e-6) {
                continue;
            }
            double[] n = normalize(g.normal());

            
            
            double aligned = dot(n, targetDir);
            if (aligned <= 1.0e-6) {
                
                continue;
            }

            
            double cosLimit = Math.cos(Math.toRadians(g.halfAngleDeg()));
            if (aligned < cosLimit) {
                
                
                aligned = aligned * aligned;
            }

            double fresh = 1.0;
            if (mixer != null) {
                double[] prev = mixer.lastUnit().length > i ? mixer.lastUnit()[i] : null;
                if (prev != null) {
                    
                    double cosFresh = Math.cos(Math.toRadians(g.halfAngleDeg() * FRESHNESS_SLACK));
                    double dotPrev = dot(prev, targetDir);
                    if (dotPrev < cosFresh) {
                        fresh = 0.0;   
                    }
                }
            }

            w[i] = capability * aligned * fresh;
            weightSum += w[i];
        }

        if (weightSum <= 1.0e-9) {
            
            
            
            
            return false;
        }

        
        
        
        
        
        for (int i = 0; i < count; i++) {
            if (w[i] <= 1.0e-9) {
                continue;
            }
            double share = absTotal * w[i] / weightSum;
            double[] n = normalize(geometries.get(i).normal());
            forces[i][0] += n[0] * share;
            forces[i][1] += n[1] * share;
            forces[i][2] += n[2] * share;
        }

        
        
        
        
        return true;   
    }

    


















    private static void distributeYaw(List<Geometry> geometries, List<Profile> profiles,
                                      double yawInput, double[][] forces, Mixer mixer) {
        int count = geometries.size();
        double weightSum = 0.0;
        double[] w = new double[count];

        for (int i = 0; i < count; i++) {
            Profile p = profiles.get(i);
            if (p.yawWeight() <= 1.0e-6) {
                continue;
            }
            Geometry g = geometries.get(i);
            double[] n = normalize(g.normal());
            
            
            double tauY = g.offset()[2] * n[0] - g.offset()[0] * n[2];
            if (Math.abs(tauY) < 1.0e-6) {
                continue;   
            }
            
            if (tauY * yawInput < 0) {
                continue;
            }
            
            if (mixer != null) {
                double[] prev = mixer.lastUnit().length > i ? mixer.lastUnit()[i] : null;
                if (prev != null) {
                    double dot = dot(prev, n);
                    double cosFresh = Math.cos(Math.toRadians(g.halfAngleDeg() * FRESHNESS_SLACK));
                    if (dot < cosFresh) {
                        continue;
                    }
                }
            }
            w[i] = p.yawWeight() * Math.abs(tauY);
            weightSum += w[i];
        }

        if (weightSum <= 1.0e-9) {
            return;
        }

        
        for (int i = 0; i < count; i++) {
            if (w[i] <= 1.0e-9) {
                continue;
            }
            double[] n = normalize(geometries.get(i).normal());
            double share = Math.abs(yawInput) * w[i] / weightSum;
            double horiz = Math.sqrt(n[0] * n[0] + n[2] * n[2]);
            if (horiz < 1.0e-6) {
                continue;
            }
            double s = 1.0 / horiz;
            forces[i][0] += n[0] * s * share;
            forces[i][2] += n[2] * s * share;
        }
    }

    

    private static double clampInput(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }

    private static double[] normalize(double[] v) {
        double len = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (len < 1.0e-9) {
            return new double[]{0, 1, 0};
        }
        return new double[]{v[0] / len, v[1] / len, v[2] / len};
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static boolean isFinite(double[] v) {
        return Double.isFinite(v[0]) && Double.isFinite(v[1]) && Double.isFinite(v[2]);
    }

    
    public static String describe(Profile p) {
        List<String> parts = new ArrayList<>();
        if (p.canLift()) {
            parts.add("上下");
        }
        if (p.lateralWeight() > 1.0e-6) {
            parts.add("左右");
        }
        if (p.longitudinalWeight() > 1.0e-6) {
            parts.add("前后");
        }
        if (p.yawWeight() > 1.0e-6) {
            parts.add("偏航");
        }
        if (parts.isEmpty()) {
            return "不产生推力";
        }
        return String.join("+", parts);
    }
}
