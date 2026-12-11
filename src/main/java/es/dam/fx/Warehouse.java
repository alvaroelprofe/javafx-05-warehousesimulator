package es.dam.fx;
import java.util.*;
import java.io.*;
import java.nio.file.*;
public class Warehouse {
    public static final int COLS = 14, ROWS = 9;
    public record Cell(int x, int y) {
        public boolean inside() {
            return x >= 0 && x<COLS && y >= 0 && y<ROWS;
        }
    }
    public record Robot(int id, Cell pos, Cell target, boolean order) {
    }
    private final Set<Cell> walls = new HashSet<>();
    private final Map<Integer, Robot> robots = new LinkedHashMap<>();
    private int done;
    public Warehouse() {
        robots.put(1, new Robot(1, new Cell(1, 1), null, false));
        robots.put(2, new Robot(2, new Cell(2, 6), null, false));
        walls.add(new Cell(6, 3));
        walls.add(new Cell(6, 4));
    }
    public Set<Cell> walls() {
        return Set.copyOf(walls);
    }
    public List<Robot> robots() {
        return List.copyOf(robots.values());
    }
    public int done() {
        return done;
    }
    public Robot robot(int id) {
        return Objects.requireNonNull(robots.get(id));
    }
    public boolean toggle(Cell c) {
        if (!c.inside() || robots.values().stream().anyMatch(r -> r.pos.equals(c) || c.equals(r.target)))return false;
        if (!walls.remove(c))walls.add(c);
        return true;
    }
    public boolean target(int id, Cell c, boolean order) {
        Robot r = robot(id);
        if (!c.inside() || walls.contains(c) || r.pos.equals(c) || r.order)return false;
        robots.put(id, new Robot(id, r.pos, c, order));
        return true;
    }
    public boolean move(int id, int dx, int dy) {
        if (Math.abs(dx) + Math.abs(dy) != 1)return false;
        Robot r = robot(id);
        Cell c = new Cell(r.pos.x + dx, r.pos.y + dy);
        if (!c.inside() || walls.contains(c) || robots.values().stream().anyMatch(other -> other.id != id && other.pos.equals(c)))return false;
        boolean reached = c.equals(r.target);
        if (reached && r.order)done++;
        robots.put(id, new Robot(id, c, reached ? null:r.target, reached ? false:r.order));
        return true;
    }
    public void tick() {
        for (Robot r:robots()) {
            if (r.target == null)continue;
            int dx = Integer.compare(r.target.x, r.pos.x), dy = Integer.compare(r.target.y, r.pos.y);
            if (dx != 0 && move(r.id, dx, 0))continue;
            if (dy != 0)move(r.id, 0, dy);
        }
    }
    public void save(Path file)throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("done;" + done);
        for (Cell c:walls)lines.add("wall;" + c.x + ";" + c.y);
        for (Robot r:robots()) {
            lines.add("robot;" + r.id + ";" + r.pos.x + ";" + r.pos.y + ";" + (r.target == null ? "-1;-1":r.target.x + ";" + r.target.y) + ";" + r.order);
        }
        Files.write(file, lines);
    }
    public static Warehouse load(Path file)throws IOException {
        Warehouse w = new Warehouse();
        w.walls.clear();
        w.robots.clear();
        boolean header = false;
        try {
            for (String line:Files.readAllLines(file)) {
                String[] f = line.split(";", - 1);
                switch (f[0]) {
                    case "done" -> {
                        if (header || f.length != 2)throw new IllegalArgumentException();
                        header = true;
                        w.done = Integer.parseInt(f[1]);
                    }
                    case "wall" -> {
                        if (f.length != 3)throw new IllegalArgumentException();
                        Cell c = new Cell(Integer.parseInt(f[1]), Integer.parseInt(f[2]));
                        if (!c.inside() || !w.walls.add(c))throw new IllegalArgumentException();
                    }
                    case "robot" -> {
                        if (f.length != 7)throw new IllegalArgumentException();
                        int id = Integer.parseInt(f[1]);
                        Cell p = new Cell(Integer.parseInt(f[2]), Integer.parseInt(f[3]));
                        Cell t = new Cell(Integer.parseInt(f[4]), Integer.parseInt(f[5]));
                        if (t.equals(new Cell( - 1, - 1)))t = null;
                        boolean o = switch (f[6]) {
                            case "true" -> true;
                            case "false" -> false;
                            default -> throw new IllegalArgumentException();
                        };
                        if (id<1 || !p.inside() || (t != null && (!t.inside() || p.equals(t))) || (o && t == null) || w.robots.putIfAbsent(id, new Robot(id, p, t, o)) != null)throw new IllegalArgumentException();
                    }
                    default -> throw new IllegalArgumentException();
                }
            }
            if (!header || w.done<0 || w.robots.isEmpty() || w.robots.values().stream().map(Robot::pos).distinct().count() != w.robots.size() || w.robots.values().stream().anyMatch(r -> w.walls.contains(r.pos) || w.walls.contains(r.target)))throw new IllegalArgumentException();
            return w;
        } catch (RuntimeException ex) {
            throw new IOException("Estado de almacén inválido", ex);
        }
    }
}
