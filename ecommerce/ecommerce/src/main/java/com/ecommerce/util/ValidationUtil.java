package com.ecommerce.util;
public final class ValidationUtil {
    private ValidationUtil() {}
    public static void require(boolean ok, String message) { if (!ok) throw new IllegalArgumentException(message); }
    public static void account(String name, String email, String password) {
        require(name != null && !name.isBlank() && name.length() <= 100, "Enter a name (max 100 characters)");
        require(email != null && email.length() <= 150 && email.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"), "Invalid email");
        require(password != null && password.length() >= 8 && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72,
                "Password must be 8 to 72 bytes");
    }
}
