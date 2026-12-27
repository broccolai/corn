package love.broccolai.corn.trove;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.RandomAccess;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import org.jspecify.annotations.NullMarked;

@NullMarked
final class ListBackedTrove<T> extends AbstractList<T> implements Trove<T>, RandomAccess {

    private final List<T> source;

    ListBackedTrove(final List<T> source) {
        this.source = source;
    }

    @Override
    public T get(final int index) {
        return this.source.get(index);
    }

    @Override
    public int size() {
        return this.source.size();
    }

    @Override
    public <R> Trove<R> map(final Function<T, R> mapper) {
        List<R> result = new ArrayList<>();

        for (T entry : this.source) {
            result.add(mapper.apply(entry));
        }

        return new ListBackedTrove<>(result);
    }

    @Override
    public <R> Trove<R> mapIfPresent(final Function<T, Optional<R>> mapper) {
        List<R> result = new ArrayList<>();

        for (T entry : this.source) {
            mapper.apply(entry).ifPresent(result::add);
        }

        return new ListBackedTrove<>(result);
    }

    @Override
    public <R> Trove<R> flatMap(final Function<T, Collection<R>> mapper) {
        List<R> result = new ArrayList<>();

        for (T entry : this.source) {
            result.addAll(mapper.apply(entry));
        }

        return new ListBackedTrove<>(result);
    }

    @Override
    public T reduce(final T identity, final BinaryOperator<T> accumulator) {
        T result = identity;

        for (T entry : this.source) {
            result = accumulator.apply(result, entry);
        }

        return result;
    }

    @Override
    public <K> Map<K, T> associateBy(final Function<T, K> key) {
        Map<K, T> entries = new LinkedHashMap<>();

        for (T entry : this.source) {
            entries.put(key.apply(entry), entry);
        }

        return entries;
    }

    @Override
    public <K> Map<K, List<T>> group(final Function<T, K> grouper) {
        Map<K, List<T>> groups = new LinkedHashMap<>();

        for (T entry : this.source) {
            groups.computeIfAbsent(grouper.apply(entry), _ -> new ArrayList<>()).add(entry);
        }

        return groups;
    }

    @Override
    public Trove<T> filter(final Predicate<T> predicate) {
        List<T> result = new ArrayList<>();

        for (T entry : this.source) {
            if (!predicate.test(entry)) {
                continue;
            }

            result.add(entry);
        }

        return new ListBackedTrove<>(result);
    }

    @Override
    public <I> Trove<I> filterIsInstance(final Class<I> type) {
        List<I> result = new ArrayList<>();

        for (T entry : this.source) {
            if (!type.isInstance(entry)) {
                continue;
            }

            result.add(type.cast(entry));
        }

        return new ListBackedTrove<>(result);
    }

    @Override
    public Trove<T> sorted(final Comparator<? super T> comparator) {
        List<T> result = new ArrayList<>(this.source);
        result.sort(comparator);

        return new ListBackedTrove<>(result);
    }

    @Override
    public T average(
        final T identity,
        final BinaryOperator<T> accumulator,
        final BiFunction<T, Integer, T> divider
    ) {
        T sum = this.reduce(identity, accumulator);

        return divider.apply(sum, this.source.size());
    }

    @Override
    public Optional<T> first(final Predicate<T> predicate) {
        for (T entry : this.source) {
            if (!predicate.test(entry)) {
                continue;
            }

            return Optional.of(entry);
        }

        return Optional.empty();
    }

    @Override
    public Optional<T> last(final Predicate<T> predicate) {
        for (int index = this.source.size() - 1; index >= 0; index--) {
            T entry = this.source.get(index);

            if (!predicate.test(entry)) {
                continue;
            }

            return Optional.of(entry);
        }

        return Optional.empty();
    }

    @Override
    public <R, A> R collect(final Collector<? super T, A, R> collector) {
        A container = collector.supplier().get();

        for (T entry : this.source) {
            collector.accumulator().accept(container, entry);
        }

        return collector.finisher().apply(container);
    }
}
