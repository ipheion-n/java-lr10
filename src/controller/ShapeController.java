package controller;

import model.Circle;
import model.Rectangle;
import model.Shape;
import model.ShapeComparators;
import model.ShapeGenerator;
import model.Triangle;
import storage.ShapeFileManager;
import util.AppLog;
import util.Messages;
import view.ShapeView;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Пов'язує модель і представлення: обробляє команди користувача, веде журнал, перемикає мову. */
public class ShapeController {
    private static final Logger LOG = AppLog.LOG;
    private static final int SHAPES_COUNT = 12;

    private final ShapeView view;
    private final ShapeFileManager files = new ShapeFileManager();
    private Shape[] shapes;

    public ShapeController(ShapeView view) {
        this.view = view;
        this.shapes = new ShapeGenerator().generate(SHAPES_COUNT);
        LOG.info("Створено початковий набір із " + SHAPES_COUNT + " фігур");
    }

    public void run() {
        LOG.info("Програму запущено");
        view.printShapes(Messages.get("title.initial"), shapes);

        boolean running = true;
        while (running) {
            view.printMenu();
            int choice = view.readInt(Messages.get("prompt.choice"));
            LOG.info("Обрано пункт меню " + choice);
            switch (choice) {
                case 1 -> view.printShapes(Messages.get("title.set"), shapes);
                case 2 -> view.printDrawAll(shapes);
                case 3 -> view.printTotalArea(totalArea(shapes));
                case 4 -> printAreaByType();
                case 5 -> {
                    Arrays.sort(shapes, ShapeComparators.BY_AREA_ASC);
                    LOG.fine("Набір відсортовано за площею");
                    view.printShapes(Messages.get("title.sortedArea"), shapes);
                }
                case 6 -> {
                    Arrays.sort(shapes, ShapeComparators.byColor());
                    LOG.fine("Набір відсортовано за кольором (локаль " + Messages.locale() + ")");
                    view.printShapes(Messages.get("title.sortedColor"), shapes);
                }
                case 7 -> saveShapes();
                case 8 -> loadShapes();
                case 9 -> searchByColor();
                case 10 -> chooseLanguage();
                case 11 -> chooseLogLevel();
                case 12 -> logDemo();
                case 0 -> running = false;
                default -> {
                    LOG.warning("Невідомий пункт меню: " + choice);
                    view.printMessage(Messages.get("menu.unknown"));
                }
            }
        }
        LOG.info("Програму завершено користувачем");
        view.printMessage(Messages.get("bye"));
    }

    private double totalArea(Shape[] items) {
        double sum = 0;
        for (Shape s : items) {
            sum += s.calcArea();
        }
        LOG.fine("Сумарна площа " + items.length + " фігур = " + sum);
        return sum;
    }

    private void printAreaByType() {
        view.printTypeMenu();
        int type = view.readInt(Messages.get("prompt.choice"));

        Class<? extends Shape> typeClass;
        String typeName;
        switch (type) {
            case 1 -> { typeClass = Rectangle.class; typeName = Messages.get("type.rectangle"); }
            case 2 -> { typeClass = Triangle.class;  typeName = Messages.get("type.triangle"); }
            case 3 -> { typeClass = Circle.class;    typeName = Messages.get("type.circle"); }
            default -> {
                LOG.warning("Невідомий вид фігури: " + type);
                view.printMessage(Messages.get("type.unknown"));
                return;
            }
        }

        double sum = 0;
        int count = 0;
        for (Shape s : shapes) {
            if (typeClass.isInstance(s)) {
                sum += s.calcArea();
                count++;
            }
        }

        if (count == 0) {
            LOG.warning("Фігур виду " + typeClass.getSimpleName() + " у наборі немає");
            view.printMessage(Messages.get("type.none", typeName));
        } else {
            view.printTypeArea(typeName, sum, count);
        }
    }

    
    private void saveShapes() {
        String path = view.readLine(Messages.get("file.savePrompt"));
        if (path.isEmpty()) {
            LOG.warning("Спроба зберегти файл із порожнім іменем");
            view.printMessage(Messages.get("file.emptyName"));
            return;
        }
        try {
            long bytes = files.save(path, shapes);
            LOG.info("Набір збережено у файл " + path + ", " + bytes + " байт");
            view.printMessage(Messages.get("file.saved", shapes.length, path, bytes));
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Помилка збереження у файл " + path, e);
            view.printMessage(Messages.get("file.saveError", e.getMessage()));
        }
    }

  
    private void loadShapes() {
        String path = view.readLine(Messages.get("file.loadPrompt"));
        try {
            Shape[] loaded = files.load(path);
            shapes = loaded;
            LOG.info("Набір прочитано з файлу " + path + ": " + loaded.length + " фігур");
            view.printMessage(Messages.get("file.loaded", loaded.length, path));
            view.printShapes(Messages.get("title.loaded"), shapes);
        } catch (FileNotFoundException e) {
            LOG.log(Level.SEVERE, "Файл не знайдено: " + path, e);
            view.printMessage(Messages.get("file.notFound", path));
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            LOG.log(Level.SEVERE, "Невірний формат файлу " + path, e);
            view.printMessage(Messages.get("file.badFormat", e.getMessage()));
        }
    }

   
    private void searchByColor() {
        String color = view.readLine(Messages.get("search.prompt")).toLowerCase(Messages.locale());
        int found = 0;
        for (Shape s : shapes) {
            if (s.getShapeColor().equals(color) || s.getColorName().toLowerCase(Messages.locale()).equals(color)) {
                view.printMessage(s.toString());
                found++;
            }
        }
        LOG.fine("Пошук за кольором \"" + color + "\": знайдено " + found);
        if (found == 0) {
            LOG.warning("Фігур кольору \"" + color + "\" не знайдено");
            view.printMessage(Messages.get("search.none", color));
        }
    }

  
    private void chooseLanguage() {
        view.printLanguageMenu();
        int n = view.readInt(Messages.get("prompt.choice"));
        String tag;
        String name;
        switch (n) {
            case 1 -> { tag = "uk"; name = "Українська"; }
            case 2 -> { tag = "en"; name = "English"; }
            case 3 -> { tag = "de"; name = "Deutsch"; }
            default -> {
                LOG.warning("Невідомий номер мови: " + n);
                view.printMessage(Messages.get("lang.unknown"));
                return;
            }
        }
        Messages.setLocale(Locale.forLanguageTag(tag));
        LOG.info("Мову інтерфейсу змінено на " + tag);
        view.printMessage(Messages.get("lang.changed", name));
    }


    private void chooseLogLevel() {
        String text = view.readLine(Messages.get("log.levelPrompt")).toUpperCase();
        try {
            Level level = Level.parse(text);
            AppLog.setLevel(level);
            view.printMessage(Messages.get("log.levelChanged", level));
            LOG.info("Рівень реєстратора змінено на " + level);
        } catch (IllegalArgumentException e) {
            LOG.warning("Невідомий рівень журналу: \"" + text + "\"");
            view.printMessage(Messages.get("log.levelInvalid", text));
        }
    }

  
    private void logDemo() {
        view.printMessage(Messages.get("log.demoStart"));
        LOG.severe("Демо SEVERE – серйозна помилка");
        LOG.warning("Демо WARNING – попередження");
        LOG.info("Демо INFO – інформація про хід виконання");
        LOG.fine("Демо FINE – деталі");
        LOG.finer("Демо FINER – докладніше");
        LOG.finest("Демо FINEST – найдокладніше");
        view.printMessage(Messages.get("log.demoDone", AppLog.FILE));
    }
}
