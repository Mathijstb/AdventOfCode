package day20;

import drawUtils.DrawGrid;
import drawUtils.Images;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class GridPainter {

    private static Map<StateType, Consumer<DrawGrid.DrawParameters>> getPaintMap(Map<Point, State> pointStateMap) {
        Map<StateType, Consumer<DrawGrid.DrawParameters>> paintMap = new HashMap<>();
        Set<Teleport> teleports = pointStateMap.values().stream().filter(s -> s.getType() == StateType.TELEPORT).map(State::getTeleport).collect(Collectors.toSet());
        Map<Teleport, Color> teleportColors = new HashMap<>();
        teleports.forEach(teleport -> {
            Random rand = new Random();
            teleportColors.put(teleport, new Color(rand.nextFloat(), rand.nextFloat(), rand.nextFloat()));
        });
        paintMap.put(StateType.OPEN, dp -> dp.g2d().drawImage(Images.getImage("dot.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null));
        paintMap.put(StateType.WALL, dp -> dp.g2d().drawImage(Images.getImage("wall.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null));
        paintMap.put(StateType.START, dp -> dp.g2d().drawImage(Images.getImage("dot.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null));
        paintMap.put(StateType.FINISH, dp -> dp.g2d().drawImage(Images.getImage("dot.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null));
        paintMap.put(StateType.TELEPORT, dp -> dp.g2d().drawImage(Images.getImage("dot.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null));
        paintMap.put(StateType.TELEPORT_OUTEREXT, dp -> {
            Teleport teleport = pointStateMap.get(dp.gridPoint()).getTeleport();
            if (teleport.label.equals("AA")) {
                dp.g2d().drawImage(Images.getImage("start.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null);
            }
            else if (teleport.label.equals("ZZ")) {
                dp.g2d().drawImage(Images.getImage("finish.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null);
            }
            else {
                Color color = teleportColors.get(teleport);
                dp.g2d().setColor(color);
                dp.g2d().fillRect(dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize());
            }
        });
        paintMap.put(StateType.TELEPORT_INNEREXT, dp -> {
            Teleport teleport = pointStateMap.get(dp.gridPoint()).getTeleport();
            if (teleport.label.equals("AA")) {
                dp.g2d().drawImage(Images.getImage("start.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null);
            }
            else if (teleport.label.equals("ZZ")) {
                dp.g2d().drawImage(Images.getImage("finish.png"), dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize(), null);
            }
            else {
                Color color = teleportColors.get(teleport);
                dp.g2d().setColor(color);
                dp.g2d().fillOval(dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize());
            }
        });
        paintMap.put(StateType.POSITION, dp -> {
            dp.g2d().setColor(Color.BLUE);
            dp.g2d().fillRect(dp.drawPoint().x, dp.drawPoint().y, dp.blockSize(), dp.blockSize());
        });
        return paintMap;
    }

    private Map<Point, StateType> drawMap;
    private DrawGrid<StateType> drawGrid;
    private static Map<StateType, Consumer<DrawGrid.DrawParameters>> paintMap;

    public GridPainter(Map<Point, State> pointStateMap) {
        if (paintMap == null) {
            paintMap = getPaintMap(pointStateMap);
        }
        drawMap = new HashMap<>();
        pointStateMap.forEach((key, value) -> drawMap.put(key, value.getType()));
        drawGrid = new DrawGrid<>("Portal maze", StateType.class, drawMap, StateType.EMPTY, paintMap);
        drawGrid.setLocation(0,0);
        drawGrid.setSize(400, 400);
    }

    public void draw(List<Point> shortestRoute, int speedInMs) {
        for (Point position: shortestRoute) {
            drawMap.put(position, StateType.POSITION);
            drawGrid.repaint(0);
            try {
                Thread.sleep(speedInMs);
            }
            catch (InterruptedException e) {
                throw new RuntimeException("Interrupted");
            }
        }
    }
}
