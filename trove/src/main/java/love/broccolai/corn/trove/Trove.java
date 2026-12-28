package love.broccolai.corn.trove;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Trove<T> extends List<T> {

    static <T> Trove<T> of(Collection<? extends T> collection) {
        return new ListBackedTrove<>(new ArrayList<>(collection));
    }

    static <T> Trove<T> of(Iterable<? extends T> entries) {
        List<T> result = new ArrayList<>();
        entries.forEach(result::add);

        return new ListBackedTrove<>(result);
    }

    static <T> Trove<T> of(T[] entries) {
        return new ListBackedTrove<>(List.of(entries));
    }

    static <T> Trove<T> concat(Collection<? extends T> first, Collection<? extends T> second) {
        List<T> entries = new ArrayList<>(first);
        entries.addAll(second);

        return new ListBackedTrove<>(entries);
    }

    static <T> Collector<T, ?, Trove<T>> collector() {
        return Collectors.collectingAndThen(Collectors.toCollection(ArrayList<T>::new), ListBackedTrove::new);
    }

    <R> Trove<R> map(Function<T, R> mapper);

    <R> Trove<R> mapIfPresent(Function<T, Optional<R>> mapper);

    <R> Trove<R> flatMap(Function<T, Collection<R>> mapper);

    T reduce(T identity, BinaryOperator<T> accumulator);

    <K> Map<K, T> associateBy(Function<T, K> key);

    <K> Map<K, List<T>> group(Function<T, K> grouper);

    default <V> Lookup<T, V> resolve(Function<? super Trove<T>, Map<T, V>> provider) {
        return new Lookup<T, V>(this).resolve(provider);
    }

    default Trove<T> distinct() {
        return this.distinctBy(Function.identity());
    }

    default <K> Trove<T> distinctBy(Function<T, K> key) {
        Set<K> seen = new HashSet<>();

        return this.filter(entry -> seen.add(key.apply(entry)));
    }

    Trove<T> filter(Predicate<T> predicate);

    default Trove<T> filterNot(Predicate<T> predicate) {
        return this.filter(predicate.negate());
    }

    <I> Trove<I> filterIsInstance(Class<I> type);

    default Trove<T> filterNotInstance(Class<?> type) {
        return this.filterNot(type::isInstance);
    }

    Trove<T> sorted(Comparator<? super T> comparator);

    default String joinToString(CharSequence separator, Function<T, ? extends CharSequence> transform) {
        StringJoiner result = new StringJoiner(separator);

        this.forEach(entry -> result.add(transform.apply(entry)));

        return result.toString();
    }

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

    default List<T> toList() {
        return new ArrayList<>(this);
    }

    <R, A> R collect(Collector<? super T, A, R> collector);

}
