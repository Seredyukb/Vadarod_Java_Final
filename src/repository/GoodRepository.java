package repository;

import entity.Good;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors; // Добавьте этот импорт

public class GoodRepository {
    private static final String GOODS_FILE = "goods.dat";
    private List<Good> goods;

    public GoodRepository() {
        goods = loadGoods();
    }

    @SuppressWarnings("unchecked")
    private List<Good> loadGoods() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(GOODS_FILE))) {
            return (List<Good>) ois.readObject();
        } catch (FileNotFoundException e) {
            // Файл не существует, создаем тестовые товары
            List<Good> defaultGoods = createDefaultGoods();
            saveGoods(defaultGoods);
            return defaultGoods;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке товаров: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<Good> createDefaultGoods() {
        List<Good> defaultGoods = new ArrayList<>();
        defaultGoods.add(new Good(1, "iPhone 15", "IPH15-001", "Apple",
                "Смартфоны", 89999, 12));
        defaultGoods.add(new Good(2, "Samsung Galaxy S23", "SGS23-002", "Samsung",
                "Смартфоны", 74999, 12));
        defaultGoods.add(new Good(3, "Xiaomi Redmi Note 12", "XRN12-003", "Xiaomi",
                "Смартфоны", 24999, 6));
        defaultGoods.add(new Good(4, "LG Smart TV", "LGTV-004", "LG",
                "Телевизоры", 54999, 0));
        defaultGoods.add(new Good(5, "Sony PlayStation 5", "PS5-005", "Sony",
                "Игровые консоли", 59999, 16));
        return defaultGoods;
    }

    private void saveGoods(List<Good> goodsToSave) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(GOODS_FILE))) {
            oos.writeObject(goodsToSave);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении товаров: " + e.getMessage());
        }
    }

    public void save() {
        saveGoods(goods);
    }

    public void addGood(Good good) {
        goods.add(good);
        save();
    }

    public List<Good> getAllGoods() {
        return new ArrayList<>(goods); // Возвращаем копию, но изменяемую
    }

    public Good findGoodById(int id) {
        return goods.stream()
                .filter(good -> good.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public void updateGood(Good updatedGood) {
        for (int i = 0; i < goods.size(); i++) {
            if (goods.get(i).getId() == updatedGood.getId()) {
                goods.set(i, updatedGood);
                save();
                return;
            }
        }
    }

    public void deleteGood(int id) {
        goods.removeIf(good -> good.getId() == id);
        save();
    }

    // ★ ИСПРАВЛЕНО: используем Collectors.toList() вместо .toList() ★
    public List<Good> getGoodsByCategory(String category) {
        return goods.stream()
                .filter(good -> good.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList()); // ← Изменяемый список!
    }

    // ★ ИСПРАВЛЕНО: используем Collectors.toList() вместо .toList() ★
    public List<Good> getGoodsByPriceRange(double minPrice, double maxPrice) {
        return goods.stream()
                .filter(good -> good.getPrice() >= minPrice && good.getPrice() <= maxPrice)
                .collect(Collectors.toList()); // ← Изменяемый список!
    }

    // ★ ИСПРАВЛЕНО: используем Collectors.toList() вместо .toList() ★
    public List<Good> getGoodsByCategoryAndPrice(String category, double minPrice, double maxPrice) {
        return goods.stream()
                .filter(good -> good.getCategory().equalsIgnoreCase(category) &&
                        good.getPrice() >= minPrice && good.getPrice() <= maxPrice)
                .collect(Collectors.toList()); // ← Изменяемый список!
    }

    public int getNextId() {
        return goods.stream()
                .mapToInt(Good::getId)
                .max()
                .orElse(0) + 1;
    }
}