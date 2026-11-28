package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.CustomerOrder;
import java.util.Optional;

public final class CheckoutFlow {

    private CheckoutFlow() {
    }

    public static void run(Main app, Runnable afterReceipt) {
        CustomerOrder order = app.getCashRegister().getActiveOrder();
        if (order.getItems().isEmpty()) {
            UiHelper.showInfo(app, "The order is empty", "Add at least one item before paying.");
            return;
        }

        if (!CustomerDialog.show(app, order)) {
            return;
        }

        Optional<CustomerOrder> paid = PaymentDialog.show(app, order);
        if (paid.isPresent()) {
            ReceiptWindow.show(app, paid.get());
            app.getCashRegister().startNewOrder();
            afterReceipt.run();
        }
    }
}
