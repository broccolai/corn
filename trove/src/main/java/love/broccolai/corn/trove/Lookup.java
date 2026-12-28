package love.broccolai.corn.trove;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class Lookup<K, V> {

    private final Map<K, V> results = new HashMap<>();
    private Trove<K> remaining;

    Lookup(final Trove<K> keys) {
        this.remaining = keys.distinct();
    }

    public Lookup<K, V> resolve(final Function<? super Trove<K>, Map<K, V>> provider) {
        if (this.remaining.isEmpty()) {
            return this;
        }

        Map<K, V> found = provider.apply(this.remaining);

        for (K key : this.remaining) {
            V value = found.get(key);

            if (value != null) {
                this.results.put(key, value);
            }
        }

        this.remaining = this.remaining.filterNot(this.results::containsKey);

        return this;
    }

    public Map<K, V> results() {
        return Map.copyOf(this.results);
    }
}
