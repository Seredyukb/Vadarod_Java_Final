/**
 * ============================================================
 * КЛАСС: UserService
 * НАЗНАЧЕНИЕ: Бизнес-логика для работы с пользователями
 *
 * АНАЛОГИЯ: "Отдел кадров" или "Служба поддержки клиентов":
 * - Регистрирует новых сотрудников/клиентов
 * - Ведает учетными записями
 * - Редактирует профили
 * - Удаляет неактивные аккаунты
 * - Предоставляет статистику
 *
 * ОТВЕТСТВЕННОСТИ:
 * 1. Управление пользователями (CRUD операции)
 * 2. Проверка бизнес-правил (валидация)
 * 3. Взаимодействие с пользователем (консольный интерфейс)
 * 4. Разграничение прав доступа (админ vs клиент)
 *
 * ПРИНЦИПЫ:
 * - Single Responsibility: только работа с пользователями
 * - Dependency Injection: получает зависимости через конструктор
 * - Fail-Fast: быстрая проверка и отказ при ошибках
 * ============================================================
 */

package service;

import entity.User;
import entity.Role;
import repository.UserRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class UserService {

    // ==================== ЗАВИСИМОСТИ ====================

    /**
     * UserRepository - доступ к данным пользователей
     * Инкапсулирует работу с файловой системой
     */
    private UserRepository userRepository;

    /**
     * Scanner - для взаимодействия с пользователем
     * Обрабатывает ввод с клавиатуры
     */
    private Scanner scanner;

    // ==================== КОНСТРУКТОР ====================

    /**
     * Конструктор UserService
     * Инициализирует зависимости сервиса
     */
    public UserService() {
        this.userRepository = new UserRepository();
        this.scanner = new Scanner(System.in);
        System.out.println("[UserService] Сервис пользователей инициализирован");
    }

    // ==================== МЕТОДЫ ДЛЯ АДМИНИСТРАТОРОВ ====================

    /**
     * МЕТОД: showAllUsers()
     * НАЗНАЧЕНИЕ: Отображение всех пользователей системы
     * ТОЛЬКО ДЛЯ АДМИНИСТРАТОРОВ
     *
     * БИЗНЕС-ПРАВИЛА:
     * 1. Показывать полную информацию о пользователях
     * 2. Форматировать вывод для удобства чтения
     * 3. Показывать статистику
     *
     * АНАЛОГИЯ: "Полный список сотрудников компании"
     */
    public void showAllUsers() {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("👥 ПОЛНЫЙ СПИСОК ПОЛЬЗОВАТЕЛЕЙ СИСТЕМЫ");
        System.out.println("═".repeat(70));

        // Получаем всех пользователей из репозитория
        List<User> users = userRepository.getAllUsers();

        // Проверяем, есть ли пользователи
        if (users.isEmpty()) {
            System.out.println("📭 В системе пока нет зарегистрированных пользователей");
            System.out.println("═".repeat(70) + "\n");
            return;
        }

        // Выводим заголовок таблицы
        System.out.println("┌─────┬─────────────────┬────────────────────┬──────────────┬────────────┬──────────────┐");
        System.out.println("│  ID │      Логин      │        Имя         │    Роль      │  Дата рожд.│   Создан     │");
        System.out.println("├─────┼─────────────────┼────────────────────┼──────────────┼────────────┼──────────────┤");

        // Выводим каждого пользователя в строку таблицы
        for (User user : users) {
            System.out.printf("│ %3d │ %-15s │ %-18s │ %-12s │ %10s │ %12s │\n",
                    user.getId(),
                    user.getLogin(),
                    user.getFirstName() + " " + user.getLastName(),
                    user.getRole().toString(),
                    user.getBirthDate(),
                    user.getCreated() != null ? user.getCreated().toLocalDate() : "N/A"
            );
        }

        System.out.println("└─────┴─────────────────┴────────────────────┴──────────────┴────────────┴──────────────┘");

        // Выводим статистику
        showUserStatistics(users);
        System.out.println("═".repeat(70) + "\n");
    }

    /**
     * МЕТОД: searchUserByLogin()
     * НАЗНАЧЕНИЕ: Поиск пользователя по логину
     * ТОЛЬКО ДЛЯ АДМИНИСТРАТОРОВ
     *
     * @implNote Использует точное совпадение логина
     */
    public void searchUserByLogin() {
        System.out.println("\n" + "─".repeat(50));
        System.out.println("🔍 ПОИСК ПОЛЬЗОВАТЕЛЯ ПО ЛОГИНУ");
        System.out.println("─".repeat(50));

        System.out.print("Введите логин пользователя: ");
        String login = scanner.nextLine().trim();

        // Проверка пустого ввода
        if (login.isEmpty()) {
            System.out.println("❌ Логин не может быть пустым!");
            return;
        }

        // Поиск пользователя в репозитории
        User user = userRepository.findUserByLogin(login);

        if (user != null) {
            // Найден - выводим подробную информацию
            System.out.println("\n✅ ПОЛЬЗОВАТЕЛЬ НАЙДЕН:");
            System.out.println("─".repeat(40));
            System.out.println("ID:              " + user.getId());
            System.out.println("Логин:           " + user.getLogin());
            System.out.println("Имя и фамилия:   " + user.getFirstName() + " " + user.getLastName());
            System.out.println("Роль:            " + user.getRole());
            System.out.println("Дата рождения:   " + user.getBirthDate());
            System.out.println("Возраст:         " + calculateAge(user.getBirthDate()) + " лет");
            System.out.println("─".repeat(40));
        } else {
            // Не найден
            System.out.println("\n❌ Пользователь с логином '" + login + "' не найден");
            System.out.println("   Проверьте правильность написания");

            // Предлагаем посмотреть всех пользователей
            System.out.print("\nПоказать всех пользователей? (да/нет): ");
            String showAll = scanner.nextLine().trim();
            if (showAll.equalsIgnoreCase("да")) {
                showAllUsers();
            }
        }
    }

    /**
     * МЕТОД: registerNewUser()
     * НАЗНАЧЕНИЕ: Ручная регистрация нового пользователя администратором
     * ТОЛЬКО ДЛЯ АДМИНИСТРАТОРОВ
     *
     * ОТЛИЧИЕ от обычной регистрации:
     * - Админ может задать любую роль (ADMIN/CLIENT)
     * - Не требуется подтверждение пароля
     * - Больше полей для заполнения
     */
    public void registerNewUser() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("➕ РУЧНАЯ РЕГИСТРАЦИЯ НОВОГО ПОЛЬЗОВАТЕЛЯ");
        System.out.println("═".repeat(60));
        System.out.println("Заполните данные нового пользователя:\n");

        try {
            // === ШАГ 1: Ввод логина ===
            String login;
            while (true) {
                System.out.print("• Логин (3-20 символов): ");
                login = scanner.nextLine().trim();

                // Валидация логина
                if (login.isEmpty()) {
                    System.out.println("  ❌ Логин не может быть пустым!");
                    continue;
                }
                if (login.length() < 3 || login.length() > 20) {
                    System.out.println("  ❌ Логин должен быть от 3 до 20 символов!");
                    continue;
                }
                if (!login.matches("[a-zA-Z0-9_]+")) {
                    System.out.println("  ❌ Логин может содержать только буквы, цифры и подчеркивание!");
                    continue;
                }

                // Проверка уникальности логина
                if (userRepository.findUserByLogin(login) != null) {
                    System.out.println("  ❌ Пользователь с таким логином уже существует!");
                    continue;
                }

                break; // Логин прошел все проверки
            }

            // === ШАГ 2: Ввод пароля ===
            String password;
            while (true) {
                System.out.print("• Пароль (минимум 6 символов): ");
                password = scanner.nextLine();

                if (password.length() < 6) {
                    System.out.println("  ❌ Пароль должен содержать минимум 6 символов!");
                    continue;
                }

                System.out.print("• Подтвердите пароль: ");
                String confirmPassword = scanner.nextLine();

                if (!password.equals(confirmPassword)) {
                    System.out.println("  ❌ Пароли не совпадают!");
                    continue;
                }

                break; // Пароль прошел проверки
            }

            // === ШАГ 3: Личные данные ===
            System.out.print("• Имя: ");
            String firstName = scanner.nextLine().trim();
            if (firstName.isEmpty()) firstName = "Не указано";

            System.out.print("• Фамилия: ");
            String lastName = scanner.nextLine().trim();
            if (lastName.isEmpty()) lastName = "Не указана";

            // === ШАГ 4: Дата рождения ===
            LocalDate birthDate = null;
            while (true) {
                System.out.print("• Дата рождения (ГГГГ-ММ-ДД или Enter чтобы пропустить): ");
                String birthDateStr = scanner.nextLine().trim();

                if (birthDateStr.isEmpty()) {
                    // Дата не обязательна
                    birthDate = LocalDate.of(2000, 1, 1); // Значение по умолчанию
                    break;
                }

                try {
                    birthDate = LocalDate.parse(birthDateStr);

                    // Проверка что дата не в будущем
                    if (birthDate.isAfter(LocalDate.now())) {
                        System.out.println("  ❌ Дата рождения не может быть в будущем!");
                        continue;
                    }

                    // Проверка что возраст не более 150 лет
                    if (birthDate.isBefore(LocalDate.now().minusYears(150))) {
                        System.out.println("  ❌ Дата рождения не может быть раньше 150 лет назад!");
                        continue;
                    }

                    break; // Дата прошла проверки
                } catch (DateTimeParseException e) {
                    System.out.println("  ❌ Неверный формат даты! Используйте ГГГГ-ММ-ДД");
                }
            }

            // === ШАГ 5: Выбор роли ===
            Role role;
            while (true) {
                System.out.print("• Роль (ADMIN/CLIENT, по умолчанию CLIENT): ");
                String roleStr = scanner.nextLine().trim().toUpperCase();

                if (roleStr.isEmpty()) {
                    role = Role.CLIENT;
                    break;
                }

                try {
                    role = Role.valueOf(roleStr);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println("  ❌ Неверная роль! Допустимые значения: ADMIN, CLIENT");
                }
            }

            // === ШАГ 6: Подтверждение ===
            System.out.println("\n" + "─".repeat(50));
            System.out.println("📝 ПРОВЕРЬТЕ ВВЕДЕННЫЕ ДАННЫЕ:");
            System.out.println("─".repeat(50));
            System.out.println("Логин:          " + login);
            System.out.println("Имя:            " + firstName);
            System.out.println("Фамилия:        " + lastName);
            System.out.println("Дата рождения:  " + birthDate);
            System.out.println("Роль:           " + role);
            System.out.println("─".repeat(50));

            System.out.print("\n✅ Создать пользователя? (да/нет): ");
            String confirmation = scanner.nextLine().trim();

            if (!confirmation.equalsIgnoreCase("да")) {
                System.out.println("❌ Создание пользователя отменено");
                return;
            }

            // === ШАГ 7: Создание пользователя ===
            int newId = userRepository.getNextId();
            User newUser = new User(newId, login, password, firstName,
                    lastName, birthDate, role);

            // Установка даты создания (если есть такое поле в User)
            // Для этого нужно добавить поле created в класс User
            // newUser.setCreated(LocalDateTime.now());

            userRepository.addUser(newUser);

            System.out.println("\n🎉 ПОЛЬЗОВАТЕЛЬ УСПЕШНО СОЗДАН!");
            System.out.println("ID нового пользователя: " + newId);

        } catch (Exception e) {
            System.out.println("\n❌ ОШИБКА ПРИ СОЗДАНИИ ПОЛЬЗОВАТЕЛЯ: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * МЕТОД: deleteUser()
     * НАЗНАЧЕНИЕ: Удаление пользователя из системы
     * ТОЛЬКО ДЛЯ АДМИНИСТРАТОРОВ
     *
     * БЕЗОПАСНОСТЬ:
     * - Нельзя удалить самого себя
     * - Подтверждение удаления
     * - Резервное копирование (в будущем)
     */
    public void deleteUser() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("❌ УДАЛЕНИЕ ПОЛЬЗОВАТЕЛЯ ИЗ СИСТЕМЫ");
        System.out.println("═".repeat(60));

        try {
            // Шаг 1: Показываем всех пользователей
            showAllUsers();

            // Шаг 2: Запрос ID пользователя для удаления
            System.out.print("\nВведите ID пользователя для удаления: ");
            int idToDelete = readInt(scanner);

            // Шаг 3: Поиск пользователя
            User userToDelete = userRepository.findUserById(idToDelete);

            if (userToDelete == null) {
                System.out.println("\n❌ Пользователь с ID " + idToDelete + " не найден");
                System.out.println("   Проверьте правильность введенного ID");
                return;
            }

            // Шаг 4: Проверка безопасности (нельзя удалить самого себя)
            // Это нужно реализовать если есть текущий пользователь в контексте
            // if (authService.getCurrentUser().getId() == idToDelete) {
            //     System.out.println("❌ Вы не можете удалить сами себя!");
            //     return;
            // }

            // Шаг 5: Подтверждение удаления
            System.out.println("\n⚠️  ВЫ СОБИРАЕТЕСЬ УДАЛИТЬ ПОЛЬЗОВАТЕЛЯ:");
            System.out.println("─".repeat(40));
            System.out.println("ID:       " + userToDelete.getId());
            System.out.println("Логин:    " + userToDelete.getLogin());
            System.out.println("Имя:      " + userToDelete.getFirstName() + " " + userToDelete.getLastName());
            System.out.println("Роль:     " + userToDelete.getRole());
            System.out.println("─".repeat(40));

            System.out.print("\n❗ ЭТО ДЕЙСТВИЕ НЕОБРАТИМО! Удалить пользователя? (да/нет): ");
            String confirmation = scanner.nextLine().trim();

            if (!confirmation.equalsIgnoreCase("да")) {
                System.out.println("✅ Удаление отменено");
                return;
            }

            // Шаг 6: Удаление
            userRepository.deleteUser(idToDelete);

            System.out.println("\n🗑️  ПОЛЬЗОВАТЕЛЬ УСПЕШНО УДАЛЕН!");
            System.out.println("   Логин: " + userToDelete.getLogin());

            // Шаг 7: Показываем обновленный список
            System.out.print("\nПоказать обновленный список пользователей? (да/нет): ");
            String showUpdated = scanner.nextLine().trim();
            if (showUpdated.equalsIgnoreCase("да")) {
                showAllUsers();
            }

        } catch (NumberFormatException e) {
            System.out.println("❌ Ошибка! Введите корректный числовой ID");
        } catch (Exception e) {
            System.out.println("❌ Ошибка при удалении пользователя: " + e.getMessage());
        }
    }

    /**
     * МЕТОД: showUserStatistics()
     * НАЗНАЧЕНИЕ: Показ статистики пользователей
     * ТОЛЬКО ДЛЯ АДМИНИСТРАТОРОВ
     */
    public void showUserStatistics() {
        List<User> users = userRepository.getAllUsers();
        showUserStatistics(users);
    }

    // ==================== МЕТОДЫ ДЛЯ ВСЕХ ПОЛЬЗОВАТЕЛЕЙ ====================

    /**
     * МЕТОД: editCurrentUser()
     * НАЗНАЧЕНИЕ: Редактирование профиля текущего пользователя
     * ДОСТУПНО ВСЕМ АВТОРИЗОВАННЫМ ПОЛЬЗОВАТЕЛЯМ
     *
     * ОГРАНИЧЕНИЯ:
     * - Можно менять только свои данные
     * - Нельзя менять роль (только админ)
     * - Нельзя менять логин (уникальный идентификатор)
     */
    public void editCurrentUser(User currentUser) {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("✏️  РЕДАКТИРОВАНИЕ ЛИЧНОГО ПРОФИЛЯ");
        System.out.println("═".repeat(60));

        boolean editing = true;

        while (editing) {
            // Показываем текущие данные
            System.out.println("\n📋 ТЕКУЩИЕ ДАННЫЕ:");
            System.out.println("─".repeat(40));
            System.out.println("1. Логин:          " + currentUser.getLogin() + " (нельзя изменить)");
            System.out.println("2. Имя:            " + currentUser.getFirstName());
            System.out.println("3. Фамилия:        " + currentUser.getLastName());
            System.out.println("4. Дата рождения:  " + currentUser.getBirthDate());
            System.out.println("5. Пароль:         ********");
            System.out.println("6. Роль:           " + currentUser.getRole() + " (нельзя изменить)");
            System.out.println("─".repeat(40));
            System.out.println("0. Завершить редактирование");

            System.out.print("\nВыберите поле для редактирования (1-6) или 0 для выхода: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        System.out.println("❌ Логин нельзя изменить. Это ваш уникальный идентификатор.");
                        break;

                    case 2:
                        System.out.print("Введите новое имя: ");
                        String newFirstName = scanner.nextLine().trim();
                        if (!newFirstName.isEmpty()) {
                            currentUser.setFirstName(newFirstName);
                            System.out.println("✅ Имя изменено");
                        }
                        break;

                    case 3:
                        System.out.print("Введите новую фамилию: ");
                        String newLastName = scanner.nextLine().trim();
                        if (!newLastName.isEmpty()) {
                            currentUser.setLastName(newLastName);
                            System.out.println("✅ Фамилия изменена");
                        }
                        break;

                    case 4:
                        System.out.print("Введите новую дату рождения (ГГГГ-ММ-ДД): ");
                        String newBirthDateStr = scanner.nextLine().trim();
                        if (!newBirthDateStr.isEmpty()) {
                            try {
                                LocalDate newBirthDate = LocalDate.parse(newBirthDateStr);

                                // Проверка даты
                                if (newBirthDate.isAfter(LocalDate.now())) {
                                    System.out.println("❌ Дата рождения не может быть в будущем!");
                                } else {
                                    currentUser.setBirthDate(newBirthDate);
                                    System.out.println("✅ Дата рождения изменена");
                                }
                            } catch (DateTimeParseException e) {
                                System.out.println("❌ Неверный формат даты! Используйте ГГГГ-ММ-ДД");
                            }
                        }
                        break;

                    case 5:
                        // Смена пароля с подтверждением
                        System.out.print("Введите текущий пароль: ");
                        String currentPassword = scanner.nextLine();

                        if (!currentPassword.equals(currentUser.getPassword())) {
                            System.out.println("❌ Неверный текущий пароль!");
                            break;
                        }

                        System.out.print("Введите новый пароль (мин. 6 символов): ");
                        String newPassword = scanner.nextLine();

                        if (newPassword.length() < 6) {
                            System.out.println("❌ Пароль должен содержать минимум 6 символов!");
                            break;
                        }

                        System.out.print("Подтвердите новый пароль: ");
                        String confirmPassword = scanner.nextLine();

                        if (!newPassword.equals(confirmPassword)) {
                            System.out.println("❌ Пароли не совпадают!");
                            break;
                        }

                        currentUser.setPassword(newPassword);
                        System.out.println("✅ Пароль успешно изменен!");
                        break;

                    case 6:
                        System.out.println("❌ Роль можно изменить только через администратора");
                        break;

                    case 0:
                        editing = false;
                        System.out.println("💾 Сохранение изменений...");
                        userRepository.updateUser(currentUser);
                        System.out.println("✅ Изменения сохранены!");
                        break;

                    default:
                        System.out.println("❌ Неверный выбор! Выберите от 0 до 6");
                }

                // Пауза для чтения сообщения
                if (choice != 0) {
                    System.out.print("\n↵ Нажмите Enter для продолжения...");
                    scanner.nextLine();
                }

            } catch (NumberFormatException e) {
                System.out.println("❌ Ошибка! Введите число от 0 до 6");
                System.out.print("↵ Нажмите Enter для продолжения...");
                scanner.nextLine();
            }
        }
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ====================

    /**
     * МЕТОД: showUserStatistics()
     * НАЗНАЧЕНИЕ: Вывод статистики по списку пользователей
     *
     * @param users - список пользователей для анализа
     */
    private void showUserStatistics(List<User> users) {
        if (users.isEmpty()) return;

        // Подсчет статистики
        long adminCount = users.stream()
                .filter(user -> user.getRole() == Role.ADMIN)
                .count();

        long clientCount = users.stream()
                .filter(user -> user.getRole() == Role.CLIENT)
                .count();

        // Самый старый и самый молодой пользователь
        User oldestUser = users.stream()
                .min((u1, u2) -> u1.getBirthDate().compareTo(u2.getBirthDate()))
                .orElse(null);

        User youngestUser = users.stream()
                .max((u1, u2) -> u1.getBirthDate().compareTo(u2.getBirthDate()))
                .orElse(null);

        // Вывод статистики
        System.out.println("\n📊 СТАТИСТИКА ПОЛЬЗОВАТЕЛЕЙ:");
        System.out.println("─".repeat(40));
        System.out.println("Всего пользователей:      " + users.size());
        System.out.println("Администраторов:          " + adminCount + " (" +
                String.format("%.1f", (adminCount * 100.0 / users.size())) + "%)");
        System.out.println("Клиентов:                 " + clientCount + " (" +
                String.format("%.1f", (clientCount * 100.0 / users.size())) + "%)");

        if (oldestUser != null && youngestUser != null) {
            System.out.println("Самый старший:            " + oldestUser.getFirstName() +
                    " (" + calculateAge(oldestUser.getBirthDate()) + " лет)");
            System.out.println("Самый младший:            " + youngestUser.getFirstName() +
                    " (" + calculateAge(youngestUser.getBirthDate()) + " лет)");
        }
        System.out.println("─".repeat(40));
    }

    /**
     * МЕТОД: calculateAge()
     * НАЗНАЧЕНИЕ: Расчет возраста по дате рождения
     *
     * @param birthDate - дата рождения
     * @return возраст в годах
     */
    private int calculateAge(LocalDate birthDate) {
        if (birthDate == null) return 0;

        LocalDate now = LocalDate.now();
        int age = now.getYear() - birthDate.getYear();

        // Корректировка если день рождения еще не наступил в этом году
        if (now.getMonthValue() < birthDate.getMonthValue() ||
                (now.getMonthValue() == birthDate.getMonthValue() &&
                        now.getDayOfMonth() < birthDate.getDayOfMonth())) {
            age--;
        }

        return age;
    }

    /**
     * МЕТОД: readInt()
     * НАЗНАЧЕНИЕ: Безопасное чтение целого числа
     *
     * @param scanner - объект Scanner
     * @return введенное число
     */
    private int readInt(Scanner scanner) {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("❌ Ошибка! Введите целое число: ");
            }
        }
    }

    /**
     * МЕТОД: searchUsersByPartialLogin()
     * ДОПОЛНИТЕЛЬНЫЙ МЕТОД: Поиск пользователей по части логина
     * (можно добавить в будущем)
     */
    public void searchUsersByPartialLogin() {
        System.out.print("Введите часть логина для поиска: ");
        String partialLogin = scanner.nextLine().trim().toLowerCase();

        List<User> allUsers = userRepository.getAllUsers();
        List<User> foundUsers = allUsers.stream()
                .filter(user -> user.getLogin().toLowerCase().contains(partialLogin))
                .toList();

        if (foundUsers.isEmpty()) {
            System.out.println("❌ Пользователи не найдены");
        } else {
            System.out.println("\n✅ Найдено пользователей: " + foundUsers.size());
            for (User user : foundUsers) {
                System.out.println("  • " + user.getLogin() + " - " +
                        user.getFirstName() + " " + user.getLastName());
            }
        }
    }

    /**
     * МЕТОД: promoteToAdmin()
     * ДОПОЛНИТЕЛЬНЫЙ МЕТОД: Повышение пользователя до администратора
     * (можно добавить в будущем)
     */
    public void promoteToAdmin() {
        System.out.print("Введите ID пользователя для повышения до администратора: ");
        int userId = readInt(scanner);

        User user = userRepository.findUserById(userId);
        if (user == null) {
            System.out.println("❌ Пользователь не найден");
            return;
        }

        if (user.getRole() == Role.ADMIN) {
            System.out.println("❌ Пользователь уже является администратором");
            return;
        }

        user.setRole(Role.ADMIN);
        userRepository.updateUser(user);
        System.out.println("✅ Пользователь " + user.getLogin() + " теперь администратор");
    }

    /**
     * МЕТОД: getUserCount()
     * НАЗНАЧЕНИЕ: Получение количества пользователей
     *
     * @return количество пользователей
     */
    public int getUserCount() {
        return userRepository.getAllUsers().size();
    }
}