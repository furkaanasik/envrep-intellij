/**
 * Simple test application to verify EnvFile Runner plugin functionality.
 *
 * Usage:
 * 1. Open this project in IntelliJ
 * 2. Create a Run Configuration for this class
 * 3. Enable "Enable .env file" checkbox
 * 4. Select the .env file from the test-project directory
 * 5. Add environment variables with ${} syntax, for example:
 *    - API_KEY=${API_KEY}
 *    - DATABASE_URL=${DB_HOST}:${DB_PORT}/${DB_NAME}
 *    - FULL_API_URL=${API_URL}/${API_VERSION}
 * 6. Run the application and verify the output
 */
public class TestApp {
    public static void main(String[] args) {
        System.out.println("=== EnvFile Runner Plugin Test ===\n");

        // Print all environment variables that were set
        System.out.println("Environment Variables:");
        System.out.println("----------------------");

        printEnv("API_KEY");
        printEnv("API_URL");
        printEnv("API_VERSION");
        printEnv("DATABASE_URL");
        printEnv("FULL_API_URL");
        printEnv("DB_HOST");
        printEnv("DB_PORT");
        printEnv("DB_NAME");
        printEnv("DEBUG");
        printEnv("LOG_LEVEL");
        printEnv("PORT");
        printEnv("FEATURE_NEW_UI");

        System.out.println("\n=== Test Complete ===");
    }

    private static void printEnv(String key) {
        String value = System.getenv(key);
        if (value != null) {
            System.out.println(key + " = " + value);
        } else {
            System.out.println(key + " = (not set)");
        }
    }
}
