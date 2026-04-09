package com.example.space_api.util;

public class MathUtils {

    private static final double EPS = 1e-9;

    public static double distance3d(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        return Math.sqrt(dx*dx + dy*dy + dz*dz);
    }

    public static double distance2d(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1, dy = y2 - y1;
        return Math.sqrt(dx*dx + dy*dy);
    }

    // Расстояние от точки до луча, исходящего из (0,0) в направлении (dirX, dirY)
    public static double distancePointToRay(double px, double py, double dirX, double dirY) {
        double dot = px * dirX + py * dirY;
        double len2 = dirX*dirX + dirY*dirY;
        if (len2 < EPS) return distance2d(px, py, 0, 0);
        double t = Math.max(0, dot / len2);
        double closestX = t * dirX;
        double closestY = t * dirY;
        return distance2d(px, py, closestX, closestY);
    }

    // Пересекает ли луч (0,0)->(dirX,dirY) сферу с центром (cx,cy) и радиусом r
    public static boolean rayIntersectsSphere(double cx, double cy, double radius, double dirX, double dirY) {
        return distancePointToRay(cx, cy, dirX, dirY) <= radius + EPS;
    }

    // Угловая позиция на орбите в момент t (градусы)
    public static double orbitalAngle(double initialAngle, double angularVelocity, double timeSec, boolean clockwise) {
        double angle = initialAngle + angularVelocity * timeSec * (clockwise ? -1 : 1);
        // Нормализация в [0, 360)
        angle = angle % 360;
        return angle < 0 ? angle + 360 : angle;
    }

    // Координаты точки на круговой орбите
    public static double[] orbitalPosition(double parentX, double parentY, double orbitRadius, double angleDeg) {
        double rad = Math.toRadians(angleDeg);
        return new double[] {
                parentX + orbitRadius * Math.cos(rad),
                parentY + orbitRadius * Math.sin(rad)
        };
    }

    // Округление до 1 знака после запятой
    public static double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}