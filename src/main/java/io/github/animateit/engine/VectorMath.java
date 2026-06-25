package io.github.animateit.engine;

public final class VectorMath {

    private VectorMath() {}

    public static final double DEG_TO_RAD = Math.PI / 180.0;
    public static final double RAD_TO_DEG = 180.0 / Math.PI;
    public static final double TWO_PI = 2.0 * Math.PI;

    public static double wrapAngle(double angle) {
        return ((angle % 360.0) + 360.0) % 360.0;
    }

    public static double toRadians(double degrees) {
        return degrees * DEG_TO_RAD;
    }

    public static double toDegrees(double radians) {
        return radians * RAD_TO_DEG;
    }

    public static double sin(double angleDeg) {
        return Math.sin(toRadians(angleDeg));
    }

    public static double cos(double angleDeg) {
        return Math.cos(toRadians(angleDeg));
    }

    public static double[] rotateAroundY(double x, double y, double z, double angleDeg) {
        double rad = toRadians(angleDeg);
        double cosA = Math.cos(rad);
        double sinA = Math.sin(rad);
        return new double[]{x * cosA + z * sinA, y, -x * sinA + z * cosA};
    }

    public static double[] rotateAroundX(double x, double y, double z, double angleDeg) {
        double rad = toRadians(angleDeg);
        double cosA = Math.cos(rad);
        double sinA = Math.sin(rad);
        return new double[]{x, y * cosA - z * sinA, y * sinA + z * cosA};
    }

    public static double[] rotateAroundZ(double x, double y, double z, double angleDeg) {
        double rad = toRadians(angleDeg);
        double cosA = Math.cos(rad);
        double sinA = Math.sin(rad);
        return new double[]{x * cosA - y * sinA, x * sinA + y * cosA, z};
    }

    public static double[] rotateArbitrary(double x, double y, double z, double ax, double ay, double az, double angleDeg) {
        double len = Math.sqrt(ax * ax + ay * ay + az * az);
        if (len < 1e-10) return new double[]{x, y, z};
        ax /= len; ay /= len; az /= len;
        double rad = toRadians(angleDeg);
        double cosA = Math.cos(rad);
        double sinA = Math.sin(rad);
        double dot = x * ax + y * ay + z * az;
        double crossX = y * az - z * ay;
        double crossY = z * ax - x * az;
        double crossZ = x * ay - y * ax;
        double nx = x * cosA + crossX * sinA + ax * dot * (1.0 - cosA);
        double ny = y * cosA + crossY * sinA + ay * dot * (1.0 - cosA);
        double nz = z * cosA + crossZ * sinA + az * dot * (1.0 - cosA);
        return new double[]{nx, ny, nz};
    }

    public static double[] sphericalToCartesian(double radius, double thetaDeg, double phiDeg) {
        double thetaRad = toRadians(thetaDeg);
        double phiRad = toRadians(phiDeg);
        return new double[]{
            radius * Math.sin(thetaRad) * Math.cos(phiRad),
            radius * Math.cos(thetaRad),
            radius * Math.sin(thetaRad) * Math.sin(phiRad)
        };
    }

    public static double[] helixPoint(double angleDeg, double radius, double height, double turns) {
        double rad = toRadians(angleDeg);
        return new double[]{
            radius * Math.cos(rad * turns),
            (angleDeg / 360.0) * height,
            radius * Math.sin(rad * turns)
        };
    }

    public static double[] cubicBezier(double t, double[] p0, double[] p1, double[] p2, double[] p3) {
        double u = 1.0 - t;
        double uu = u * u;
        double uuu = uu * u;
        double tt = t * t;
        double ttt = tt * t;
        return new double[]{
            uuu * p0[0] + 3.0 * uu * t * p1[0] + 3.0 * u * tt * p2[0] + ttt * p3[0],
            uuu * p0[1] + 3.0 * uu * t * p1[1] + 3.0 * u * tt * p2[1] + ttt * p3[1],
            uuu * p0[2] + 3.0 * uu * t * p1[2] + 3.0 * u * tt * p2[2] + ttt * p3[2]
        };
    }

    public static double[] lerp(double x1, double y1, double z1, double x2, double y2, double z2, double t) {
        return new double[]{
            x1 + (x2 - x1) * t,
            y1 + (y2 - y1) * t,
            z1 + (z2 - z1) * t
        };
    }

    public static double distance3D(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static double[] normalize(double x, double y, double z) {
        double len = Math.sqrt(x * x + y * y + z * z);
        if (len < 1e-10) return new double[]{0, 0, 0};
        return new double[]{x / len, y / len, z / len};
    }

    public static double[] cross(double ax, double ay, double az, double bx, double by, double bz) {
        return new double[]{
            ay * bz - az * by,
            az * bx - ax * bz,
            ax * by - ay * bx
        };
    }

    public static double dot(double ax, double ay, double az, double bx, double by, double bz) {
        return ax * bx + ay * by + az * bz;
    }

    public static double[] waveDisplacement(double angleDeg, double amplitude, double frequency) {
        double displacement = amplitude * Math.sin(frequency * toRadians(angleDeg));
        return new double[]{displacement, 0, 0};
    }

    public static double noise2D(double x, double z) {
        int xi = (int) Math.floor(x);
        int zi = (int) Math.floor(z);
        double xf = x - xi;
        double zf = z - zi;
        double u = fade(xf);
        double v = fade(zf);
        double a = grad2D(xi, zi, xf, zf);
        double b = grad2D(xi + 1, zi, xf - 1, zf);
        double c = grad2D(xi, zi + 1, xf, zf - 1);
        double d = grad2D(xi + 1, zi + 1, xf - 1, zf - 1);
        return lerpDouble(lerpDouble(a, b, u), lerpDouble(c, d, u), v);
    }

    public static double noise3D(double x, double y, double z) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int zi = (int) Math.floor(z);
        double xf = x - xi;
        double yf = y - yi;
        double zf = z - zi;
        double u = fade(xf);
        double v = fade(yf);
        double w = fade(zf);
        double a = grad3D(xi, yi, zi, xf, yf, zf);
        double b = grad3D(xi + 1, yi, zi, xf - 1, yf, zf);
        double c = grad3D(xi, yi + 1, zi, xf, yf - 1, zf);
        double d = grad3D(xi + 1, yi + 1, zi, xf - 1, yf - 1, zf);
        double e = grad3D(xi, yi, zi + 1, xf, yf, zf - 1);
        double f = grad3D(xi + 1, yi, zi + 1, xf - 1, yf, zf - 1);
        double g = grad3D(xi, yi + 1, zi + 1, xf, yf - 1, zf - 1);
        double h = grad3D(xi + 1, yi + 1, zi + 1, xf - 1, yf - 1, zf - 1);
        return lerpDouble(
            lerpDouble(lerpDouble(a, b, u), lerpDouble(c, d, u), v),
            lerpDouble(lerpDouble(e, f, u), lerpDouble(g, h, u), v),
            w
        );
    }

    private static double fade(double t) { return t * t * t * (t * (t * 6.0 - 15.0) + 10.0); }
    private static double lerpDouble(double a, double b, double t) { return a + t * (b - a); }

    private static double grad2D(int xi, int zi, double xf, double zf) {
        int h = (xi * 7 + zi * 131) & 15;
        return ((h & 1) == 0 ? xf : -xf) + ((h & 2) == 0 ? zf : -zf);
    }

    private static double grad3D(int xi, int yi, int zi, double xf, double yf, double zf) {
        int h = (xi * 7 + yi * 131 + zi * 337) & 15;
        double u = h < 8 ? xf : yf;
        double v = h < 4 ? yf : (h == 12 || h == 14 ? xf : zf);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }
}
