import entity.Role;
import entity.User;

// Создайте Test.java для проверки:
public class Test {
    public static void main(String[] args) {
        // Создайте пользователя
        User user = new User(1, "test", "123",
                "Иван", "Иванов",
                java.time.LocalDate.of(2000, 1, 1),
                Role.CLIENT);

        // Выведите его данные
        System.out.println(user);

        // Измените имя
        user.setFirstName("Петр");
        System.out.println("После изменения: " + user);

        // Создайте товар и протестируйте
    }
}