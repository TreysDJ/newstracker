package spring.newstracker;

public enum SourceStatus {
    ACTIVE("active"),
    NONACTIVE("nonactive");

    private final String value;

    SourceStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
