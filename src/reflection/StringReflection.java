package reflection;

import util.ConsoleUtil;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Лабораторна 10, завдання 1: зміна значення об'єкта String через рефлексію (закрите поле value).
 * У JDK 8 value має тип char[], починаючи з JDK 9 – byte[] (компактні рядки) і додаткове поле coder.
 * З JDK 16+ доступ до внутрішніх полів java.base потребує опції запуску:
 *   --add-opens java.base/java.lang=ALL-UNNAMED
 */
public class StringReflection {

    
    static String replaceValue(String target, String replacement) throws ReflectiveOperationException {
        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true);                         // може кинути InaccessibleObjectException

        Object source = value.get(replacement);
        Object copy;
        if (source instanceof char[] chars) {              
            copy = chars.clone();
        } else if (source instanceof byte[] bytes) {      
            copy = bytes.clone();
        } else {
            throw new IllegalStateException("Невідомий тип поля value: " + source.getClass());
        }
        value.set(target, copy);

        try {                                              
            Field coder = String.class.getDeclaredField("coder");
            coder.setAccessible(true);
            coder.setByte(target, coder.getByte(replacement));
        } catch (NoSuchFieldException ignored) {
            
        }
        resetHash(target);
        return target;
    }

    
    private static void resetHash(String s) throws ReflectiveOperationException {
        Field hash = String.class.getDeclaredField("hash");
        hash.setAccessible(true);
        hash.setInt(s, 0);
        try {
            Field zero = String.class.getDeclaredField("hashIsZero");   // JDK 13+
            zero.setAccessible(true);
            zero.setBoolean(s, false);
        } catch (NoSuchFieldException ignored) {
            
        }
    }

    private static String describeField() throws NoSuchFieldException {
        Field value = String.class.getDeclaredField("value");
        return "JDK " + System.getProperty("java.version") + ": поле String.value має тип "
                + value.getType().getSimpleName();
    }

    public static void main(String[] args) {
        ConsoleUtil.setup();
        Scanner in = new Scanner(System.in, ConsoleUtil.charset());
        try {
            System.out.println(describeField());

          
            System.out.println("\n=== 1. Рядок-літерал, значення для заміни задано програмно ===");
            String literal = "Hello, KPI!";
            String sameLiteral = "Hello, KPI!";              
            System.out.println("До зміни:    literal = \"" + literal + "\", sameLiteral = \"" + sameLiteral
                    + "\", literal == sameLiteral: " + (literal == sameLiteral));
            replaceValue(literal, "Привіт, ІК-42!");
            System.out.println("Після зміни: literal = \"" + literal + "\", sameLiteral = \"" + sameLiteral + "\"");
            System.out.println("Довжина: " + literal.length() + ", hashCode: " + literal.hashCode()
                    + ", equals(\"Привіт, ІК-42!\"): " + literal.equals("Привіт, ІК-42!"));

           
            System.out.println("\n=== 2. Рядок, введений з клавіатури ===");
            System.out.print("Введіть рядок: ");
            String typed = in.nextLine();
            System.out.print("Введіть нове значення: ");
            String replacement = in.nextLine();
            String before = typed;                            
            System.out.println("До зміни:    \"" + typed + "\" (довжина " + typed.length() + ")");
            replaceValue(typed, replacement);
            System.out.println("Після зміни: \"" + typed + "\" (довжина " + typed.length() + "), "
                    + "змінна before теж бачить зміну: \"" + before + "\"");
            System.out.println("Рядки рівні: " + typed.equals(replacement));
        } catch (java.lang.reflect.InaccessibleObjectException e) {
            System.out.println("Помилка доступу: " + e.getMessage());
            System.out.println("Запустіть програму з опцією: --add-opens java.base/java.lang=ALL-UNNAMED");
        } catch (ReflectiveOperationException e) {
            System.out.println("Помилка рефлексії: " + e);
        }
    }
}
