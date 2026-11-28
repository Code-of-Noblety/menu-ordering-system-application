package com.cafe.menuordering.screens;

import com.cafe.menuordering.data.CustomerInfo;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.tools.InputCheck;
import java.util.function.Function;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;

public class CustomerFormController {

    @FXML private Label orderLabel;
    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private TextField mobileField;
    @FXML private TextField emailField;
    @FXML private TextField discountIdField;
    @FXML private Label nameError;
    @FXML private Label ageError;
    @FXML private Label mobileError;
    @FXML private Label emailError;
    @FXML private Label discountIdError;
    @FXML private Label discountLabel;
    @FXML private VBox discountBox;

    private final BooleanProperty formValid = new SimpleBooleanProperty(false);
    private boolean idRequired;

    @FXML
    private void initialize() {
        // block characters that can never be valid, the rest is checked after typing
        ageField.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().matches("\\d{0,3}") ? change : null));
        mobileField.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().matches("[0-9+ -]{0,16}") ? change : null));
        nameField.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().length() <= 50 ? change : null));

        watch(nameField, nameError, InputCheck::checkName);
        watch(ageField, ageError, InputCheck::checkAge);
        watch(mobileField, mobileError, InputCheck::checkMobile);
        watch(emailField, emailError, InputCheck::checkEmail);
        watch(discountIdField, discountIdError, text -> idRequired ? InputCheck.checkIdNumber(text) : null);
    }

    public void init(CustomerOrder order) {
        orderLabel.setText("Queue no. " + order.getTicketLabel() + "  ·  " + order.getDineMode());

        idRequired = order.getDiscount().requiresId();
        discountBox.setVisible(idRequired);
        discountBox.setManaged(idRequired);
        discountLabel.setText("ID number for " + order.getDiscount().getName());

        CustomerInfo saved = order.getCustomer();
        if (saved != null) {
            nameField.setText(saved.getName());
            ageField.setText(String.valueOf(saved.getAge()));
            mobileField.setText(saved.getMobile());
            emailField.setText(saved.getEmail());
            discountIdField.setText(saved.getDiscountId());
        }
        updateValid();
    }

    public BooleanProperty formValidProperty() {
        return formValid;
    }

    public CustomerInfo getInfo() {
        return CustomerInfo.of(nameField.getText(), ageField.getText(), mobileField.getText(),
                emailField.getText(), discountIdField.getText(), idRequired);
    }

    // Shows the message for one field once the user has typed in it or left it.
    private void watch(TextField field, Label errorLabel, Function<String, String> check) {
        boolean[] visited = {false};
        Runnable refresh = () -> {
            String problem = check.apply(field.getText());
            boolean show = problem != null && (visited[0] || !field.getText().isEmpty());
            errorLabel.setText(show ? problem : "");
            if (show) {
                if (!field.getStyleClass().contains("field-invalid")) {
                    field.getStyleClass().add("field-invalid");
                }
            } else {
                field.getStyleClass().remove("field-invalid");
            }
            updateValid();
        };
        field.textProperty().addListener((obs, oldText, newText) -> refresh.run());
        field.focusedProperty().addListener((obs, was, isNow) -> {
            if (!isNow) {
                visited[0] = true;
                refresh.run();
            }
        });
    }

    private void updateValid() {
        boolean ok = InputCheck.checkName(nameField.getText()) == null
                && InputCheck.checkAge(ageField.getText()) == null
                && InputCheck.checkMobile(mobileField.getText()) == null
                && InputCheck.checkEmail(emailField.getText()) == null
                && (!idRequired || InputCheck.checkIdNumber(discountIdField.getText()) == null);
        formValid.set(ok);
    }
}
