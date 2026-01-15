/**
 * ============================================================
 * КЛАСС: User
 * НАЗНАЧЕНИЕ: Модель пользователя системы (Entity/Domain объект)
 * <p>
 * АНАЛОГИЯ: "Паспорт гражданина" или "Учетная карточка сотрудника":
 * - Содержит всю идентификационную информацию
 * - Уникален для каждого пользователя
 * - Используется для аутентификации и авторизации
 * - Сохраняется в системе (сериализуется)
 * <p>
 * ПРИНЦИПЫ РЕАЛИЗАЦИИ:
 * 1. Immutable by design: поля приватные, доступ через геттеры/сеттеры
 * 2. Serializable: может быть сохранен в файл/БД
 * 3. Value Object: содержит только данные и базовую логику
 * 4. Validation ready: подготовлен для валидации полей
 * <p>
 * ОТВЕТСТВЕННОСТИ:
 * - Хранение данных пользователя
 * - Базовая валидация целостности данных
 * - Предоставление данных в удобном формате
 * - Поддержка сериализации/десериализации
 * ============================================================
 */

package entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

public class User implements Serializable {

    // ==================== СЕРИАЛИЗАЦИЯ ====================

    /**
     * serialVersionUID - идентификатор версии для сериализации
     *
     * ЗАЧЕМ НУЖЕН:
     * - Гарантирует совместимость при чтении/записи объектов
     * - Если изменить класс, но оставить тот же UID - старые файлы откроются
     * - Рекомендуется явно задавать значение
     *
     * АНАЛОГИЯ: "Номер версии документа" - если меняем формат, увеличиваем номер
     */
    private static final long serialVersionUID = 20241130L; // ГГГГММДД - дата создания

    // ==================== ПОЛЯ КЛАССА ====================

    /**
     * id - уникальный идентификатор пользователя
     * АНАЛОГИЯ: "Номер паспорта" - уникален для каждого гражданина
     *
     * ОСОБЕННОСТИ:
     * - Первичный ключ в системе
     * - Не изменяется после создания
     * - Автоматически генерируется
     */
    private int id;

    /**
     * login - уникальное имя для входа в систему
     * АНАЛОГИЯ: "Логин в социальной сети" или "Email"
     *
     * ТРЕБОВАНИЯ:
     * - Должен быть уникальным в системе
     * - Используется для аутентификации
     * - Не должен содержать спецсимволов (ограничение для безопасности)
     */
    private String login;

    /**
     * password - пароль для входа в систему
     * АНАЛОГИЯ: "Пин-код банковской карты"
     *
     * БЕЗОПАСНОСТЬ:
     * - В реальной системе должен храниться в хэшированном виде
     * - Минимальная длина - 6 символов
     * - Не должен быть простым (123456, password и т.д.)
     */
    private String password;

    /**
     * firstName - реальное имя пользователя
     * АНАЛОГИЯ: "Имя в паспорте"
     */
    private String firstName;

    /**
     * lastName - фамилия пользователя
     * АНАЛОГИЯ: "Фамилия в паспорте"
     */
    private String lastName;

    /**
     * birthDate - дата рождения пользователя
     * АНАЛОГИЯ: "Дата рождения в свидетельстве"
     *
     * ИСПОЛЬЗОВАНИЕ:
     * - Расчет возраста
     * - Проверка возрастных ограничений
     * - Поздравление с днем рождения
     */
    private LocalDate birthDate;

    /**
     * role - роль пользователя в системе
     * АНАЛОГИЯ: "Должность в компании"
     *
     * ВАРИАНТЫ:
     * - ADMIN: полный доступ ко всем функциям
     * - CLIENT: ограниченный доступ (только просмотр)
     */
    private Role role;

    /**
     * created - дата и время создания учетной записи
     * АНАЛОГИЯ: "Дата выдачи паспорта"
     *
     * ЗАЧЕМ НУЖНО:
     * - Аудит: кто когда создал
     * - Статистика: новые пользователи за период
     * - Очистка: удаление неактивных аккаунтов
     */
    private LocalDateTime created;

    /**
     * lastLogin - дата и время последнего входа
     * АНАЛОГИЯ: "Последний раз когда заходили в приложение"
     *
     * ИСПОЛЬЗОВАНИЕ:
     * - Определение активности пользователя
     * - Безопасность: подозрительная активность
     * - Удобство: "Добро пожаловать назад!"
     */
    private LocalDateTime lastLogin;

    /**
     * isActive - флаг активности учетной записи
     * АНАЛОГИЯ: "Карта заблокирована/разблокирована"
     *
     * ИСПОЛЬЗОВАНИЕ:
     * - Временная блокировка за нарушения
     * - Деактивация удаленных пользователей
     * - Режим "отпуска" для сотрудников
     */
    private boolean isActive;

    /**
     * email - электронная почта пользователя
     * АНАЛОГИЯ: "Контактный email"
     *
     * ИСПОЛЬЗОВАНИЕ:
     * - Восстановление пароля
     * - Уведомления о заказах
     * - Рассылка новостей
     */
    private String email;

    /**
     * phone - номер телефона пользователя
     * АНАЛОГИЯ: "Контактный телефон"
     */
    private String phone;

    // ==================== КОНСТРУКТОРЫ ====================

    /**
     * Конструктор по умолчанию
     * Требуется для:
     * 1. Сериализации/десериализации
     * 2. Создания через рефлексию
     * 3. Инициализации с последующим заполнением полей
     */
    public User() {
        // Устанавливаем значения по умолчанию
        this.isActive = true; // Новый пользователь активен по умолчанию
        this.created = LocalDateTime.now(); // Запоминаем время создания
        this.lastLogin = null; // Еще не логинился
    }

    /**
     * Основной конструктор для создания пользователя
     * Используется при регистрации нового пользователя
     *
     * @param id уникальный идентификатор (генерируется автоматически)
     * @param login уникальный логин для входа
     * @param password пароль (в будущем - хэш пароля)
     * @param firstName имя пользователя
     * @param lastName фамилия пользователя
     * @param birthDate дата рождения
     * @param role пользователя (ADMIN/CLIENT)
     */
    public User(int id, String login, String password,
                String firstName, String lastName,
                LocalDate birthDate, Role role) {
        // Вызов конструктора по умолчанию для инициализации полей
        this();

        // Устанавливаем переданные значения
        this.id = id;
        this.login = login;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.role = role;

        // Дополнительные поля по умолчанию
        this.email = ""; // Пока без email
        this.phone = ""; // Пока без телефона
    }

    /**
     * Расширенный конструктор с дополнительными полями
     * Используется администраторами для создания полного профиля
     */
    public User(int id, String login, String password,
                String firstName, String lastName,
                LocalDate birthDate, Role role,
                String email, String phone) {
        this(id, login, password, firstName, lastName, birthDate, role);
        this.email = email;
        this.phone = phone;
    }

    /**
     * Конструктор копирования
     * Создает новый объект с такими же значениями полей
     *
     * @param other пользователь для копирования
     */
    public User(User other) {
        this.id = other.id;
        this.login = other.login;
        this.password = other.password;
        this.firstName = other.firstName;
        this.lastName = other.lastName;
        this.birthDate = other.birthDate;
        this.role = other.role;
        this.created = other.created;
        this.lastLogin = other.lastLogin;
        this.isActive = other.isActive;
        this.email = other.email;
        this.phone = other.phone;
    }

    // ==================== ГЕТТЕРЫ ====================

    /**
     * Получение уникального ID пользователя
     * @return уникальный идентификатор
     */
    public int getId() {
        return id;
    }

    /**
     * Получение логина пользователя
     * @return логин для входа в систему
     */
    public String getLogin() {
        return login;
    }

    /**
     * Получение пароля пользователя
     * ВНИМАНИЕ: В реальной системе этот метод не должен существовать!
     * Пароли должны проверяться через специальный метод, а не возвращаться.
     *
     * @return пароль (в учебных целях)
     */
    public String getPassword() {
        return password;
    }

    /**
     * Получение имени пользователя
     * @return имя
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Получение фамилии пользователя
     * @return фамилия
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Получение полного имени (имя + фамилия)
     * Удобно для отображения в интерфейсе
     *
     * @return полное имя пользователя
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Получение даты рождения
     * @return дата рождения
     */
    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * Получение роли пользователя
     * @return роль (ADMIN/CLIENT)
     */
    public Role getRole() {
        return role;
    }

    /**
     * Получение даты создания учетной записи
     * @return дата и время создания
     */
    public LocalDateTime getCreated() {
        return created;
    }

    /**
     * Получение даты последнего входа
     * @return дата и время последнего входа (или null если еще не входил)
     */
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    /**
     * Проверка активности учетной записи
     * @return true если учетная запись активна
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * Получение email пользователя
     * @return email адрес
     */
    public String getEmail() {
        return email;
    }

    /**
     * Получение номера телефона
     * @return номер телефона
     */
    public String getPhone() {
        return phone;
    }

    // ==================== СЕТТЕРЫ ====================

    /**
     * Установка уникального ID
     * Используется только при создании пользователя
     *
     * @param id новый уникальный идентификатор
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Установка логина пользователя
     * Должна включать валидацию на уникальность
     *
     * @param login новый логин
     */
    public void setLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
        this.login = login.trim();
    }

    /**
     * Установка пароля пользователя
     * В реальной системе: принимает пароль, хэширует и сохраняет хэш
     *
     * @param password новый пароль
     */
    public void setPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Пароль должен содержать минимум 6 символов");
        }
        this.password = password;
    }

    /**
     * Установка имени пользователя
     *
     * @param firstName новое имя
     */
    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        this.firstName = firstName.trim();
    }

    /**
     * Установка фамилии пользователя
     *
     * @param lastName новая фамилия
     */
    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Фамилия не может быть пустой");
        }
        this.lastName = lastName.trim();
    }

    /**
     * Установка даты рождения
     *
     * @param birthDate новая дата рождения
     */
    public void setBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Дата рождения не может быть null");
        }
        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Дата рождения не может быть в будущем");
        }
        this.birthDate = birthDate;
    }

    /**
     * Установка роли пользователя
     *
     * @param role новая роль
     */
    public void setRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Роль не может быть null");
        }
        this.role = role;
    }

    /**
     * Установка даты создания
     * Используется при загрузке из БД/файла
     *
     * @param created дата создания
     */
    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    /**
     * Установка даты последнего входа
     * Вызывается при успешной аутентификации
     *
     * @param lastLogin дата последнего входа
     */
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    /**
     * Обновление даты последнего входа на текущее время
     * Удобный метод для сервиса авторизации
     */
    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }

    /**
     * Установка активности учетной записи
     *
     * @param active true - активна, false - заблокирована
     */
    public void setActive(boolean active) {
        isActive = active;
    }

    /**
     * Активация учетной записи
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Деактивация (блокировка) учетной записи
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Установка email адреса
     *
     * @param email новый email
     */
    public void setEmail(String email) {
        // Базовая валидация email
        if (email != null && !email.isEmpty() && !email.contains("@")) {
            throw new IllegalArgumentException("Неверный формат email");
        }
        this.email = email != null ? email.trim() : "";
    }

    /**
     * Установка номера телефона
     *
     * @param phone новый номер телефона
     */
    public void setPhone(String phone) {
        // Можно добавить валидацию формата телефона
        this.phone = phone != null ? phone.trim() : "";
    }

    // ==================== БИЗНЕС-МЕТОДЫ ====================

    /**
     * Расчет возраста пользователя
     *
     * @return возраст в годах
     */
    public int getAge() {
        if (birthDate == null) {
            return 0;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    /**
     * Проверка, является ли пользователь администратором
     *
     * @return true если роль ADMIN
     */
    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    /**
     * Проверка, является ли пользователь клиентом
     *
     * @return true если роль CLIENT
     */
    public boolean isClient() {
        return this.role == Role.CLIENT;
    }

    /**
     * Проверка, соответствует ли пароль
     * В реальной системе: сравнивает хэши
     *
     * @param password пароль для проверки
     * @return true если пароль верный
     */
    public boolean checkPassword(String password) {
        if (password == null || this.password == null) {
            return false;
        }
        return this.password.equals(password);
    }

    /**
     * Проверка, был ли пользователь активен в последние N дней
     *
     * @param days количество дней
     * @return true если был активен
     */
    public boolean wasActiveLastDays(int days) {
        if (lastLogin == null) {
            return false;
        }
        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);
        return lastLogin.isAfter(cutoff);
    }

    /**
     * Проверка, является ли пользователь совершеннолетним
     *
     * @return true если возраст 18+
     */
    public boolean isAdult() {
        return getAge() >= 18;
    }

    /**
     * Получение инициалов (И. О. Фамилия)
     *
     * @return инициалы пользователя
     */
    public String getInitials() {
        if (firstName == null || firstName.isEmpty() || lastName == null || lastName.isEmpty()) {
            return login;
        }
        String firstInitial = firstName.charAt(0) + ".";
        String lastInitial = lastName.charAt(0) + ".";
        return firstInitial + lastInitial + " " + lastName;
    }

    // ==================== МЕТОДЫ Object ====================

    /**
     * Сравнение пользователей по ID
     * Два пользователя равны, если у них одинаковый ID
     *
     * @param obj объект для сравнения
     * @return true если пользователи равны
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return id == user.id;
    }

    /**
     * Хэш-код на основе ID
     *
     * @return хэш-код пользователя
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    /**
     * Строковое представление пользователя
     * Разные варианты для разных целей
     *
     * @return строковое представление
     */
    @Override
    public String toString() {
        // Базовый вариант: для логов и отладки
        return String.format("User{id=%d, login='%s', name='%s %s', role=%s, active=%s}",
                id, login, firstName, lastName, role, isActive);
    }

    /**
     * Детальное строковое представление
     * Для административных целей
     *
     * @return детальная информация о пользователе
     */
    public String toDetailedString() {
        return String.format(
                "┌─ ПОЛЬЗОВАТЕЛЬ ──────────────────────────\n" +
                        "│ ID:           %d\n" +
                        "│ Логин:        %s\n" +
                        "│ Имя:          %s %s\n" +
                        "│ Дата рождения: %s (Возраст: %d)\n" +
                        "│ Роль:         %s\n" +
                        "│ Email:        %s\n" +
                        "│ Телефон:      %s\n" +
                        "│ Создан:       %s\n" +
                        "│ Последний вход: %s\n" +
                        "│ Активен:      %s\n" +
                        "└─────────────────────────────────────────",
                id, login, firstName, lastName,
                birthDate != null ? birthDate : "Не указана", getAge(),
                role,
                email.isEmpty() ? "Не указан" : email,
                phone.isEmpty() ? "Не указан" : phone,
                created != null ? created.toLocalDate() : "Неизвестно",
                lastLogin != null ? lastLogin.toLocalDate() : "Никогда",
                isActive ? "✅ Да" : "❌ Нет"
        );
    }

    /**
     * Краткое представление для списков
     *
     * @return краткая информация
     */
    public String toShortString() {
        return String.format("%s (%s) - %s",
                getFullName(),
                login,
                role == Role.ADMIN ? "👑 Админ" : "👤 Клиент");
    }

    // ==================== СТАТИЧЕСКИЕ МЕТОДЫ ====================

    /**
     * Создание тестового пользователя-администратора
     * Используется для инициализации системы
     *
     * @return тестовый администратор
     */
    public static User createDefaultAdmin() {
        User admin = new User();
        admin.setId(1);
        admin.setLogin("admin");
        admin.setPassword("admin123");
        admin.setFirstName("Администратор");
        admin.setLastName("Системы");
        admin.setBirthDate(LocalDate.of(1990, 1, 1));
        admin.setRole(Role.ADMIN);
        admin.setEmail("admin@example.com");
        admin.setPhone("+79991234567");
        admin.setCreated(LocalDateTime.now().minusMonths(1));
        admin.setActive(true);
        return admin;
    }

    /**
     * Создание тестового пользователя-клиента
     *
     * @return тестовый клиент
     */
    public static User createDefaultClient() {
        User client = new User();
        client.setId(2);
        client.setLogin("client");
        client.setPassword("client123");
        client.setFirstName("Иван");
        client.setLastName("Иванов");
        client.setBirthDate(LocalDate.of(2000, 5, 15));
        client.setRole(Role.CLIENT);
        client.setEmail("ivan@example.com");
        client.setPhone("+79997654321");
        client.setCreated(LocalDateTime.now().minusDays(10));
        client.setActive(true);
        return client;
    }

    /**
     * Валидация логина
     *
     * @param login логин для проверки
     * @return true если логин валиден
     */
    public static boolean isValidLogin(String login) {
        if (login == null || login.trim().length() < 3 || login.trim().length() > 20) {
            return false;
        }
        // Только буквы, цифры, подчеркивание
        return login.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Валидация пароля
     *
     * @param password пароль для проверки
     * @return true если пароль валиден
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Валидация email (базовая)
     *
     * @param email email для проверки
     * @return true если email валиден
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Email не обязателен
        }
        return email.contains("@") && email.contains(".");
    }
}