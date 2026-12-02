package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;

/**
 * Налаштування java.util.logging.
 *  - реєстратор «shapes»: рівень змінюється під час роботи (меню «Рівень логування»);
 *  - обробник «консоль»: рівень WARNING – у консоль потрапляють лише попередження та помилки;
 *  - обробник «файл» logs/shapes.log: рівень FINE – у файл потрапляє все, крім FINER/FINEST.
 * Тому повідомлення проходять двічі фільтр: спочатку рівень реєстратора, потім рівень обробника.
 */
public final class AppLog {
    public static final Logger LOG = Logger.getLogger("shapes");
    public static final Path FILE = Paths.get("logs", "shapes.log");

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private AppLog() { }

    private static final class LineFormatter extends Formatter {
        private final String prefix;

        LineFormatter(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String format(LogRecord r) {
            String time = LocalDateTime.ofInstant(r.getInstant(), java.time.ZoneId.systemDefault()).format(TIME);
            String text = prefix + time + " [" + r.getLevel() + "] " + r.getMessage();
            if (r.getThrown() != null) {
                text += " | " + r.getThrown();
            }
            return text + System.lineSeparator();
        }
    }

    
    private static final class ConsoleLogHandler extends StreamHandler {
        ConsoleLogHandler() {
            super(System.out, new LineFormatter("LOG "));
            setLevel(Level.WARNING);
        }

        @Override
        public synchronized void publish(LogRecord record) {
            super.publish(record);
            flush();
        }
    }

   
    public static void init(Level loggerLevel) {
        LOG.setUseParentHandlers(false);
        for (Handler h : LOG.getHandlers()) {
            LOG.removeHandler(h);
            h.close();
        }
        LOG.setLevel(loggerLevel);
        LOG.addHandler(new ConsoleLogHandler());
        try {
            Files.createDirectories(FILE.getParent());
            FileHandler fh = new FileHandler(FILE.toString(), false);
            fh.setEncoding("UTF-8");
            fh.setFormatter(new LineFormatter(""));
            fh.setLevel(Level.FINE);
            LOG.addHandler(fh);
        } catch (IOException e) {
            LOG.warning("Не вдалося відкрити файл журналу " + FILE + ": " + e.getMessage());
        }
    }

    public static void setLevel(Level level) {
        LOG.setLevel(level);
    }
}
