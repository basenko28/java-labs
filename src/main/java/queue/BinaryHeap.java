package queue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.Function;

public class BinaryHeap<T, K> {
    private final ArrayList<T> items;
    private final HashMap<K, Integer> positions = new HashMap<>();
    private final Comparator<T> order;
    private final Function<T, K> key;

    public BinaryHeap(Comparator<T> order, Function<T, K> key) {
        this(new ArrayList<>(), order, key);
    }

    private BinaryHeap(ArrayList<T> items, Comparator<T> order, Function<T, K> key) {
        this.items = items;
        this.order = order;
        this.key = key;
    }

    public static <T, K> BinaryHeap<T, K> heapify(ArrayList<T> items,
            Comparator<T> order, Function<T, K> key) {
        BinaryHeap<T, K> heap = new BinaryHeap<>(items, order, key);
        for (int i = 0; i < items.size(); i++) {
            if (heap.positions.put(key.apply(items.get(i)), i) != null) {
                throw new IllegalArgumentException("Повторяющийся ключ");
            }
        }
        for (int i = items.size() / 2 - 1; i >= 0; i--) {
            heap.siftDown(i);
        }
        return heap;
    }

    public int size() {
        return items.size();
    }

    public T peek() {
        return items.isEmpty() ? null : items.get(0);
    }

    public void push(T item) {
        K id = key.apply(item);
        if (positions.containsKey(id)) {
            throw new IllegalArgumentException("Ключ уже занят");
        }
        positions.put(id, size());
        items.add(item);
        siftUp(size() - 1);
    }

    public T pop() {
        if (items.isEmpty()) {
            return null;
        }
        T top = peek();
        T last = items.remove(size() - 1);
        positions.remove(key.apply(top));
        if (!items.isEmpty()) {
            putAt(0, last);
            siftDown(0);
        }
        return top;
    }

    public T replaceTop(T item) {
        if (items.isEmpty()) {
            return null;
        }
        T top = peek();
        K oldKey = key.apply(top);
        K newKey = key.apply(item);
        if (!Objects.equals(oldKey, newKey) && positions.containsKey(newKey)) {
            throw new IllegalArgumentException("Ключ уже занят");
        }
        positions.remove(oldKey);
        putAt(0, item);
        siftDown(0);
        return top;
    }

    public T find(K id) {
        Integer i = positions.get(id);
        return i == null ? null : items.get(i);
    }

    public void update(T item) {
        Integer i = positions.get(key.apply(item));
        if (i == null) {
            return;
        }
        T old = items.set(i, item);
        if (order.compare(item, old) < 0) {
            siftUp(i);
        } else {
            siftDown(i);
        }
    }

    private void putAt(int i, T item) {
        items.set(i, item);
        positions.put(key.apply(item), i);
    }

    private void swap(int a, int b) {
        T first = items.get(a);
        putAt(a, items.get(b));
        putAt(b, first);
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (order.compare(items.get(i), items.get(parent)) >= 0) {
                break;
            }
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        while (i < size() / 2) {
            int child = 2 * i + 1;
            int right = child + 1;
            if (right < size() && order.compare(items.get(right), items.get(child)) < 0) {
                child = right;
            }
            if (order.compare(items.get(i), items.get(child)) <= 0) {
                break;
            }
            swap(i, child);
            i = child;
        }
    }
}
