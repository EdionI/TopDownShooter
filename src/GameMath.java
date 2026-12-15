public class GameMath {

    public static double[] getDirection(double startX, double startY,
                                 double targetX, double targetY) {

        double dx = targetX - startX;
        double dy = targetY - startY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0) {
            dx /= distance;
            dy /= distance;
        }

        return new double[]{dx, dy};
    }
}
