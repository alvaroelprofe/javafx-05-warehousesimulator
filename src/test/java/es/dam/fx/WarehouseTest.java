package es.dam.fx;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class WarehouseTest {
    @Test void bounds() {
        var w = new Warehouse();
        assertTrue(w.move(1, - 1, 0));
        assertFalse(w.move(1, - 1, 0));
        assertFalse(w.toggle(w.robot(1).pos()));
    }
    @Test void order() {
        var w = new Warehouse();
        assertTrue(w.target(1, new Warehouse.Cell(2, 1), true));
        w.tick();
        assertEquals(1, w.done());
        w.tick();
        assertEquals(1, w.done());
    }
    @Test void saveLoad()throws Exception {
        var w = new Warehouse();
        var p = java.nio.file.Files.createTempFile("warehouse", ".txt");
        try {
            w.target(1, new Warehouse.Cell(2, 1), true);
            w.save(p);
            var loaded = Warehouse.load(p);
            assertEquals(w.robots(), loaded.robots());
            assertEquals(w.walls(), loaded.walls());
        } finally {
            java.nio.file.Files.deleteIfExists(p);
        }
    }
}
