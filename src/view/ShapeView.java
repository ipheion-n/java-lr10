package view;

import model.Shape;
import util.Messages;

import java.util.Scanner;

/** Відповідає лише за введення та виведення в консолі; усі тексти беруться з ResourceBundle. */
public class ShapeView {
    private final Scanner scanner = new Scanner(System.in, util.ConsoleUtil.charset());

    public void printShapes(String title, Shape[] shapes) {
        System.out.println("\n=== " + title + " ===");
        for (int i = 0; i < shapes.length; i++) {
            System.out.println((i + 1) + ". " + shapes[i]);
        }
    }

    public void printDrawAll(Shape[] shapes) {
        System.out.println("\n=== " + Messages.get("title.draw") + " ===");
        for (Shape s : shapes) {
            s.draw();
        }
    }

    public void printTotalArea(double total) {
        System.out.println("\n" + Messages.get("total.all", total));
    }

    public void printTypeArea(String typeName, double total, int count) {
        System.out.println("\n" + Messages.get("total.type", typeName, count, total));
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    public void printMenu() {
        System.out.println();
        System.out.println(Messages.get("menu.title"));
        for (int i = 1; i <= 12; i++) {
            System.out.println(Messages.get("menu." + i));
        }
        System.out.println(Messages.get("menu.0"));
    }

    public void printTypeMenu() {
        System.out.println(Messages.get("type.menu"));
    }

    public void printLanguageMenu() {
        System.out.println(Messages.get("lang.menu"));
    }

    
    private static void prompt(String text) {
        System.out.print(text.endsWith(" ") ? text : text + " ");
    }

    public String readLine(String prompt) {
        prompt(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    public int readInt(String prompt) {
        prompt(prompt);
        while (true) {
            if (!scanner.hasNextLine()) {
                return 0;                               
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                util.AppLog.LOG.warning("Некоректне введення, очікувалось число: \"" + line + "\"");
                prompt(Messages.get("prompt.number"));
            }
        }
    }
}
