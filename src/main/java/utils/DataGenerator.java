package utils;

import java.util.Random;
import java.util.UUID;

public class DataGenerator {

    private static final String[] FIRST_NAMES = {
            "Александр", "Мария", "Дмитрий", "Анна", "Сергей",
            "Елена", "Андрей", "Ольга", "Михаил", "Татьяна"
    };

    private static final String[] LAST_NAMES = {
            "Иванов", "Петрова", "Сидоров", "Смирнова", "Кузнецов",
            "Попова", "Васильев", "Новикова", "Морозов", "Волкова"
    };

    private static final String[] STREETS = {
            "ул. Ленина", "пр. Мира", "ул. Гагарина", "ул. Пушкина",
            "пр. Победы", "ул. Советская", "ул. Центральная"
    };

    private static final Random random = new Random();

    public static String generateUniqueLogin() {
        return "user_" + UUID.randomUUID().toString().substring(0, 10);
    }

    public static String generateUniquePassword() {
        return "pwd_" + UUID.randomUUID().toString().substring(0, 10);
    }

    public static String generateRandomFirstName() {
        return FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + "_"
                + UUID.randomUUID().toString().substring(0, 4);
    }

    public static String generateRandomLastName() {
        return LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    public static String generateRandomAddress() {
        int houseNumber = random.nextInt(100) + 1;
        return STREETS[random.nextInt(STREETS.length)] + ", д. " + houseNumber;
    }

    public static String generateRandomPhone() {
        return "+79" + String.format("%09d", random.nextInt(1000000000));
    }

    public static int generateRandomMetroStation() {
        return random.nextInt(200) + 1;
    }

    public static int generateRandomDay() {
        return random.nextInt(28) + 1;
    }
}