package love.broccolai.corn.trove;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Trove<T> {

    static <T> Trove<T> of(Collection<T> collection) {
        return new ListBackedTrove<>(new ArrayList<>(collection));
    }

    <R> Trove<R> map(Function<T, R> mapper);

    <R> Trove<R> mapIfPresent(Function<T, Optional<R>> mapper);

    <R> Trove<R> flatMap(Function<T, Collection<R>> mapper);

    T reduce(T identity, BinaryOperator<T> accumulator);

    <K> Map<K, T> associateBy(Function<T, K> key);

    <K> Map<K, List<T>> group(Function<T, K> grouper);

    default Trove<T> distinct() {
        return this.distinctBy(Function.identity());
    }

    default <K> Trove<T> distinctBy(Function<T, K> key) {
        Set<K> seen = new HashSet<>();

        return this.filter(entry -> seen.add(key.apply(entry)));
    }

    Trove<T> filter(Predicate<T> predicate);

    <I> Trove<I> filterIsInstance(Class<I> type);

    T average(T identity, BinaryOperator<T> accumulator, BiFunction<T, Integer, T> divider);

    default Optional<T> first() {
        return this.first(Predicates.alwaysTrue());
    }

    Optional<T> first(Predicate<T> predicate);

    default <I> Optional<I> firstOfType(Class<I> type) {
        return this.first(type::isInstance).map(type::cast);
    }

    default Optional<T> last() {
        return this.last(Predicates.alwaysTrue());
    }

    Optional<T> last(Predicate<T> predicate);

    default <I> Optional<I> lastOfType(Class<I> type) {
        return this.last(type::isInstance).map(type::cast);
    }

    void forEach(Consumer<T> consumer);

    default List<T> toList() {
        return this.collect(Collectors.toList());
    }

    <R, A> R collect(Collector<? super T, A, R> collector);

}
