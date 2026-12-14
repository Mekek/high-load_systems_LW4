package ifmo.poster.event.domain;

import java.math.BigDecimal;
import lombok.Getter;

@Getter
public class TicketType {
    private Long id;
    private String typeName;
    private BigDecimal price;

    public TicketType(String typeName, BigDecimal price) {
        this.id = null;
        this.typeName = normalizeName(typeName);
        this.price = validatePrice(price);
    }

    public static TicketType restore(Long id, String typeName, BigDecimal price) {
        return new TicketType(id, typeName, price);
    }

    private TicketType(Long id, String typeName, BigDecimal price) {
        this.id = id;
        this.typeName = typeName;
        this.price = price;
    }

    public void update(String typeName, BigDecimal price) {
        this.typeName = normalizeName(typeName);
        this.price = validatePrice(price);
    }

    private static String normalizeName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Название типа билета не может быть пустым");
        }
        return value.trim();
    }

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Цена билета не может быть отрицательной");
        }
        return price;
    }
}
