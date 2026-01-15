/**
 * НАЗНАЧЕНИЕ: Управление хранением пользователей в файле
 * <p>
 * ЧТО МЫ ТУДА ДЕЛАЕМ:
 * 1. Загружаем пользователей из файла при запуске
 * 2. Сохраняем изменения в файл
 * 3. Предоставляем CRUD операции:
 * - Create (создание)
 * - Read (чтение)
 * - Update (обновление)
 * - Delete (удаление)
 * 4. Создаем начального админа если файла нет
 * <p>
 * ОСНОВНЫЕ МЕТОДЫ:
 * - loadUsers(): загрузка из файла
 * - saveUsers(): сохранение в файл
 * - addUser(): добавление нового
 * - findUserByLogin(): поиск по логину
 * - updateUser(): обновление данных
 * - deleteUser(): удаление
 */

package repository;

import entity.User;
import entity.Role;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    // Константа - имя файла для хранения
    private static final String USERS_FILE = "users.dat";

    // Список пользователей в памяти
    private List<User> users;

    // Конструктор - загружаем данные при создании
    public UserRepository() {
        this.users = loadUsers();
        System.out.println("[UserRepository] Инициализирован. Пользователей: " + users.size());
    }

    /**
     * ЗАГРУЗКА пользователей из файла
     * Алгоритм:
     * 1. Пытаемся открыть файл users.dat
     * 2. Если файл есть - читаем список пользователей
     * 3. Если файла нет - создаем начального админа
     * 4. Если ошибка - возвращаем пустой список
     */
    @SuppressWarnings("unchecked")
    private List<User> loadUsers() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(USERS_FILE))) {
            // Читаем объект из файла и преобразуем к List<User>
            List<User> loadedUsers = (List<User>) ois.readObject();
            System.out.println("[UserRepository] Загружено пользователей из файла: " + loadedUsers.size());
            return loadedUsers;
        } catch (FileNotFoundException e) {
            // Файла нет - это первый запуск программы
            System.out.println("[UserRepository] Файл " + USERS_FILE + " не найден. Создаю начального администратора...");
            return createDefaultUsers();
        } catch (IOException | ClassNotFoundException e) {
            // Любая другая ошибка
            System.err.println("[UserRepository] ❌ Ошибка при загрузке пользователей: " + e.getMessage());
            System.out.println("[UserRepository] Создаю пустую базу пользователей...");
            return new ArrayList<>();
        }
    }

    /**
     * СОЗДАНИЕ начальных пользователей
     * Только один пользователь - администратор
     */
    private List<User> createDefaultUsers() {
        List<User> defaultUsers = new ArrayList<>();

        // Создаем администратора
        User admin = new User(
                1,                      // id = 1
                "admin",               // login = admin
                "admin123",            // password = admin123
                "Администратор",       // firstName
                "Системы",             // lastName
                LocalDate.of(1990, 1, 1),  // birthDate
                Role.ADMIN             // role
        );

        defaultUsers.add(admin);
        System.out.println("[UserRepository] Создан начальный администратор: " + admin.getLogin());

        // Сохраняем созданных пользователей в файл
        saveUsers(defaultUsers);
        return defaultUsers;
    }

    /**
     * СОХРАНЕНИЕ пользователей в файл
     * Алгоритм:
     * 1. Открываем файл users.dat для записи
     * 2. Создаем ObjectOutputStream
     * 3. Записываем список users в файл
     * 4. Закрываем потоки (используйте try-with-resources)
     */
    private void saveUsers(List<User> usersToSave) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(USERS_FILE))) {

            // Записываем список пользователей в файл
            oos.writeObject(usersToSave);

            // Для отладки - выводим информацию о сохранении
            System.out.println("[UserRepository] ✅ Сохранено пользователей в файл: " + usersToSave.size());

        } catch (IOException e) {
            System.err.println("[UserRepository] ❌ Ошибка при сохранении пользователей: " + e.getMessage());
            e.printStackTrace();

            // Показываем путь к файлу для диагностики
            File file = new File(USERS_FILE);
            System.err.println("[UserRepository] Путь к файлу: " + file.getAbsolutePath());
            System.err.println("[UserRepository] Можно писать: " + file.getParentFile().canWrite());
        }
    }

    /**
     * ДОБАВЛЕНИЕ нового пользователя
     */
    public void addUser(User user) {
        users.add(user);
        saveUsers(users);  // Сохраняем изменения
        System.out.println("[UserRepository] ✅ Добавлен новый пользователь: " + user.getLogin() +
                " (ID: " + user.getId() + ")");
    }

    /**
     * ПОЛУЧЕНИЕ всех пользователей
     * Возвращаем копию списка (для безопасности)
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    /**
     * ПОИСК пользователя по логину
     * Используем Stream API для поиска
     */
    public User findUserByLogin(String login) {
        return users.stream()
                .filter(user -> user.getLogin().equals(login))
                .findFirst()      // Находим первый подходящий
                .orElse(null);    // Или null если не нашли
    }

    /**
     * ПОИСК пользователя по ID
     */
    public User findUserById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    /**
     * ОБНОВЛЕНИЕ данных пользователя
     */
    public void updateUser(User updatedUser) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == updatedUser.getId()) {
                users.set(i, updatedUser);  // Заменяем старые данные
                saveUsers(users);           // Сохраняем
                System.out.println("[UserRepository] ✅ Обновлен пользователь: " + updatedUser.getLogin());
                return;
            }
        }
        System.out.println("[UserRepository] ❌ Пользователь с ID " + updatedUser.getId() + " не найден для обновления");
    }

    /**
     * УДАЛЕНИЕ пользователя по ID
     */
    public void deleteUser(int id) {
        boolean removed = users.removeIf(user -> user.getId() == id);
        if (removed) {
            saveUsers(users);
            System.out.println("[UserRepository] ✅ Удален пользователь с ID: " + id);
        } else {
            System.out.println("[UserRepository] ❌ Пользователь с ID " + id + " не найден для удаления");
        }
    }

    /**
     * ГЕНЕРАЦИЯ нового ID
     * Находим максимальный ID и добавляем 1
     */
    public int getNextId() {
        int maxId = 0;
        for (User user : users) {
            if (user.getId() > maxId) {
                maxId = user.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * Проверка существования пользователя
     */
    public boolean exists(String login) {
        return findUserByLogin(login) != null;
    }

    /**
     * Получение количества пользователей
     */
    public int count() {
        return users.size();
    }

    /**
     * Очистка всех пользователей (для тестирования)
     */
    public void clear() {
        users.clear();
        saveUsers(users);
        System.out.println("[UserRepository] Все пользователи удалены");
    }
}