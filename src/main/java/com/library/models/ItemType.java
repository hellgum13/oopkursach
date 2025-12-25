package main.java.com.library.models;

public enum ItemType {
    BOOK("Книга"),
    MAGAZINE("Журнал"),
    DIGITAL_RESOURCE("Электронный ресурс"),
    AUDIOBOOK("Аудиокнига"),
    VIDEO("Видеоматериал"),
    ARTICLE("Статья"),
    THESIS("Диссертация");

    private final String displayName;

    ItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}