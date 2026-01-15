/**
 * НАЗНАЧЕНИЕ: Управление входом/выходом/регистрацией
 * <p>
 * ЧТО МЫ ТУДА ДЕЛАЕМ:
 * 1. Реализуем логику регистрации новых пользователей
 * 2. Проверяем логин/пароль при входе
 * 3. Храним текущего авторизованного пользователя
 * 4. Проверяем права доступа
 * <p>
 * КЛЮЧЕВОЕ ПОЛЕ:
 * - currentUser: кто сейчас в системе (или null)
 * <p>
 * ПРИНЦИП РАБОТЫ:
 * 1. Пользователь вводит логин/пароль
 * 2. Ищем пользователя в репозитории
 * 3. Сравниваем пароли
 * 4. Если ок - запоминаем как currentUser
 */

package service;

import entity.User;
import entity.Role;
import repository.UserRepository;

public class AuthService {
    private UserRepository userRepository;
    private User currentUser;  // Текущий авторизованный пользователь

    public AuthService() {
        this.userRepository = new UserRepository();
        this.currentUser = null;  // Изначально никто не авторизован
    }

    /**
     * РЕГИСТРАЦИЯ нового пользователя
     * Возвращает true если успешно, false если ошибка
     */
    public boolean register(String login, String password, String firstName,
                            String lastName, String birthDateStr, Role role) {

        // 1. Проверяем, нет ли уже такого логина
        if (userRepository.findUserByLogin(login) != null) {
            System.out.println("Ошибка: пользователь с логином '" + login + "' уже существует!");
            return false;
        }

        try {
            // 2. Преобразуем строку даты в LocalDate
            java.time.LocalDate birthDate = java.time.LocalDate.parse(birthDateStr);

            // 3. Генерируем новый ID
            int newId = userRepository.getNextId();

            // 4. Создаем объект User
            User newUser = new User(newId, login, password,
                    firstName, lastName, birthDate, role);

            // 5. Сохраняем в репозиторий
            userRepository.addUser(newUser);

            System.out.println("✅ Регистрация успешна! Добро пожаловать, " + firstName);
            return true;

        } catch (Exception e) {
            System.out.println("❌ Ошибка при регистрации: " + e.getMessage());
            return false;
        }
    }

    /**
     * АВТОРИЗАЦИЯ (вход в систему)
     */
    public boolean login(String login, String password) {
        // 1. Ищем пользователя по логину
        User user = userRepository.findUserByLogin(login);

        // 2. Проверяем, нашли ли и совпадает ли пароль
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;  // Запоминаем как текущего
            System.out.println("✅ Авторизация успешна! Добро пожаловать, " + user.getFirstName());
            return true;
        }

        System.out.println("❌ Неверный логин или пароль!");
        return false;
    }

    /**
     * ВЫХОД из системы
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("👋 До свидания, " + currentUser.getFirstName() + "!");
        }
        currentUser = null;  // "Забываем" пользователя
    }

    /**
     * ПРОВЕРКА: авторизован ли кто-то?
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    /**
     * ПРОВЕРКА: является ли текущий пользователь админом?
     */
    public boolean isAdmin() {
        // Только если авторизован И роль = ADMIN
        return isAuthenticated() && currentUser.getRole() == Role.ADMIN;
    }

    /**
     * ПОЛУЧЕНИЕ текущего пользователя
     */
    public User getCurrentUser() {
        return currentUser;
    }
}