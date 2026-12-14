package ifmo.poster.event.domain;

import lombok.Getter;

@Getter
public class Tag {
    private Long id;
    private String name;

    public Tag(String name) {
        this.id = null;
        this.name = normalizeName(name);
    }

    public static Tag restore(Long id, String name) {
        return new Tag(id, name);
    }

    private Tag(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public void rename(String newName) {
        this.name = normalizeName(newName);
    }

    private static String normalizeName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Имя тега не может быть пустым");
        }
        return value.trim();
    }
}
