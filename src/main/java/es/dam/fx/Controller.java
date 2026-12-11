package es.dam.fx;
import javafx.application.*;
import javafx.animation.*;
import javafx.beans.binding.*;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.concurrent.*;
import javafx.fxml.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.stage.*;
import javafx.util.Duration;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;
public class Controller {
    @FXML private Pane floor;
    @FXML private ToggleButton edit;
    @FXML private CheckBox order;
    @FXML private Button pause, save, load;
    @FXML private Slider speed;
    @FXML private Label info, counts;
    private Warehouse model = new Warehouse();
    private int selected = 1;
    private final Map<Integer, RobotView> views = new HashMap<>();
    private final Pane background = new Pane();
    private final IntegerProperty done = new SimpleIntegerProperty(), pending = new SimpleIntegerProperty();
    private final BooleanProperty paused = new SimpleBooleanProperty(false);
    private Timeline clock;
    @FXML private void initialize() {
        floor.setFocusTraversable(true);
        background.setMouseTransparent(true);
        floor.getChildren().add(background);
        counts.textProperty().bind(Bindings.format("Pedidos: %d pendientes | %d completos", pending, done));
        render(false);
        // TODO: eventos de ratón y teclado, reloj, botones y archivos.
    }
    private void render(boolean animate) {
        background.getChildren().clear();
        for (int x = 0; x <= Warehouse.COLS; x++)background.getChildren().add(new Line(x*50, 0, x*50, 450));
        for (int y = 0; y <= Warehouse.ROWS; y++)background.getChildren().add(new Line(0, y*50, 700, y*50));
        for (Node n:background.getChildren())if (n instanceof Line l)l.setStroke(Color.LIGHTGRAY);
        for (var c:model.walls())background.getChildren().add(new Rectangle(c.x()*50 + 3, c.y()*50 + 3, 44, 44) {
            {
                setFill(Color.SLATEGRAY);
            }
        });
        for (var r:model.robots()) {
            if (r.target() != null)background.getChildren().add(new Circle(r.target().x()*50 + 25, r.target().y()*50 + 25, 9, Color.LIGHTGREEN));
            RobotView v = views.get(r.id());
            if (v == null) {
                v = new RobotView(r.id());
                views.put(r.id(), v);
                floor.getChildren().add(v);
                v.setTranslateX(r.pos().x()*50 + 4);
                v.setTranslateY(r.pos().y()*50 + 4);
            }
            v.gridXProperty().set(r.pos().x());
            v.gridYProperty().set(r.pos().y());
            v.selectedProperty().set(r.id() == selected);
            double x = r.pos().x()*50 + 4, y = r.pos().y()*50 + 4;
            v.setTranslateX(x);
            v.setTranslateY(y);
        }
        done.set(model.done());
        pending.set((int)model.robots().stream().filter(Warehouse.Robot::order).count());
        info.setText("Robot R" + selected);
    }
    // TODO: conectar acciones al modelo y gestionar animación.
}
