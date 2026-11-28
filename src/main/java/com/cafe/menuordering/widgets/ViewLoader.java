package com.cafe.menuordering.widgets;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;

public final class ViewLoader {

    private ViewLoader() {
    }

    public static FXMLLoader load(String name) {
        String path = "/fxml/" + name + ".fxml";
        FXMLLoader loader = new FXMLLoader(ViewLoader.class.getResource(path));
        try {
            loader.load();
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not load " + name + ".fxml", ex);
        }
        return loader;
    }
}
