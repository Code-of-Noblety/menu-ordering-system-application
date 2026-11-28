package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.core.CashRegister;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.tools.PesoFormat;
import com.cafe.menuordering.widgets.UiHelper;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DailySalesController {

    @FXML private SidebarController sidebarController;
    @FXML private Label todayLabel;
    @FXML private Label revenueLabel;
    @FXML private Label orderCountLabel;
    @FXML private Label averageLabel;
    @FXML private VBox bestSellerBox;
    @FXML private TableView<CustomerOrder> ordersTable;
    @FXML private TableColumn<CustomerOrder, String> ticketCol;
    @FXML private TableColumn<CustomerOrder, String> customerCol;
    @FXML private TableColumn<CustomerOrder, String> timeCol;
    @FXML private TableColumn<CustomerOrder, String> itemsCol;
    @FXML private TableColumn<CustomerOrder, String> paymentCol;
    @FXML private TableColumn<CustomerOrder, String> totalCol;

    private final CashRegister register = Main.instance().getCashRegister();

    @FXML
    private void initialize() {
        sidebarController.highlightTab("Sales");

        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.US);
        todayLabel.setText(LocalDate.now().format(dateFormat));
        revenueLabel.setText(PesoFormat.format(register.getRevenue()));
        orderCountLabel.setText(String.valueOf(register.getOrderCount()));
        averageLabel.setText(PesoFormat.format(register.getAverageSale()));

        showBestSellers();
        showTransactions();
    }

    private void showBestSellers() {
        Map<String, Integer> top = register.getTopSellers(5);
        if (top.isEmpty()) {
            bestSellerBox.getChildren().add(UiHelper.label("No sales yet today.", "subtext"));
            return;
        }

        int biggest = top.values().iterator().next();

        for (Map.Entry<String, Integer> entry : top.entrySet()) {
            ProgressBar bar = new ProgressBar(entry.getValue() / (double) biggest);
            bar.setMaxWidth(Double.MAX_VALUE);

            HBox textRow = new HBox(
                    UiHelper.label(entry.getKey(), "bold-text"),
                    UiHelper.spacer(),
                    UiHelper.label(entry.getValue() + " sold", "subtext"));
            bestSellerBox.getChildren().add(new VBox(8, textRow, bar));
        }
    }

    private void showTransactions() {
        ordersTable.setPlaceholder(UiHelper.label("No completed orders yet.", "subtext"));

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
        fillColumn(ticketCol, order -> "#" + order.getTicketLabel());
        fillColumn(customerCol, order -> order.getCustomer().getName());
        fillColumn(timeCol, order -> order.getPaidTime().format(timeFormat));
        fillColumn(itemsCol, order -> String.valueOf(order.getUnitCount()));
        fillColumn(paymentCol, CustomerOrder::getPayMethod);
        fillColumn(totalCol, order -> PesoFormat.format(order.getGrandTotal()));

        List<CustomerOrder> newestFirst = new ArrayList<>(register.getPaidOrders());
        Collections.reverse(newestFirst);
        ordersTable.setItems(FXCollections.observableArrayList(newestFirst));
    }

    private void fillColumn(TableColumn<CustomerOrder, String> column,
                            Function<CustomerOrder, String> textForOrder) {
        column.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(textForOrder.apply(cell.getValue())));
    }
}
