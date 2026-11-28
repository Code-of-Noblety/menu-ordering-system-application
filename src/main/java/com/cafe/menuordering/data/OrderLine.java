package com.cafe.menuordering.data;

import com.cafe.menuordering.tools.PesoFormat;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class OrderLine {

    private final Product product;
    private final IntegerProperty quantity = new SimpleIntegerProperty(1);
    private String note = "";

    public OrderLine(Product product, int quantity) {
        this.product = product;
        this.quantity.set(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public void setQuantity(int newQuantity) {
        quantity.set(newQuantity);
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String newNote) {
        if (newNote == null) {
            note = "";
        } else {
            note = newNote.trim();
        }
    }

    public double getLineTotal() {
        return PesoFormat.roundMoney(product.getPrice() * getQuantity());
    }
}
