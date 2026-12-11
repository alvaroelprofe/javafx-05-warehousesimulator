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
public class RobotView extends StackPane {
    private final IntegerProperty gridX = new SimpleIntegerProperty(), gridY = new SimpleIntegerProperty();
    private final BooleanProperty selected = new SimpleBooleanProperty();
    public RobotView(int id) {
        setPrefSize(42, 42);
        setMinSize(42, 42);
        setMaxSize(42, 42);
        Label label = new Label("R" + id);
        label.setTextFill(Color.WHITE);
        getChildren().add(label);
        selected.addListener((o, a, b) -> paint());
        paint();
    }
    private void paint() {
        setStyle("-fx-background-radius:8;-fx-background-color:" + (selected.get() ? "#e38728":"#2775b6") + ";");
    }
    public IntegerProperty gridXProperty() {
        return gridX;
    }
    public IntegerProperty gridYProperty() {
        return gridY;
    }
    public BooleanProperty selectedProperty() {
        return selected;
    }
}
