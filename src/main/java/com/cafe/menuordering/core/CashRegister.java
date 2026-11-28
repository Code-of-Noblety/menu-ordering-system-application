package com.cafe.menuordering.core;

import com.cafe.menuordering.data.ComboDeal;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.data.DrinkProduct;
import com.cafe.menuordering.data.FoodProduct;
import com.cafe.menuordering.data.OrderLine;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.data.Category;
import com.cafe.menuordering.tools.PesoFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CashRegister {

    private static final CashRegister INSTANCE = new CashRegister();

    private final ObservableList<Product> menuItems = FXCollections.observableArrayList();

    private final ObservableList<Product> readOnlyMenuItems =
            FXCollections.unmodifiableObservableList(menuItems);
    private final List<CustomerOrder> paidOrders = new ArrayList<>();
    private int nextTicketNo = 1;
    private CustomerOrder activeOrder;

    private CashRegister() {
        loadSampleMenu();
        activeOrder = new CustomerOrder(nextTicketNo);
    }

    public static CashRegister getInstance() {
        return INSTANCE;
    }

    public ObservableList<Product> getMenuItems() {
        return readOnlyMenuItems;
    }

    public void addMenuItem(Product item) {
        menuItems.add(item);
    }

    public boolean isCodeTaken(String code) {
        for (Product item : menuItems) {
            if (item.getCode().equalsIgnoreCase(code)) {
                return true;
            }
        }
        return false;
    }

    public CustomerOrder getActiveOrder() {
        return activeOrder;
    }

    public CustomerOrder startNewOrder() {
        activeOrder = new CustomerOrder(nextTicketNo);
        return activeOrder;
    }

    public CustomerOrder takePayment(CustomerOrder order, double cashGiven, String method) {
        if (order.getItems().isEmpty()) {
            throw new IllegalStateException("The cart is empty.");
        }
        if (order.getCustomer() == null) {
            throw new IllegalStateException("Customer details are required before payment.");
        }
        if (order.getDiscount().requiresId() && order.getCustomer().getDiscountId().isEmpty()) {
            throw new IllegalStateException(
                    "An ID number is required for " + order.getDiscount().getName() + ".");
        }
        double total = order.getGrandTotal();

        if (cashGiven + 0.001 < total) {
            throw new IllegalArgumentException(
                    "Amount must be at least " + PesoFormat.format(total) + ".");
        }
        order.markPaid(method, cashGiven, LocalDateTime.now());
        paidOrders.add(order);
        nextTicketNo++;
        return order;
    }

    public List<CustomerOrder> getPaidOrders() {
        return Collections.unmodifiableList(paidOrders);
    }

    public double getRevenue() {
        double sum = 0;
        for (CustomerOrder order : paidOrders) {
            sum = sum + order.getGrandTotal();
        }
        return PesoFormat.roundMoney(sum);
    }

    public int getOrderCount() {
        return paidOrders.size();
    }

    public double getAverageSale() {
        if (paidOrders.isEmpty()) {
            return 0;
        }
        return PesoFormat.roundMoney(getRevenue() / paidOrders.size());
    }

    public Map<String, Integer> getTopSellers(int limit) {

        Map<String, Integer> piecesSold = new LinkedHashMap<>();
        for (CustomerOrder order : paidOrders) {
            for (OrderLine line : order.getItems()) {
                String name = line.getProduct().getName();
                int before = piecesSold.getOrDefault(name, 0);
                piecesSold.put(name, before + line.getQuantity());
            }
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(piecesSold.entrySet());
        sorted.sort((first, second) -> second.getValue() - first.getValue());

        Map<String, Integer> top = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(limit, sorted.size()); i++) {
            top.put(sorted.get(i).getKey(), sorted.get(i).getValue());
        }
        return top;
    }

    private void loadSampleMenu() {
        FoodProduct adobo = new FoodProduct("ML-001", "Chicken adobo", 120, Category.MEALS);
        FoodProduct sinigang = new FoodProduct("ML-002", "Beef sinigang", 150, Category.MEALS);
        FoodProduct bangus = new FoodProduct("ML-004", "Grilled bangus", 135, Category.MEALS);
        bangus.setAvailable(false);

        DrinkProduct coffee = new DrinkProduct("DR-001", "Iced coffee", 85);
        DrinkProduct shake = new DrinkProduct("DR-002", "Mango shake", 95);

        FoodProduct flan = new FoodProduct("DS-001", "Leche flan", 70, Category.DESSERTS);
        flan.setAvailable(false);

        menuItems.addAll(
                adobo, sinigang,
                new FoodProduct("ML-003", "Pork sisig", 140, Category.MEALS),
                bangus,
                new FoodProduct("ML-005", "Garlic rice bowl", 99, Category.MEALS),
                new FoodProduct("ML-006", "Fried chicken", 130, Category.MEALS),
                new FoodProduct("ML-007", "Pancit canton", 110, Category.MEALS),
                new FoodProduct("ML-008", "Lechon kawali", 160, Category.MEALS),
                coffee, shake,
                new DrinkProduct("DR-003", "Calamansi juice", 60),
                new DrinkProduct("DR-004", "Hot tea", 50),
                flan,
                new FoodProduct("DS-002", "Halo-halo", 95, Category.DESSERTS),
                new FoodProduct("DS-003", "Turon", 55, Category.DESSERTS),
                new ComboDeal("CB-001", "Combo A", 199).addPart(adobo).addPart(coffee),
                new ComboDeal("CB-002", "Combo B", 229).addPart(sinigang).addPart(shake)
        );
    }
}
