package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.data.OrderLine;
import com.cafe.menuordering.screens.ReceiptController;
import com.cafe.menuordering.tools.PesoFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.print.PrinterJob;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public final class ReceiptWindow {

    private static final int WIDTH = 40;

    private ReceiptWindow() {
    }

    public static void show(Main app, CustomerOrder order) {
        String text = format(order);

        FXMLLoader loader = ViewLoader.load("ReceiptWindow");
        Parent content = loader.getRoot();
        ReceiptController controller = loader.getController();
        controller.setText(text);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(app.getWindow());
        dialog.setTitle("Receipt");
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(app.getStylesheetUrl());
        pane.setContent(content);

        ButtonType printType = new ButtonType("Print", ButtonBar.ButtonData.LEFT);
        ButtonType doneType = new ButtonType("New order", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(printType, doneType);

        Button printButton = (Button) pane.lookupButton(printType);
        printButton.getStyleClass().add("button-outline");
        printButton.setGraphic(Icons.create("print", 16, Icons.INK));
        printButton.addEventFilter(ActionEvent.ACTION, e -> {
            e.consume();
            print(app, text);
        });

        Button doneButton = (Button) pane.lookupButton(doneType);
        doneButton.getStyleClass().add("button-dark");

        dialog.showAndWait();
    }

    private static void print(Main app, String text) {
        try {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job == null) {
                UiHelper.showInfo(app, "No printer", "No printer is available on this computer.");
                return;
            }
            if (job.showPrintDialog(app.getWindow())) {
                Text node = new Text(text);
                node.setFont(Font.font("Monospaced", 11));
                if (job.printPage(node)) {
                    job.endJob();
                }
            }
        } catch (RuntimeException ex) {
            UiHelper.showInfo(app, "Printing failed", String.valueOf(ex.getMessage()));
        }
    }

    public static String format(CustomerOrder order) {
        String divider = "-".repeat(WIDTH);
        StringBuilder text = new StringBuilder();

        DateTimeFormatter dateFormat =
                DateTimeFormatter.ofPattern("MMM d, yyyy  h:mm a", Locale.US);
        addLine(text, center("CAFE ORDER KIOSK"));
        addLine(text, center("Queue No. " + order.getTicketLabel()));
        addLine(text, center(order.getPaidTime().format(dateFormat)));
        addLine(text, center(order.getDineMode()));
        addLine(text, divider);
        addLine(text, fit("Customer: " + order.getCustomer().getName()));
        addLine(text, "Mobile: " + order.getCustomer().getMaskedMobile());
        addLine(text, divider);

        for (OrderLine line : order.getItems()) {
            String itemText = line.getQuantity() + "x " + line.getProduct().getName();
            addLine(text, row(itemText, PesoFormat.formatPlain(line.getLineTotal())));
            if (!line.getNote().isEmpty()) {
                addLine(text, "   * " + line.getNote());
            }
        }
        addLine(text, divider);

        addLine(text, row("Subtotal", PesoFormat.formatPlain(order.getSubTotal())));
        if (order.getDiscountValue() > 0) {
            String discountText = "Discount (" + order.getDiscount().getName() + ")";
            String discountAmount = PesoFormat.formatPlain(order.getDiscountValue());
            addLine(text, row(discountText, "-" + discountAmount));
        }
        addLine(text, row("VAT 12%", PesoFormat.formatPlain(order.getTaxAmount())));
        addLine(text, divider);
        addLine(text, row("TOTAL", PesoFormat.formatPlain(order.getGrandTotal())));
        String paidText = "Paid (" + order.getPayMethod() + ")";
        addLine(text, row(paidText, PesoFormat.formatPlain(order.getCashGiven())));
        addLine(text, row("Change", PesoFormat.formatPlain(order.getChangeDue())));
        addLine(text, divider);

        addLine(text, center("Thank you! Come again."));
        text.append(center("(Amounts in PHP)"));
        return text.toString();
    }

    private static void addLine(StringBuilder text, String line) {
        text.append(line).append('\n');
    }

    private static String center(String text) {
        int spaces = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(spaces) + text;
    }

    private static String row(String left, String right) {
        int spaces = WIDTH - left.length() - right.length();
        if (spaces < 1) {
            int keep = Math.max(0, WIDTH - right.length() - 2);
            left = left.substring(0, keep) + "..";
            spaces = Math.max(1, WIDTH - left.length() - right.length());
        }
        return left + " ".repeat(spaces) + right;
    }

    private static String fit(String line) {
        if (line.length() <= WIDTH) {
            return line;
        }
        return line.substring(0, WIDTH - 2) + "..";
    }
}
