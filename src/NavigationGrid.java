import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Comparator;


public class NavigationGrid {
    int cellSize = 25;
    int clearance = 0;
    double avoidanceRange = 50;
    double maxWeight = 5;


    int columns;
    int rows;

    boolean[][] blocked;
    double[][] cost;
    double[][] weight;

    double[][] directionX;
    double[][] directionY;

    NavigationGrid(int worldWidth, int worldHeight){
        columns = worldWidth/cellSize;
        rows = worldHeight/cellSize;

        blocked = new boolean[columns][rows];
        cost = new double[columns][rows];
        weight = new double[columns][rows];

        directionX = new double[columns][rows];
        directionY = new double[columns][rows];
    }


    public double[] getZombieDirection(double x, double y){
        int cellX = (int) Math.floor(x/cellSize);
        int cellY = (int) Math.floor(y/cellSize);

        if (cellX < 0 || cellX >= columns ||
                cellY < 0 || cellY >= rows) {
            return new double[]{0, 0};
        }

        return new double[]{directionX[cellX][cellY], directionY[cellX][cellY]};

    }

    public void updateBlockedCells(ArrayList<Obstacle> obstacles){
        for(Obstacle o : obstacles){


            int x = (int) Math.floor((o.x  - clearance)/ cellSize);
            int y = (int) Math.floor((o.y - clearance )/ cellSize);


            int endX = (int) Math.ceil((o.x + o.width + clearance) / cellSize);
            int endY = (int) Math.ceil((o.y + o.height + clearance) / cellSize);


            x = Math.max(0, x);
            y = Math.max(0, y);

            endX = Math.min(columns, endX);
            endY = Math.min(rows, endY);


            for (int i = x; i < endX; i++) {
                for (int j = y; j < endY; j++) {
                    blocked[i][j] = true;
                }
            }

        }

    }


    public void generateDistanceField(double targetX, double targetY) {
        int gridX = (int) (targetX / cellSize);
        int gridY = (int) (targetY / cellSize);

        //initializing cell costs
        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {
                cost[x][y] = Double.POSITIVE_INFINITY;
                directionX[x][y] = 0;
                directionY[x][y] = 0;
            }
        }

        if (gridX < 0 || gridX >= columns ||
                gridY < 0 || gridY >= rows) {
            return;
        }

        if (blocked[gridX][gridY]) {
            return;
        }

        cost[gridX][gridY] = 0; // target cell

        PriorityQueue<GridCell> queue = new PriorityQueue<>(
                Comparator.comparingDouble(cell -> cell.cost)
        );

        queue.add(new GridCell(gridX, gridY, 0));

        int[][] offsets = {
                {-1, -1}, {0, -1}, {1, -1},
                {-1,  0},          {1,  0},
                {-1,  1}, {0,  1}, {1,  1}
        };


        double[][] directions = {
                {-0.7071, -0.7071}, {0, -1}, {0.7071, -0.7071},
                {-1,  0},                          {1,  0},
                {-0.7071,  0.7071}, {0,  1}, {0.7071,  0.7071}
        };



        while (!queue.isEmpty()){
            GridCell current = queue.poll();

            if (current.cost > cost[current.x][current.y]) {
                continue;
            }

            for(int i = 0; i < offsets.length; i++) {

                int neighbourX = current.x + offsets[i][0];
                int neighbourY = current.y + offsets[i][1];

                // Ignore cells outside the map
                if (neighbourX < 0 || neighbourX >= columns ||
                        neighbourY < 0 || neighbourY >= rows) {
                    continue;
                }

                // Ignore blocked cells
                if (blocked[neighbourX][neighbourY]) {
                    continue;
                }

                double movementCost = 1.0;

                if (offsets[i][0] != 0 && offsets[i][1] != 0) {
                    movementCost = Math.sqrt(2); // for diagonals Pythagorean theorem
                    if (blocked[neighbourX][current.y] ||
                            blocked[current.x][neighbourY]) {
                        continue; //check corner cutting
                    }
                }

                double averageWeight = (
                        weight[current.x][current.y] +
                                weight[neighbourX][neighbourY]) / 2.0;

                double newCost = cost[current.x][current.y]
                        + movementCost * averageWeight;;

                if (newCost < cost[neighbourX][neighbourY]) {
                    cost[neighbourX][neighbourY] = newCost;
                    queue.add(new GridCell(neighbourX, neighbourY, newCost));

                    directionX[neighbourX][neighbourY] = -directions[i][0];
                    directionY[neighbourX][neighbourY] = -directions[i][1]; //reversing


                }

            }


        }


    }

    public void updateWeights(ArrayList<Obstacle> obstacles) {

        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {

                weight[x][y] = 1.0;

                if (blocked[x][y]) {
                    continue;
                }

                // Center of the cell in world coordinates
                double centerX = x * cellSize + cellSize / 2.0;
                double centerY = y * cellSize + cellSize / 2.0;

                for (Obstacle o : obstacles) {

                    // Find the closest point on the obstacle
                    double closestX = Math.max(o.x,
                            Math.min(centerX, o.x + o.width));

                    double closestY = Math.max(o.y,
                            Math.min(centerY, o.y + o.height));

                    // Distance from the cell to the obstacle
                    double dx = centerX - closestX;
                    double dy = centerY - closestY;

                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance < avoidanceRange) {

                        // Higher value when closer to the obstacle
                        double strength = 1.0 - distance / avoidanceRange;

                        double newWeight = 1.0 + strength * (maxWeight - 1.0);

                        // Keep the strongest obstacle weight
                        weight[x][y] = Math.max(weight[x][y], newWeight);
                    }
                }
            }
        }
    }

    private static class GridCell {
        int x;
        int y;
        double cost;

        GridCell(int x, int y, double cost){
            this.x = x;
            this.y = y;
            this.cost = cost;
        }

    }

}