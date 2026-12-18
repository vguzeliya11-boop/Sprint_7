package utils;

import io.restassured.response.Response;

import java.util.function.Supplier;

public class RetryHelper {

    private static final int MAX_ATTEMPTS = 3;
    private static final long WAIT_MS = 3000;

    public static Response executeWithRetry(Supplier<Response> action) {
        Response response = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            response = action.get();
            int code = response.statusCode();
            if (code != 504 && code != 503 && code != 502) {
                return response;
            }
            System.out.println("Попытка " + attempt + " вернула " + code + ", ждём и повторяем...");
            try {
                Thread.sleep(WAIT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return response;
    }
}