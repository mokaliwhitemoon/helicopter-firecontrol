package com.helicopter.firecontrol.control;






















public final class ThrusterAllocator {

    
    public static final double DEFAULT_LAMBDA = 0.01;
    
    private static final int ADMM_ITER = 40;

    private ThrusterAllocator() {
    }

    











    public static Result solve(double[][] r, double[][] n, double[] fmax, double[] halfDeg,
                               double[] targetF, double[] targetT, double lambda) {
        int count = r.length;
        if (count == 0) {
            return new Result(new double[0][3], new double[3], new double[3], targetF, targetT);
        }
        if (n.length != count || fmax.length != count || halfDeg.length != count) {
            throw new IllegalArgumentException("推力器参数长度不一致");
        }

        int vars = 3 * count;

        
        double[][] A = buildA(r, count);
        double[] want = {targetF[0], targetF[1], targetF[2], targetT[0], targetT[1], targetT[2]};

        
        double[][] atA = new double[vars][vars];
        double[] atw = new double[vars];
        for (int i = 0; i < vars; i++) {
            for (int j = i; j < vars; j++) {
                double sum = 0.0;
                for (int k = 0; k < 6; k++) {
                    sum += A[k][i] * A[k][j];
                }
                atA[i][j] = sum;
                atA[j][i] = sum;
            }
            double sum = 0.0;
            for (int k = 0; k < 6; k++) {
                sum += A[k][i] * want[k];
            }
            atw[i] = sum;
        }

        
        double gamma = lambda + 1.0;
        double[][] q = new double[vars][vars];
        for (int i = 0; i < vars; i++) {
            System.arraycopy(atA[i], 0, q[i], 0, vars);
            q[i][i] += gamma;
        }

        int[] piv = luFactor(q);
        double[] z = new double[vars];
        double[] y = new double[vars];
        double[] rhs = new double[vars];

        for (int iter = 0; iter < ADMM_ITER; iter++) {
            for (int i = 0; i < vars; i++) {
                rhs[i] = atw[i] + (z[i] - y[i]);
            }
            double[] u = luSolve(q, piv, rhs);

            for (int i = 0; i < vars; i++) {
                z[i] = u[i] + y[i];
            }

            projectToFeasible(z, n, fmax, halfDeg, count);

            for (int i = 0; i < vars; i++) {
                y[i] += u[i] - z[i];
            }
        }

        
        double[] actualF = new double[3];
        double[] actualT = new double[3];
        double[][] forces = new double[count][3];
        for (int i = 0; i < count; i++) {
            double fx = z[3 * i];
            double fy = z[3 * i + 1];
            double fz = z[3 * i + 2];
            forces[i][0] = fx;
            forces[i][1] = fy;
            forces[i][2] = fz;

            actualF[0] += fx;
            actualF[1] += fy;
            actualF[2] += fz;

            double rx = r[i][0];
            double ry = r[i][1];
            double rz = r[i][2];
            
            actualT[0] += ry * fz - rz * fy;
            actualT[1] += rz * fx - rx * fz;
            actualT[2] += rx * fy - ry * fx;
        }

        return new Result(forces, actualF, actualT, targetF, targetT);
    }

    
    static double[][] buildA(double[][] r, int count) {
        double[][] a = new double[6][3 * count];
        for (int i = 0; i < count; i++) {
            
            a[0][3 * i] = 1.0;
            a[1][3 * i + 1] = 1.0;
            a[2][3 * i + 2] = 1.0;

            double rx = r[i][0];
            double ry = r[i][1];
            double rz = r[i][2];

            
            a[3][3 * i + 1] = -rz;
            a[3][3 * i + 2] = ry;

            a[4][3 * i] = rz;
            a[4][3 * i + 2] = -rx;

            a[5][3 * i] = -ry;
            a[5][3 * i + 1] = rx;
        }
        return a;
    }

    


    static void projectToFeasible(double[] u, double[][] n, double[] fmax, double[] halfDeg, int count) {
        for (int i = 0; i < count; i++) {
            double fx = u[3 * i];
            double fy = u[3 * i + 1];
            double fz = u[3 * i + 2];

            double nx = n[i][0];
            double ny = n[i][1];
            double nz = n[i][2];

            double cosTheta = Math.cos(Math.toRadians(halfDeg[i]));
            double sinTheta = Math.sin(Math.toRadians(halfDeg[i]));

            double mag = Math.sqrt(fx * fx + fy * fy + fz * fz);

            if (mag > 1.0e-12) {
                double par = fx * nx + fy * ny + fz * nz;
                if (par < cosTheta * mag) {
                    
                    double perpX = fx - par * nx;
                    double perpY = fy - par * ny;
                    double perpZ = fz - par * nz;
                    double perpMag = Math.sqrt(perpX * perpX + perpY * perpY + perpZ * perpZ);

                    if (par <= -sinTheta * mag) {
                        
                        fx = 0.0;
                        fy = 0.0;
                        fz = 0.0;
                        mag = 0.0;
                    } else if (perpMag > 1.0e-9 * mag) {
                        double invPerp = mag / perpMag;
                        fx = mag * cosTheta * nx + sinTheta * invPerp * perpX;
                        fy = mag * cosTheta * ny + sinTheta * invPerp * perpY;
                        fz = mag * cosTheta * nz + sinTheta * invPerp * perpZ;
                    } else if (par < 0.0) {
                        fx = 0.0;
                        fy = 0.0;
                        fz = 0.0;
                        mag = 0.0;
                    }
                }
            }

            
            double newMag = Math.sqrt(fx * fx + fy * fy + fz * fz);
            if (newMag > fmax[i] && newMag > 1.0e-12) {
                double s = fmax[i] / newMag;
                fx *= s;
                fy *= s;
                fz *= s;
            }

            u[3 * i] = fx;
            u[3 * i + 1] = fy;
            u[3 * i + 2] = fz;
        }
    }

    
    static int[] luFactor(double[][] a) {
        int n = a.length;
        int[] piv = new int[n];
        for (int j = 0; j < n; j++) {
            int p = j;
            for (int i = j + 1; i < n; i++) {
                if (Math.abs(a[i][j]) > Math.abs(a[p][j])) {
                    p = i;
                }
            }
            piv[j] = p;
            double[] tmp = a[j];
            a[j] = a[p];
            a[p] = tmp;

            if (Math.abs(a[j][j]) < 1.0e-14) {
                continue;
            }
            for (int ix = j + 1; ix < n; ix++) {
                a[ix][j] /= a[j][j];
                for (int k = j + 1; k < n; k++) {
                    a[ix][k] -= a[ix][j] * a[j][k];
                }
            }
        }
        return piv;
    }

    
    static double[] luSolve(double[][] lu, int[] piv, double[] b) {
        int n = b.length;
        double[] x = b.clone();

        for (int i = 0; i < n; i++) {
            double t = x[i];
            x[i] = x[piv[i]];
            x[piv[i]] = t;
        }
        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                x[i] -= lu[i][j] * x[j];
            }
        }
        for (int i = n - 1; i >= 0; i--) {
            for (int j = i + 1; j < n; j++) {
                x[i] -= lu[i][j] * x[j];
            }
            if (Math.abs(lu[i][i]) > 1.0e-14) {
                x[i] /= lu[i][i];
            }
        }
        return x;
    }

    
    public record Result(double[][] forces, double[] actualForce, double[] actualTorque,
                         double[] targetForce, double[] targetTorque) {

        
        public double forceError() {
            double err = 0.0;
            double norm = 0.0;
            for (int i = 0; i < 3; i++) {
                double d = actualForce[i] - targetForce[i];
                err += d * d;
                norm += targetForce[i] * targetForce[i];
            }
            return norm < 1.0e-12 ? Math.sqrt(err) : Math.sqrt(err / norm);
        }

        
        public double torqueError() {
            double err = 0.0;
            double norm = 0.0;
            for (int i = 0; i < 3; i++) {
                double d = actualTorque[i] - targetTorque[i];
                err += d * d;
                norm += targetTorque[i] * targetTorque[i];
            }
            return norm < 1.0e-12 ? Math.sqrt(err) : Math.sqrt(err / norm);
        }
    }
}
