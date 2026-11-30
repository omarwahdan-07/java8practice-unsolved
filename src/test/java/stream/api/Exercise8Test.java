package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;
import common.test.tool.entity.Item;
import common.test.tool.entity.Shop;

import java.util.Comparator;

import org.junit.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.*;

public class Exercise8Test extends ClassicOnlineStore {

    @Difficult
    @Test
    public void itemsNotOnSale() {
        Stream<Customer> customerStream = this.mall.getCustomerList().stream();
        Stream<Shop> shopStream = this.mall.getShopList().stream();

        List<String> itemListOnSale = shopStream
                .flatMap(shop -> shop.getItemList().stream())
                .map(Item::getName)
                .distinct()
                .collect(Collectors.toList());

        Set<String> itemSetNotOnSale = customerStream
                .flatMap(customer -> customer.getWantToBuy().stream())
                .map(Item::getName)
                .distinct()
                .filter(itemName -> !itemListOnSale.contains(itemName))
                .collect(Collectors.toSet());

        assertThat(itemSetNotOnSale, hasSize(3));
        assertThat(itemSetNotOnSale, hasItems("bag", "pants", "coat"));
    }

    @Difficult
    @Test
    public void havingEnoughMoney() {
        Stream<Customer> customerStream = this.mall.getCustomerList().stream();
        Stream<Shop> shopStream = this.mall.getShopList().stream();

        List<Item> itemsOnSale = shopStream
                .flatMap(shop -> shop.getItemList().stream())
                .collect(Collectors.toList());

        List<String> customerNameList = customerStream
                .filter(customer -> {
                    long totalCost = customer.getWantToBuy().stream()
                            .mapToLong(wantedItem -> itemsOnSale.stream()
                                    .filter(item -> item.getName().equals(wantedItem.getName()))
                                    .mapToLong(Item::getPrice)
                                    .min()
                                    .orElse(0L))
                            .sum();

                    return totalCost <= customer.getBudget();
                })
                .map(Customer::getName)
                .collect(Collectors.toList());

        assertThat(customerNameList, hasSize(7));
        assertThat(customerNameList,
                hasItems("Joe", "Patrick", "Chris", "Kathy", "Alice", "Andrew", "Amy"));
    }
}