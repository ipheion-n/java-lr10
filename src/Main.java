import controller.ShapeController;
import util.AppLog;
import view.ShapeView;

import java.util.logging.Level;

/** Лабораторна 10 (завдання 2 і 3): застосунок з лаби 5 + логування + вибір мови. */
public class Main {
    public static void main(String[] args) {
        util.ConsoleUtil.setup();
        AppLog.init(Level.FINER);
        ShapeView view = new ShapeView();
        ShapeController controller = new ShapeController(view);
        controller.run();
    }
}
