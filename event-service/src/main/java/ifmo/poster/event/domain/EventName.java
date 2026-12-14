package ifmo.poster.event.domain;

public record EventName(String value) {
    public EventName {
        if(value == null || value.isBlank()) {
            throw new IllegalArgumentException("Название события не может быть пустым");
        }
        value = value.trim();
        if(value.length() < 3 || value.length() > 150) {
            throw new IllegalArgumentException("Длина названия должна быть от 3 до 150 символов");
        }
    }
}
