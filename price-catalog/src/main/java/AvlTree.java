
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class AvlTree<K, V> {
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> left;
        Node<K, V> right;
        int height = 1;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final Comparator<? super K> comparator;
    private Node<K, V> root;
    private int size;

    public AvlTree(Comparator<? super K> comparator) {
        this.comparator = Objects.requireNonNull(comparator);
    }

    public int size() {
        return size;
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        root = put(root, key, value);
    }

    public V get(K key) {
        Objects.requireNonNull(key);
        Node<K, V> node = root;
        while (node != null) {
            int order = comparator.compare(key, node.key);
            if (order == 0) {
                return node.value;
            }
            node = order < 0 ? node.left : node.right;
        }
        return null;
    }

    public void remove(K key) {
        Objects.requireNonNull(key);
        root = remove(root, key);
    }

    public V ceiling(K key) {
        Objects.requireNonNull(key);
        Node<K, V> node = root;
        Node<K, V> best = null;
        while (node != null) {
            int order = comparator.compare(node.key, key);
            if (order < 0) {
                node = node.right;
            } else if (order == 0) {
                return node.value;
            } else {
                best = node;
                node = node.left;
            }
        }
        return best == null ? null : best.value;
    }

    public List<V> range(K from, K to) {
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        List<V> result = new ArrayList<>();
        if (comparator.compare(from, to) <= 0) {
            collect(root, from, to, result);
        }
        return result;
    }

    private Node<K, V> put(Node<K, V> node, K key, V value) {
        if (node == null) {
            size++;
            return new Node<>(key, value);
        }

        int order = comparator.compare(key, node.key);
        if (order < 0) {
            node.left = put(node.left, key, value);
        } else if (order > 0) {
            node.right = put(node.right, key, value);
        } else {
            node.value = value;
            return node;
        }
        return balance(node);
    }

    private Node<K, V> remove(Node<K, V> node, K key) {
        if (node == null) {
            return null;
        }

        int order = comparator.compare(key, node.key);
        if (order < 0) {
            node.left = remove(node.left, key);
        } else if (order > 0) {
            node.right = remove(node.right, key);
        } else {
            size--;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }

            // Берём следующий по порядку ключ из правого поддерева.
            Node<K, V> next = node.right;
            while (next.left != null) {
                next = next.left;
            }
            node.key = next.key;
            node.value = next.value;
            node.right = removeMin(node.right);
        }
        return balance(node);
    }

    private Node<K, V> removeMin(Node<K, V> node) {
        // Размер уже уменьшен в remove.
        if (node.left == null) {
            return node.right;
        }
        node.left = removeMin(node.left);
        return balance(node);
    }

    private void collect(Node<K, V> node, K from, K to, List<V> result) {
        if (node == null) {
            return;
        }
        int lower = comparator.compare(node.key, from);
        int upper = comparator.compare(node.key, to);
        if (lower > 0) {
            collect(node.left, from, to, result);
        }
        if (lower >= 0 && upper <= 0) {
            result.add(node.value);
        }
        if (upper < 0) {
            collect(node.right, from, to, result);
        }
    }

    private int height(Node<K, V> node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node<K, V> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Node<K, V> node) {
        return height(node.left) - height(node.right);
    }

    private Node<K, V> balance(Node<K, V> node) {
        updateHeight(node);
        int factor = balanceFactor(node);
        if (factor > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (factor < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node<K, V> rotateLeft(Node<K, V> node) {
        Node<K, V> newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    private Node<K, V> rotateRight(Node<K, V> node) {
        Node<K, V> newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }
}