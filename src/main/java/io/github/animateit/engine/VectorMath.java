package io.github.animateit.engine;

public final class VectorMath {

    private VectorMath() {}

    public static final double DEG_TO_RAD = Math.PI / 180.0;
    public static final double RAD_TO_DEG = 180.0 / Math.PI;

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
        double nx = x * cosA + z * sinA;
        double nz = -x * sinA + z * cosA;
        return new double[]{nx, y, nz};
    }

    public static double[] rotateAroundX(double x, double y, double z, double angleDeg) {
        double rad = toRadians(angleDeg);
        double cosA = Math.cos(rad);
        double sinA = Math.sin(rad);
        double ny = y * cosA - z * sinA;
        double nz = y * sinA + z * cosA;
        return new double[]{x, ny, nz};
    }

    public static double[] rotateAroundZ(double x, double y, double z, double angleDeg) {
        double rad = toRadians(angleDeg);
        double cosA = Math.cos(rad);
        double sinA = Math.sin(rad);
        double nx = x * cosA - y * sinA;
        double ny = x * sinA + y * cosA;
        return new double[]{nx, ny, z};
    }

    public static double[] sphericalToCartesian(double radius, double thetaDeg, double phiDeg) {
        double thetaRad = toRadians(thetaDeg);
        double phiRad = toRadians(phiDeg);
        double x = radius * Math.sin(thetaRad) * Math.cos(phiRad);
        double y = radius * Math.cos(thetaRad);
        double z = radius * Math.sin(thetaRad) * Math.sin(phiRad);
        return new double[]{x, y, z};
    }

    public static double distance3D(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static double[] lerp(double x1, double y1, double z1, double x2, double y2, double z2, double t) {
        return new double[]{
            x1 + (x2 - x1) * t,
            y1 + (y2 - y1) * t,
            z1 + (z2 - z1) * t
        };
    }

    public static double[] helixPoint(double angleDeg, double radius, double height, double turns) {
        double rad = toRadians(angleDeg);
        double x = radius * Math.cos(rad * turns);
        double y = (angleDeg / 360.0) * height;
        double z = radius * Math.sin(rad * turns);
        return new double[]{x, y, z};
    }

    public static double[] waveDisplacement(double angleDeg, double amplitude, double frequency) {
        double rad = toRadians(angleDeg);
        double displacement = amplitude * Math.sin(frequency * rad);
        return new double[]{displacement, 0, 0};
    }
}
