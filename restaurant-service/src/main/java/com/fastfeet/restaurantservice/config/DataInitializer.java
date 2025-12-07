package com.fastfeet.restaurantservice.config;

import com.fastfeet.restaurantservice.model.MenuCategory;
import com.fastfeet.restaurantservice.model.MenuItem;
import com.fastfeet.restaurantservice.model.Restaurant;
import com.fastfeet.restaurantservice.repository.RestaurantRepository;
import com.fastfeet.restaurantservice.repository.MenuCategoryRepository;
import com.fastfeet.restaurantservice.repository.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuCategoryRepository menuCategoryRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Override
    public void run(String... args) throws Exception {
        if (restaurantRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        // Ресторан 1: Итальянская кухня Mama Mia
        Restaurant mammaMia = new Restaurant(
            "Mama Mia",
            "ул. Пушкина, д. 10",
            "+7 (495) 123-45-67",
            "info@mamamia.ru"
        );
        mammaMia.setDescription("Аутентичная итальянская кухня с настоящими рецептами из Италии");
        mammaMia.setIsActive(true);
        mammaMia = restaurantRepository.save(mammaMia);

        MenuCategory mammaMiaMain = new MenuCategory(mammaMia, "Основные блюда", "Основные блюда итальянской кухни");
        mammaMiaMain = menuCategoryRepository.save(mammaMiaMain);

        MenuCategory mammaMiaDessert = new MenuCategory(mammaMia, "Десерты", "Сладкие блюда");
        mammaMiaDessert = menuCategoryRepository.save(mammaMiaDessert);

        // Меню для Mama Mia
        menuItemRepository.save(new MenuItem(mammaMiaMain, "Пицца Маргарита", 
            "Классическая пицца с томатами, моцареллой и базиликом", new BigDecimal("450.00")));
        menuItemRepository.save(new MenuItem(mammaMiaMain, "Паста Карбонара", 
            "Паста с беконом, сливками и пармезаном", new BigDecimal("380.00")));
        menuItemRepository.save(new MenuItem(mammaMiaMain, "Лазанья", 
            "Многослойная запеченная паста с мясным соусом и сыром", new BigDecimal("420.00")));
        menuItemRepository.save(new MenuItem(mammaMiaDessert, "Тирамису", 
            "Классический итальянский десерт с кофе и маскарпоне", new BigDecimal("280.00")));

        // Ресторан 2: Суши-бар Tokyo
        Restaurant tokyo = new Restaurant(
            "Tokyo Sushi Bar",
            "пр. Мира, д. 25",
            "+7 (495) 234-56-78",
            "hello@tokyo.ru"
        );
        tokyo.setDescription("Свежие суши и роллы по традиционным японским рецептам");
        tokyo.setIsActive(true);
        tokyo = restaurantRepository.save(tokyo);

        MenuCategory tokyoRolls = new MenuCategory(tokyo, "Роллы", "Японские роллы");
        tokyoRolls = menuCategoryRepository.save(tokyoRolls);

        MenuCategory tokyoSushi = new MenuCategory(tokyo, "Суши", "Классические суши");
        tokyoSushi = menuCategoryRepository.save(tokyoSushi);

        MenuCategory tokyoSoups = new MenuCategory(tokyo, "Супы", "Японские супы");
        tokyoSoups = menuCategoryRepository.save(tokyoSoups);

        // Меню для Tokyo
        menuItemRepository.save(new MenuItem(tokyoRolls, "Ролл Филадельфия", 
            "Ролл с лососем, авокадо и сливочным сыром", new BigDecimal("320.00")));
        menuItemRepository.save(new MenuItem(tokyoRolls, "Ролл Калифорния", 
            "Ролл с крабовым мясом и авокадо", new BigDecimal("280.00")));
        menuItemRepository.save(new MenuItem(tokyoSushi, "Суши с лососем", 
            "Классические нигири с лососем", new BigDecimal("180.00")));
        menuItemRepository.save(new MenuItem(tokyoSoups, "Мисо-суп", 
            "Традиционный японский суп с пастой мисо и водорослями", new BigDecimal("150.00")));

        // Ресторан 3: Бургерная Grill Master
        Restaurant grillMaster = new Restaurant(
            "Grill Master",
            "ул. Ленина, д. 5",
            "+7 (495) 345-67-89",
            "order@grillmaster.ru"
        );
        grillMaster.setDescription("Американские бургеры и гриль с 2010 года");
        grillMaster.setIsActive(true);
        grillMaster = restaurantRepository.save(grillMaster);

        MenuCategory grillBurgers = new MenuCategory(grillMaster, "Бургеры", "Классические бургеры");
        grillBurgers = menuCategoryRepository.save(grillBurgers);

        MenuCategory grillSides = new MenuCategory(grillMaster, "Гарниры", "Гарниры и закуски");
        grillSides = menuCategoryRepository.save(grillSides);

        MenuCategory grillDrinks = new MenuCategory(grillMaster, "Напитки", "Прохладительные напитки");
        grillDrinks = menuCategoryRepository.save(grillDrinks);

        // Меню для Grill Master
        menuItemRepository.save(new MenuItem(grillBurgers, "Чизбургер", 
            "Бургер с говядиной, сыром, салатом и специальным соусом", new BigDecimal("290.00")));
        menuItemRepository.save(new MenuItem(grillBurgers, "Бургер с беконом", 
            "Бургер с говядиной, беконом, сыром и луком", new BigDecimal("350.00")));
        menuItemRepository.save(new MenuItem(grillSides, "Картофель фри", 
            "Хрустящий картофель фри с соусом", new BigDecimal("120.00")));
        menuItemRepository.save(new MenuItem(grillDrinks, "Молочный коктейль", 
            "Классический молочный коктейль (ваниль, шоколад, клубника)", new BigDecimal("180.00")));

        System.out.println("✅ Тестовые данные для ресторанов успешно созданы!");
    }
}

