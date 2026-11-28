package com.cafe.menuordering.data;

import com.cafe.menuordering.tools.PesoFormat;
import java.time.LocalDateTime;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CustomerOrder {

    public static final double TAX_RATE = 0.12;

    private final int ticketNo;
    private final ObservableList<OrderLine> items = FXCollections.observableArrayList();
    private DiscountRule discountRule = new NoDiscount();
    private String dineMode = "Dine in";
    private CustomerInfo customer;

    private boolean paid;
    private String payMethod = "";
    private double cashGiven;
    private double changeDue;
    private LocalDateTime paidTime;

    public CustomerOrder(int ticketNo) {
        this.ticketNo = ticketNo;
    }

    public OrderLine addLine(Product product) {
        if (!product.isAvailable()) {
            throw new IllegalStateException(product.getName() + " is out of stock.");
        }
        for (OrderLine line : items) {
            if (line.getProduct() == product && line.getNote().isEmpty()) {
                line.setQuantity(line.getQuantity() + 1);
                return line;
            }
        }
        OrderLine newLine = new OrderLine(product, 1);
        items.add(newLine);
        return newLine;
    }

    public void dropLine(OrderLine line) {
        items.remove(line);
    }

    public void clearLines() {
        items.clear();
    }

    public ObservableList<OrderLine> getItems() {
        return FXCollections.unmodifiableObservableList(items);
    }

    public int getUnitCount() {
        int count = 0;
        for (OrderLine line : items) {
            count = count + line.getQuantity();
        }
        return count;
    }

    public double getSubTotal() {
        double total = 0;
        for (OrderLine line : items) {
            total = total + line.getLineTotal();
        }
        return PesoFormat.roundMoney(total);
    }

    public double getDiscountValue() {
        double subTotal = getSubTotal();
        double discount = discountRule.getDiscount(subTotal);
        return PesoFormat.roundMoney(Math.min(subTotal, discount));
    }

    public double getTaxAmount() {
        double afterDiscount = getSubTotal() - getDiscountValue();
        return PesoFormat.roundMoney(afterDiscount * TAX_RATE);
    }

    public double getGrandTotal() {
        double afterDiscount = getSubTotal() - getDiscountValue();
        return PesoFormat.roundMoney(afterDiscount + getTaxAmount());
    }

    public DiscountRule getDiscount() {
        return discountRule;
    }

    public void setDiscount(DiscountRule rule) {
        if (rule == null) {
            discountRule = new NoDiscount();
        } else {
            discountRule = rule;
        }
    }

    public String getDineMode() {
        return dineMode;
    }

    public void setDineMode(String newMode) {
        dineMode = newMode;
    }

    public CustomerInfo getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerInfo customer) {
        this.customer = customer;
    }

    public int getTicketNo() {
        return ticketNo;
    }

    public String getTicketLabel() {
        return String.format("%04d", ticketNo);
    }

    public void markPaid(String method, double cashGiven, LocalDateTime when) {
        this.payMethod = method;
        this.cashGiven = cashGiven;
        this.changeDue = PesoFormat.roundMoney(cashGiven - getGrandTotal());
        this.paidTime = when;
        this.paid = true;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public double getCashGiven() {
        return cashGiven;
    }

    public double getChangeDue() {
        return changeDue;
    }

    public LocalDateTime getPaidTime() {
        return paidTime;
    }
}
