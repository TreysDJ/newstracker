package spring.newstracker;

public enum UserStatus {
    ADMIN("admin"),
    USER("user");

    private final String value;

    UserStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
