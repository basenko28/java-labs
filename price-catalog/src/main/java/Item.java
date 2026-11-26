
import java.math.BigDecimal;
import java.util.Objects;

public record Item(int id, BigDecimal price, String name) {
    public Item {
        Objects.requireNonNull(price);
        Objects.requireNonNull(name);
    }
}