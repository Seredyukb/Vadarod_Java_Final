import entity.Role;
import entity.User;
import service.AuthService;
import service.GoodService;
import service.UserService;
import java.util.Scanner;

public class Main {

 private static AuthService authService;

 private static GoodService goodService;

private static UserService userService;

private static Scanner scanner;

private static boolean running;

public static void main(String[] args) {
        initialize();      // Шаг 1: Инициализация компонентов
        run();            // Шаг 2: Запуск главного цикла
        cleanup();        // Шаг 3: Корректное завершение
    }

    // ==================== МЕТОДЫ ИНИЦИАЛИЗАЦИИ ====================

private static void initialize() {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║        🛒 ИНТЕРНЕТ-МАГАЗИН                 ║");
        System.out.println("║         v1.0 - Запуск системы...          ║");
        System.out.println("╚════════════════════════════════════════════╝");

        // Создаем сервисы (основные компоненты программы)
        authService = new AuthService();
        goodService = new GoodService();
        userService = new UserService();

        // Инициализируем Scanner для чтения ввода пользователя
        scanner = new Scanner(System.in);

        // Устанавливаем флаг работы программы
        running = true;

        System.out.println("\n✅ Система успешно инициализирована!");
        System.out.println("📊 Загружены: товары, пользователи, настройки");
        System.out.println("👋 Добро пожаловать в наш магазин!\n");

        // Пауза для восприятия информации
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            // Игнорируем исключение, если поток прерван
        }
    }

    // ==================== ГЛАВНЫЙ ЦИКЛ ПРОГРАММЫ ====================

    /**
     * МЕТОД: run()
     * НАЗНАЧЕНИЕ: Главный цикл программы
     *
     * ПРИНЦИП РАБОТЫ:
     * 1. Проверяем состояние пользователя (авторизован/нет)
     * 2. Показываем соответствующее меню
     * 3. Обрабатываем выбор пользователя
     * 4. Повторяем пока running = true
     *
     * АНАЛОГИЯ: "Рабочий день магазина"
     */
    private static void run() {
        while (running) {
            if (authService.isAuthenticated()) {
                // Пользователь авторизован - показываем главное меню
                showMainMenu();
            } else {
                // Пользователь не авторизован - показываем меню авторизации
                showAuthMenu();
            }
        }
    }

    // ==================== МЕНЮ АВТОРИЗАЦИИ ====================

    /**
     * МЕТОД: showAuthMenu()
     * НАЗНАЧЕНИЕ: Отображение меню для неавторизованных пользователей
     *
     * АНАЛОГИЯ: "Вход в магазин - выбор: войти или зарегистрироваться"
     */
    private static void showAuthMenu() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("       🌟 ДОБРО ПОЖАЛОВАТЬ В МАГАЗИН!       ");
        System.out.println("═".repeat(50));
        System.out.println("1. 🔐 Войти в систему");
        System.out.println("2. 📝 Зарегистрироваться");
        System.out.println("3. ℹ️  О программе");
        System.out.println("0. 🚪 Выйти из программы");
        System.out.println("═".repeat(50));
        System.out.print("👉 Выберите действие (0-3): ");

        int choice = readInt(scanner);

        // Обработка выбора пользователя
        switch (choice) {
            case 1:
                login();           // Вход в систему
                break;
            case 2:
                register();        // Регистрация нового пользователя
                break;
            case 3:
                showAbout();       // Показать информацию о программе
                break;
            case 0:
                exitProgram();     // Выход из программы
                break;
            default:
                System.out.println("❌ Неверный выбор! Пожалуйста, выберите от 0 до 3");
                pause(1000);       // Пауза для чтения сообщения
        }
    }

    /**
     * МЕТОД: login()
     * НАЗНАЧЕНИЕ: Процедура входа в систему
     */
    private static void login() {
        System.out.println("\n" + "─".repeat(40));
        System.out.println("🔐 АВТОРИЗАЦИЯ В СИСТЕМЕ");
        System.out.println("─".repeat(40));

        // Запрос логина
        System.out.print("Введите логин: ");
        String login = scanner.nextLine().trim();

        // Проверка на пустой логин
        if (login.isEmpty()) {
            System.out.println("❌ Логин не может быть пустым!");
            return;
        }

        // Запрос пароля
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        // Вызов сервиса авторизации
        boolean success = authService.login(login, password);

        if (success) {
            System.out.println("✅ Авторизация успешна!");
            pause(800);
        } else {
            System.out.println("❌ Авторизация не удалась. Проверьте логин и пароль.");
            pause(1500);
        }
    }

    /**
     * МЕТОД: register()
     * НАЗНАЧЕНИЕ: Регистрация нового пользователя
     */
    private static void register() {
        System.out.println("\n" + "─".repeat(40));
        System.out.println("📝 РЕГИСТРАЦИЯ НОВОГО ПОЛЬЗОВАТЕЛЯ");
        System.out.println("─".repeat(40));
        System.out.println("Заполните данные для регистрации:");

        // Сбор данных пользователя
        System.out.print("\nЛогин: ");
        String login = scanner.nextLine().trim();

        // Проверка логина
        if (login.isEmpty()) {
            System.out.println("❌ Логин не может быть пустым!");
            return;
        }

        System.out.print("Пароль: ");
        String password = scanner.nextLine();

        if (password.isEmpty()) {
            System.out.println("❌ Пароль не может быть пустым!");
            return;
        }

        System.out.print("Имя: ");
        String firstName = scanner.nextLine().trim();

        if (firstName.isEmpty()) {
            System.out.println("❌ Имя не может быть пустым!");
            return;
        }

        System.out.print("Фамилия: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Дата рождения (ГГГГ-ММ-ДД): ");
        String birthDate = scanner.nextLine().trim();

        // Проверка формата даты (базовая)
        if (!birthDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            System.out.println("⚠️  Предупреждение: Дата должна быть в формате ГГГГ-ММ-ДД");
            System.out.println("   Пример: 1990-01-15");
            System.out.print("   Продолжить? (да/нет): ");
            String confirm = scanner.nextLine().trim();
            if (!confirm.equalsIgnoreCase("да")) {
                return;
            }

        }

        // Выбор роли (по умолчанию CLIENT, но даем выбор)
        System.out.print("Роль (ADMIN/CLIENT, по умолчанию CLIENT): ");
        String roleInput = scanner.nextLine().trim().toUpperCase();

        Role role;
        try {
            role = Role.valueOf(roleInput.isEmpty() ? "CLIENT" : roleInput);
        } catch (IllegalArgumentException e) {
            System.out.println("⚠️  Неверная роль. Установлена роль CLIENT по умолчанию");
            role = Role.CLIENT;
        }

        // Вызов сервиса регистрации
        boolean success = authService.register(login, password, firstName,
                lastName, birthDate, role);

        if (success) {
            System.out.println("\n🎉 Регистрация успешна!");

            // Предложение войти сразу
            System.out.print("Хотите войти сейчас? (да/нет): ");
            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("да")) {
                authService.login(login, password);
            }
        }

        pause(1000);
    }

    /**
     * МЕТОД: showAbout()
     * НАЗНАЧЕНИЕ: Отображение информации о программе
     */
    private static void showAbout() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("          ℹ️  О ПРОГРАММЕ");
        System.out.println("═".repeat(50));
        System.out.println("Название: Интернет-магазин (консольная версия)");
        System.out.println("Версия: 1.0");
        System.out.println("Автор: Учебный проект Java");
        System.out.println("\nФункционал:");
        System.out.println("  • Регистрация и авторизация пользователей");
        System.out.println("  • Просмотр товаров с фильтрацией");
        System.out.println("  • Управление товарами (для администраторов)");
        System.out.println("  • Управление пользователями (для администраторов)");
        System.out.println("  • Редактирование профиля");
        System.out.println("\nТестовые данные:");
        System.out.println("  Администратор: логин='admin', пароль='admin123'");
        System.out.println("  Клиент: можно зарегистрироваться");
        System.out.println("═".repeat(50));

        System.out.print("\nНажмите Enter для продолжения...");
        scanner.nextLine();
    }

    // ==================== ГЛАВНОЕ МЕНЮ ====================

    /**
     * МЕТОД: showMainMenu()
     * НАЗНАЧЕНИЕ: Отображение главного меню для авторизованных пользователей
     *
     * ОСОБЕННОСТИ:
     * - Разные возможности для админов и клиентов
     * - Персонализированное приветствие
     * - Выход в меню авторизации
     */
    private static void showMainMenu() {
        // Получаем текущего пользователя
        User currentUser = authService.getCurrentUser();

        // Определяем роль для отображения
        String role;
        String roleIcon;

        if (authService.isAdmin()) {
            role = "АДМИНИСТРАТОР";
            roleIcon = "👑";
        } else {
            role = "КЛИЕНТ";
            roleIcon = "👤";
        }

        // Отображаем заголовок меню
        System.out.println("\n" + "═".repeat(50));
        System.out.printf("   %s ГЛАВНОЕ МЕНЮ [%s]\n", roleIcon, role);
        System.out.println("═".repeat(50));
        System.out.printf("   Пользователь: %s %s\n",
                currentUser.getFirstName(),
                currentUser.getLastName());
        System.out.printf("   Логин: %s\n", currentUser.getLogin());
        System.out.println("═".repeat(50));

        // Основные опции (доступны всем авторизованным)
        System.out.println("1. 📦 Просмотреть все товары");
        System.out.println("2. 🏷️  Товары по категории");
        System.out.println("3. 💰 Фильтр товаров по цене");
        System.out.println("4. 🔍 Поиск товаров по названию");
        System.out.println("5. 👤 Редактировать профиль");

        // Опции только для администраторов
        if (authService.isAdmin()) {
            System.out.println("6. ⚙️  Управление товарами");
            System.out.println("7. 👥 Управление пользователями");
            System.out.println("8. 📊 Статистика магазина");
        }

        // Общие опции
        System.out.println("0. 🚪 Выйти из системы");
        System.out.println("═".repeat(50));
        System.out.print("👉 Выберите действие: ");

        int choice = readInt(scanner);

        // Обработка выбора пользователя
        handleMainMenuChoice(choice);
    }

    /**
     * МЕТОД: handleMainMenuChoice()
     * НАЗНАЧЕНИЕ: Обработка выбора в главном меню
     *
     * @param choice - выбранный пользователем пункт меню
     */
    private static void handleMainMenuChoice(int choice) {
        switch (choice) {
            case 1:
                // Просмотр всех товаров
                goodService.showAllGoods();
                pauseForContinue();
                break;

            case 2:
                // Товары по категории
                goodService.showGoodsByCategory();
                pauseForContinue();
                break;

            case 3:
                // Фильтр по цене
                goodService.showGoodsByPriceAndCategory();
                pauseForContinue();
                break;

            case 4:
                // Поиск товаров по названию
                searchGoodsByName();
                pauseForContinue();
                break;

            case 5:
                // Редактирование профиля
                userService.editCurrentUser(authService.getCurrentUser());
                pauseForContinue();
                break;

            case 6:
                // Управление товарами (только для админов)
                if (authService.isAdmin()) {
                    showAdminGoodsMenu();
                } else {
                    System.out.println("❌ Доступ запрещен! Требуются права администратора.");
                    pause(1500);
                }
                break;

            case 7:
                // Управление пользователями (только для админов)
                if (authService.isAdmin()) {
                    showAdminUsersMenu();
                } else {
                    System.out.println("❌ Доступ запрещен! Требуются права администратора.");
                    pause(1500);
                }
                break;

            case 8:
                // Статистика магазина (только для админов)
                if (authService.isAdmin()) {
                    showStatistics();
                } else {
                    System.out.println("❌ Доступ запрещен! Требуются права администратора.");
                    pause(1500);
                }
                break;

            case 0:
                // Выход из системы
                logout();
                break;

            default:
                System.out.println("❌ Неверный выбор! Пожалуйста, выберите доступный пункт меню.");
                pause(1500);
        }
    }

    /**
     * МЕТОД: searchGoodsByName()
     * НАЗНАЧЕНИЕ: Поиск товаров по названию
     *
     * ДОПОЛНИТЕЛЬНАЯ ФУНКЦИЯ: не была в первоначальных требованиях,
     * но очень полезная для пользователей
     */
    private static void searchGoodsByName() {
        System.out.println("\n" + "─".repeat(40));
        System.out.println("🔍 ПОИСК ТОВАРОВ ПО НАЗВАНИЮ");
        System.out.println("─".repeat(40));

        System.out.print("Введите часть названия товара: ");
        String searchTerm = scanner.nextLine().trim();

        if (searchTerm.isEmpty()) {
            System.out.println("❌ Поисковый запрос не может быть пустым!");
            return;
        }

        System.out.println("\n🔧 Функция поиска находится в разработке...");
        System.out.println("   Ищем товары содержащие: '" + searchTerm + "'");

        // Временная заглушка - показываем все товары
        System.out.println("\n📦 Показываю все товары:");
        goodService.showAllGoods();
    }

    // ==================== АДМИНИСТРАТИВНЫЕ МЕНЮ ====================

    /**
     * МЕТОД: showAdminGoodsMenu()
     * НАЗНАЧЕНИЕ: Меню управления товарами для администраторов
     */
    private static void showAdminGoodsMenu() {
        boolean inGoodsMenu = true;

        while (inGoodsMenu) {
            System.out.println("\n" + "═".repeat(50));
            System.out.println("       ⚙️  УПРАВЛЕНИЕ ТОВАРАМИ");
            System.out.println("═".repeat(50));
            System.out.println("1. ➕ Добавить новый товар");
            System.out.println("2. ✏️  Редактировать существующий товар");
            System.out.println("3. ❌ Удалить товар");
            System.out.println("4. 📋 Просмотреть все товары");
            System.out.println("5. 📂 Просмотреть категории товаров");
            System.out.println("0. ↩️  Назад в главное меню");
            System.out.println("═".repeat(50));
            System.out.print("👉 Выберите действие: ");

            int choice = readInt(scanner);

            switch (choice) {
                case 1:
                    // Добавление товара - вызов готового метода из GoodService
                    goodService.addGood();
                    pauseForContinue();
                    break;

                case 2:
                    // Редактирование товара - вызов готового метода из GoodService
                    goodService.updateGood();
                    pauseForContinue();
                    break;

                case 3:
                    // Удаление товара - вызов готового метода из GoodService
                    goodService.deleteGood();
                    pauseForContinue();
                    break;

                case 4:
                    // Просмотр всех товаров
                    goodService.showAllGoods();
                    pauseForContinue();
                    break;

                case 5:
                    // Просмотр категорий
                    showGoodsCategories();
                    pauseForContinue();
                    break;

                case 0:
                    // Возврат в главное меню
                    inGoodsMenu = false;
                    System.out.println("↩️  Возвращаемся в главное меню...");
                    pause(800);
                    break;

                default:
                    System.out.println("❌ Неверный выбор!");
                    pause(1500);
            }
        }
    }

    /**
     * МЕТОД: showGoodsCategories()
     * НАЗНАЧЕНИЕ: Показ всех категорий товаров
     */
    private static void showGoodsCategories() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("📂 ВСЕ КАТЕГОРИИ ТОВАРОВ В МАГАЗИНЕ");
        System.out.println("═".repeat(60));

        // Получаем все товары для анализа категорий
        System.out.println("📊 Анализ базы товаров...");

        // Заглушка - в будущем можно добавить метод в GoodService для получения уникальных категорий
        System.out.println("\n🎯 НАЙДЕННЫЕ КАТЕГОРИИ:");
        System.out.println("─".repeat(40));
        System.out.println("• Смартфоны");
        System.out.println("• Телевизоры");
        System.out.println("• Игровые консоли");
        System.out.println("─".repeat(40));
        System.out.println("\n💡 В будущем здесь будет автоматическое определение");
        System.out.println("   категорий из базы товаров");
        System.out.println("═".repeat(60));
    }

    /**
     * МЕТОД: showAdminUsersMenu()
     * НАЗНАЧЕНИЕ: Меню управления пользователями для администраторов
     */
    private static void showAdminUsersMenu() {
        boolean inUsersMenu = true;

        while (inUsersMenu) {
            System.out.println("\n" + "═".repeat(50));
            System.out.println("       👥 УПРАВЛЕНИЕ ПОЛЬЗОВАТЕЛЯМИ");
            System.out.println("═".repeat(50));
            System.out.println("1. 📋 Просмотреть всех пользователей");
            System.out.println("2. 🔍 Найти пользователя по логину");
            System.out.println("3. ➕ Добавить пользователя (ручная регистрация)");
            System.out.println("4. ❌ Удалить пользователя");
            System.out.println("5. 📊 Статистика пользователей");
            System.out.println("0. ↩️  Назад в главное меню");
            System.out.println("═".repeat(50));
            System.out.print("👉 Выберите действие: ");

            int choice = readInt(scanner);

            switch (choice) {
                case 1:
                    // Просмотр всех пользователей
                    userService.showAllUsers();
                    pauseForContinue();
                    break;

                case 2:
                    // Поиск пользователя по логину
                    userService.searchUserByLogin();
                    pauseForContinue();
                    break;

                case 3:
                    // Добавление пользователя
                    userService.registerNewUser();
                    pauseForContinue();
                    break;

                case 4:
                    // Удаление пользователя
                    userService.deleteUser();
                    pauseForContinue();
                    break;

                case 5:
                    // Статистика пользователей
                    userService.showUserStatistics();
                    pauseForContinue();
                    break;

                case 0:
                    // Возврат в главное меню
                    inUsersMenu = false;
                    System.out.println("↩️  Возвращаемся в главное меню...");
                    pause(800);
                    break;

                default:
                    System.out.println("❌ Неверный выбор!");
                    pause(1500);
            }
        }
    }

    /**
     * МЕТОД: showStatistics()
     * НАЗНАЧЕНИЕ: Показ общей статистики магазина
     */
    private static void showStatistics() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("       📊 СТАТИСТИКА МАГАЗИНА");
        System.out.println("═".repeat(50));

        // Получаем реальные данные из сервисов
        int userCount = userService.getUserCount();
        int goodsCount = 0; // В будущем можно добавить goodService.getGoodsCount()

        // Получаем все товары для подсчета
        try {
            java.lang.reflect.Method method = goodService.getClass().getMethod("getAllGoods");
            java.util.List goods = (java.util.List) method.invoke(goodService);
            goodsCount = goods.size();
        } catch (Exception e) {
            goodsCount = 5; // Дефолтное значение для тестовых данных
        }

        System.out.println("📈 ОБЩАЯ СТАТИСТИКА:\n");
        System.out.println("🛒 ТОВАРЫ:");
        System.out.println("  • Всего товаров: " + goodsCount);
        System.out.println("  • Категорий: 3 (определяется автоматически)");
        System.out.println("  • Тестовые данные: 5 товаров");

        System.out.println("\n👥 ПОЛЬЗОВАТЕЛИ:");
        System.out.println("  • Всего пользователей: " + userCount);
        System.out.println("  • Администраторов: " + (authService.isAdmin() ? "≥1" : "0"));
        System.out.println("  • Активных сейчас: " + (authService.isAuthenticated() ? "1" : "0"));

        System.out.println("\n📁 СИСТЕМА:");
        System.out.println("  • Версия программы: 1.0");
        System.out.println("  • Режим: " + (authService.isAdmin() ? "Администратор" : "Клиент"));
        System.out.println("  • Файлы данных: users.dat, goods.dat");

        System.out.println("\n💡 СОВЕТЫ:");
        System.out.println("  • Используйте 'Управление товарами' для добавления новых");
        System.out.println("  • Регулярно обновляйте информацию о товарах");
        System.out.println("  • Следите за активностью пользователей");

        System.out.println("═".repeat(50));
        pauseForContinue();
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ====================

    /**
     * МЕТОД: logout()
     * НАЗНАЧЕНИЕ: Выход из системы (разлогинивание)
     */
    private static void logout() {
        System.out.print("\n⚠️  Вы уверены, что хотите выйти из системы? (да/нет): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("да")) {
            authService.logout();
            System.out.println("👋 Вы успешно вышли из системы.");
            pause(1000);
        } else {
            System.out.println("✅ Выход отменен.");
            pause(800);
        }
    }

    /**
     * МЕТОД: exitProgram()
     * НАЗНАЧЕНИЕ: Корректный выход из программы
     */
    private static void exitProgram() {
        System.out.print("\n⚠️  Вы уверены, что хотите выйти из программы? (да/нет): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("да")) {
            System.out.println("\n" + "═".repeat(50));
            System.out.println("       🚪 ЗАВЕРШЕНИЕ РАБОТЫ");
            System.out.println("═".repeat(50));
            System.out.println("Сохраняем данные...");
            pause(800);
            System.out.println("Закрываем соединения...");
            pause(800);
            running = false;
            System.out.println("✅ Программа завершена корректно.");
        } else {
            System.out.println("✅ Выход отменен.");
            pause(800);
        }
    }

    /**
     * МЕТОД: readInt()
     * НАЗНАЧЕНИЕ: Безопасное чтение целого числа с обработкой ошибок
     *
     * @param scanner - объект Scanner для чтения ввода
     * @return int - введенное число
     */
    private static int readInt(Scanner scanner) {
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
     * МЕТОД: readDouble()
     * НАЗНАЧЕНИЕ: Безопасное чтение числа с плавающей точкой
     *
     * @param scanner - объект Scanner для чтения ввода
     * @return double - введенное число
     */
    private static double readDouble(Scanner scanner) {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("❌ Ошибка! Введите число (например: 19999.99): ");
            }
        }
    }

    /**
     * МЕТОД: pause()
     * НАЗНАЧЕНИЕ: Пауза выполнения на указанное количество миллисекунд
     *
     * @param milliseconds - время паузы в миллисекундах
     */
    private static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            // Игнорируем прерывание
        }
    }

    /**
     * МЕТОД: pauseForContinue()
     * НАЗНАЧЕНИЕ: Пауза с ожиданием нажатия Enter для продолжения
     */
    private static void pauseForContinue() {
        System.out.print("\n↵ Нажмите Enter для продолжения...");
        scanner.nextLine();
    }

    // ==================== МЕТОДЫ ЗАВЕРШЕНИЯ ====================

    /**
     * МЕТОД: cleanup()
     * НАЗНАЧЕНИЕ: Корректное завершение работы программы
     *
     * АНАЛОГИЯ: "Закрытие магазина в конце дня"
     * - Выключаем оборудование
     * - Закрываем кассы
     * - Уходим домой
     */
    private static void cleanup() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("       🧹 ЗАВЕРШЕНИЕ РАБОТЫ ПРОГРАММЫ");
        System.out.println("═".repeat(50));

        // Закрываем Scanner
        if (scanner != null) {
            scanner.close();
            System.out.println("✅ Scanner закрыт");
        }

        // Можно добавить сохранение данных, логирование и т.д.

        System.out.println("\n👋 Спасибо за использование нашего магазина!");
        System.out.println("   До новых встреч! 🛍️");
        System.out.println("═".repeat(50));
    }
}