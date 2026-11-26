import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ItemCatalog {
    private record PriceKey(BigDecimal price, int id) {}

    private static final Comparator<PriceKey> BY_PRICE_AND_ID =
            Comparator.comparing(PriceKey::price).thenComparingInt(PriceKey::id);

    private final AvlTree<PriceKey, Item> byPrice = new AvlTree<>(BY_PRICE_AND_ID);
    private final Map<Integer, Item> byId = new HashMap<>();

    public int size() {
        return byPrice.size();
    }

    public Item put(Item item) {
        Item previous = byId.get(item.id());
        if (previous != null && previous.price().compareTo(item.price()) != 0) {
            byPrice.remove(keyOf(previous));
        }
        byPrice.put(keyOf(item), item);
        byId.put(item.id(), item);
        return previous;
    }

    public Item changePrice(int id, BigDecimal newPrice) {
        Item previous = byId.get(id);
        if (previous == null) {
            return null;
        }
        Item updated = new Item(id, newPrice, previous.name());
        put(updated);
        return updated;
    }

    public Item remove(int id) {
        Item removed = byId.remove(id);
        if (removed != null) {
            byPrice.remove(keyOf(removed));
        }
        return removed;
    }

    public Item cheapestAtLeast(BigDecimal minPrice) {
        return byPrice.ceiling(new PriceKey(minPrice, Integer.MIN_VALUE));
    }

    public List<Item> range(BigDecimal from, BigDecimal to) {
        // Включаем все ID для обеих граничных цен.
        return byPrice.range(new PriceKey(from, Integer.MIN_VALUE),
                new PriceKey(to, Integer.MAX_VALUE));
    }

    private PriceKey keyOf(Item item) {
        return new PriceKey(item.price(), item.id());
    }
}