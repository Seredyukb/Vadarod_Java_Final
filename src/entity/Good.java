/**
 * НАЗНАЧЕНИЕ: Модель товара в магазине
 * <p>
 * ЧТО МЫ ТУДА ДЕЛАЕМ:
 * 1. Определяем характеристики товара
 * 2. Реализуем Serializable для сохранения
 * 3. Создаем удобные конструкторы
 * 4. Добавляем методы доступа
 * <p>
 * СТРУКТУРА ПОЛЕЙ:
 * - id: уникальный ID товара
 * - name: название товара
 * - code: артикул/код товара
 * - brand: бренд производителя
 * - category: категория (телефоны, телевизоры)
 * - price: цена в рублях
 * - ageRestriction: возрастное ограничение (12+, 18+)
 */

package entity;

import java.io.Serializable;

public class Good implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String code;
    private String brand;
    private String category;
    private double price;
    private int ageRestriction;

    // Конструктор по умолчанию
    public Good() {
    }

    // Конструктор с параметрами
    public Good(int id, String name, String code, String brand, String category, double price, int ageRestriction) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.brand = brand;
        this.category = category;
        this.price = price;
        this.ageRestriction = ageRestriction;
    }

    // Конструктор без ID (для создания новых товаров)
    public Good(String name, String code, String brand, String category, double price, int ageRestriction) {
        this.name = name;
        this.code = code;
        this.brand = brand;
        this.category = category;
        this.price = price;
        this.ageRestriction = ageRestriction;
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getAgeRestriction() {
        return ageRestriction;
    }

    public void setAgeRestriction(int ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    // Метод toString() для красивого вывода
    @Override
    public String toString() {
        return String.format(
                "Товар [ID=%d, Название='%s', Артикул='%s', Бренд='%s', Категория='%s', Цена=%.2f руб., Возрастное ограничение=%d+]",
                id, name, code, brand, category, price, ageRestriction
        );
    }
}