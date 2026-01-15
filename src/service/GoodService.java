package service;

import entity.Good;
import repository.GoodRepository;

import java.util.List;
import java.util.Scanner;

public class GoodService {
    private GoodRepository goodRepository;
    private Scanner scanner;

    public GoodService() {
        this.goodRepository = new GoodRepository();
        this.scanner = new Scanner(System.in);
    }

    public void showAllGoods() {
        List<Good> goods = goodRepository.getAllGoods();
        if (goods.isEmpty()) {
            System.out.println("Товары не найдены.");
            return;
        }

        System.out.println("\n=== Список всех товаров ===");
        for (Good good : goods) {
            System.out.println(good);
        }
        System.out.println("============================\n");
    }

    public void showGoodsByCategory() {
        System.out.print("Введите категорию: ");
        String category = scanner.nextLine();

        List<Good> goods = goodRepository.getGoodsByCategory(category);
        if (goods.isEmpty()) {
            System.out.println("Товары в категории '" + category + "' не найдены.");
            return;
        }

        System.out.println("\n=== Товары в категории '" + category + "' ===");
        for (Good good : goods) {
            System.out.println(good);
        }
        System.out.println("=========================================\n");
    }

    public void showGoodsByPriceAndCategory() {
        System.out.print("Введите минимальную цену: ");
        double minPrice = Double.parseDouble(scanner.nextLine());

        System.out.print("Введите максимальную цену: ");
        double maxPrice = Double.parseDouble(scanner.nextLine());

        System.out.print("Введите категорию (или оставьте пустым для всех): ");
        String category = scanner.nextLine();

        List<Good> goods;
        if (category.isEmpty()) {
            goods = goodRepository.getGoodsByPriceRange(minPrice, maxPrice);
        } else {
            goods = goodRepository.getGoodsByCategoryAndPrice(category, minPrice, maxPrice);
        }

        if (goods.isEmpty()) {
            System.out.println("Товары не найдены по заданным критериям.");
            return;
        }

        System.out.println("\n=== Отфильтрованные товары ===");
        goods.sort((g1, g2) -> Double.compare(g1.getPrice(), g2.getPrice()));
        for (Good good : goods) {
            System.out.println(good);
        }
        System.out.println("==============================\n");
    }

    public void addGood() {
        System.out.println("\n=== Добавление нового товара ===");

        System.out.print("Название: ");
        String name = scanner.nextLine();

        System.out.print("Код товара: ");
        String code = scanner.nextLine();

        System.out.print("Бренд: ");
        String brand = scanner.nextLine();

        System.out.print("Категория: ");
        String category = scanner.nextLine();

        System.out.print("Цена: ");
        double price = Double.parseDouble(scanner.nextLine());

        System.out.print("Возрастное ограничение: ");
        int ageRestriction = Integer.parseInt(scanner.nextLine());

        Good newGood = new Good(
                goodRepository.getNextId(),
                name,
                code,
                brand,
                category,
                price,
                ageRestriction
        );

        goodRepository.addGood(newGood);
        System.out.println("Товар успешно добавлен!");
    }

    public void updateGood() {
        System.out.print("Введите ID товара для редактирования: ");
        int id = Integer.parseInt(scanner.nextLine());

        Good good = goodRepository.findGoodById(id);
        if (good == null) {
            System.out.println("Товар с ID " + id + " не найден.");
            return;
        }

        System.out.println("\nТекущие данные товара:");
        System.out.println(good);
        System.out.println("\n=== Редактирование товара ===");

        System.out.print("Новое название (текущее: " + good.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) good.setName(name);

        System.out.print("Новый код (текущий: " + good.getCode() + "): ");
        String code = scanner.nextLine();
        if (!code.isEmpty()) good.setCode(code);

        System.out.print("Новый бренд (текущий: " + good.getBrand() + "): ");
        String brand = scanner.nextLine();
        if (!brand.isEmpty()) good.setBrand(brand);

        System.out.print("Новая категория (текущая: " + good.getCategory() + "): ");
        String category = scanner.nextLine();
        if (!category.isEmpty()) good.setCategory(category);

        System.out.print("Новая цена (текущая: " + good.getPrice() + "): ");
        String priceStr = scanner.nextLine();
        if (!priceStr.isEmpty()) good.setPrice(Double.parseDouble(priceStr));

        System.out.print("Новое возрастное ограничение (текущее: " + good.getAgeRestriction() + "+): ");
        String ageStr = scanner.nextLine();
        if (!ageStr.isEmpty()) good.setAgeRestriction(Integer.parseInt(ageStr));

        goodRepository.updateGood(good);
        System.out.println("Товар успешно обновлен!");
    }

    public void deleteGood() {
        System.out.print("Введите ID товара для удаления: ");
        int id = Integer.parseInt(scanner.nextLine());

        Good good = goodRepository.findGoodById(id);
        if (good != null) {
            System.out.print("Вы уверены, что хотите удалить товар '" +
                    good.getName() + "'? (да/нет): ");
            String confirm = scanner.nextLine();
            if (confirm.equalsIgnoreCase("да")) {
                goodRepository.deleteGood(id);
                System.out.println("Товар удален.");
            }
        } else {
            System.out.println("Товар с ID " + id + " не найден.");
        }
    }
}