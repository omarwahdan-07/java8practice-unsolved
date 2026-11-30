package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.annotation.Easy;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;
import common.test.tool.entity.Item;
import common.test.tool.util.CollectorImpl;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;

public class Exercise9Test extends ClassicOnlineStore {

    @Easy
    @Test
    public void simplestStringJoin() {
        List<Customer> customerList = this.mall.getCustomerList();

        Supplier<StringJoiner> supplier = () -> new StringJoiner(",");

        Collector<String, StringJoiner, String> toCsv = Collector.of(
                supplier,
                StringJoiner::add,
                StringJoiner::merge,
                StringJoiner::toString
        );

        String nameAsCsv = customerList.stream()
                .map(Customer::getName)
                .collect(toCsv);

        assertThat(nameAsCsv,
                is("Joe,Steven,Patrick,Diana,Chris,Kathy,Alice,Andrew,Martin,Amy"));
    }

    @Difficult
    @Test
    public void mapKeyedByItems() {
        List<Customer> customerList = this.mall.getCustomerList();

        Collector<Customer, Map<String, Set<String>>, Map<String, Set<String>>> toItemAsKey =
                Collector.of(
                        HashMap::new,
                        (map, customer) -> customer.getWantToBuy().forEach(item ->
                                map.computeIfAbsent(item.getName(), key -> new HashSet<>())
                                        .add(customer.getName())),
                        (map1, map2) -> {
                            map2.forEach((key, value) ->
                                    map1.merge(key, value, (set1, set2) -> {
                                        set1.addAll(set2);
                                        return set1;
                                    }));
                            return map1;
                        }
                );

        Map<String, Set<String>> itemMap =
                customerList.stream().parallel().collect(toItemAsKey);

        assertThat(itemMap.get("plane"), containsInAnyOrder("Chris"));
        assertThat(itemMap.get("onion"), containsInAnyOrder("Patrick", "Amy"));
        assertThat(itemMap.get("ice cream"), containsInAnyOrder("Patrick", "Steven"));
        assertThat(itemMap.get("earphone"), containsInAnyOrder("Steven"));
        assertThat(itemMap.get("plate"), containsInAnyOrder("Joe", "Martin"));
        assertThat(itemMap.get("fork"), containsInAnyOrder("Joe", "Martin"));
        assertThat(itemMap.get("cable"), containsInAnyOrder("Diana", "Steven"));
        assertThat(itemMap.get("desk"), containsInAnyOrder("Alice"));
    }
}