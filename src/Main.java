import java.util.Random;
import java.util.function.*;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

// ============ 1.1 Интерфейс Printable ============
@FunctionalInterface
interface Printable {
    void print();
}

// ============ 1.4 Класс HeavyBox ============
class HeavyBox {
    private int weight;

    public HeavyBox(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}

// ============ 2.1 Аннотация DeprecatedEx ============
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@interface DeprecatedEx {
    String message() default "";
}

// ============ 2.2 Аннотация JsonField ============
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface JsonField {
    String name();
}

// ============ 2.1 Тестовый класс с аннотациями ============
@DeprecatedEx(message = "Используйте NewClass")
class OldClass {
    @DeprecatedEx(message = "Используйте newMethod()")
    public void oldMethod() {
        System.out.println("Старый метод");
    }

    public void newMethod() {
        System.out.println("Новый метод");
    }
}

// ============ 2.2 Тестовый класс для JSON сериализации ============
class User {
    @JsonField(name = "user_name")
    private String name = "John";

    @JsonField(name = "user_age")
    private int age = 30;

    @JsonField(name = "user_email")
    private String email = "john@example.com";

    private String password = "secret";
}

// ============ 2.1 Обработчик аннотаций ============
class DeprecatedHandler {
    public static void handleDeprecated(Class<?> clazz) {
        if (clazz.isAnnotationPresent(DeprecatedEx.class)) {
            DeprecatedEx annotation = clazz.getAnnotation(DeprecatedEx.class);
            System.out.println("! класс '" + clazz.getSimpleName() +
                    "' устарел – альтернатива: '" + annotation.message() + "'");
        }

        Method[] methods = clazz.getDeclaredMethods();
        for (Method method : methods) {
            if (method.isAnnotationPresent(DeprecatedEx.class)) {
                DeprecatedEx annotation = method.getAnnotation(DeprecatedEx.class);
                System.out.println("! метод '" + method.getName() +
                        "' устарел – альтернатива: '" + annotation.message() + "'");
            }
        }
    }
}

// ============ 2.2 JSON сериализатор ============
class JsonSerializer {
    public static String serialize(Object obj) {
        if (obj == null) {
            return "null";
        }

        Class<?> clazz = obj.getClass();
        Map<String, Object> jsonMap = new LinkedHashMap<>();

        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(JsonField.class)) {
                JsonField annotation = field.getAnnotation(JsonField.class);
                String jsonName = annotation.name();

                try {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    jsonMap.put(jsonName, value);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        StringBuilder json = new StringBuilder("{");
        int count = 0;
        for (Map.Entry<String, Object> entry : jsonMap.entrySet()) {
            if (count > 0) {
                json.append(", ");
            }
            json.append("\"").append(entry.getKey()).append("\": ");

            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else if (value == null) {
                json.append("null");
            } else {
                json.append(value);
            }
            count++;
        }
        json.append("}");

        return json.toString();
    }
}

// ============ ГЛАВНЫЙ КЛАСС ============
public class Main {
    public static void main(String[] args) {
        System.out.println("=== 1.1 Лямбда для Printable ===");
        Printable printer = () -> System.out.println("Hello, Lambda!");
        printer.print();

        System.out.println("\n=== 1.2 Проверка пустой строки ===");
        Predicate<String> isNotNull = str -> str != null;
        Predicate<String> isNotEmpty = str -> !str.isEmpty();
        Predicate<String> isNotNullAndNotEmpty = isNotNull.and(isNotEmpty);

        System.out.println("\"Hello\": " + isNotNullAndNotEmpty.test("Hello"));
        System.out.println("\"\": " + isNotNullAndNotEmpty.test(""));
        System.out.println("null: " + isNotNullAndNotEmpty.test(null));

        System.out.println("\n=== 1.3 Проверка строки J/N...A ===");
        Predicate<String> startsWithJOrN = str -> str.startsWith("J") || str.startsWith("N");
        Predicate<String> endsWithA = str -> str.endsWith("A");
        Predicate<String> validator = startsWithJOrN.and(endsWithA);

        String[] tests = {"Java", "NASA", "Python", "JavaA", "NANA"};
        for (String test : tests) {
            System.out.println("\"" + test + "\": " + validator.test(test));
        }

        System.out.println("\n=== 1.4 HeavyBox Consumer ===");
        Consumer<HeavyBox> sendBox = box ->
                System.out.println("Отправляем ящик с весом " + box.getWeight());
        Consumer<HeavyBox> shipBox = box ->
                System.out.println("Отгрузили ящик с весом " + box.getWeight());
        Consumer<HeavyBox> processBox = sendBox.andThen(shipBox);

        processBox.accept(new HeavyBox(50));

        System.out.println("\n=== 1.5 Function классификация чисел ===");
        Function<Integer, String> classifyNumber = number -> {
            if (number > 0) return "Положительное число";
            else if (number < 0) return "Отрицательное число";
            else return "Ноль";
        };

        System.out.println("5: " + classifyNumber.apply(5));
        System.out.println("-3: " + classifyNumber.apply(-3));
        System.out.println("0: " + classifyNumber.apply(0));

        System.out.println("\n=== 1.6 Supplier случайных чисел ===");
        Supplier<Integer> randomSupplier = () -> new Random().nextInt(11);
        for (int i = 0; i < 5; i++) {
            System.out.println("Случайное число: " + randomSupplier.get());
        }

        System.out.println("\n=== 2.1 DeprecatedEx аннотация ===");
        DeprecatedHandler.handleDeprecated(OldClass.class);

        System.out.println("\n=== 2.2 JSON сериализация ===");
        User user = new User();
        String json = JsonSerializer.serialize(user);
        System.out.println(json);
    }
}