package com.cafe.menuordering.widgets;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public final class Icons {

    public static final Color INK = Color.web("#1F1F1D");
    public static final Color GREY = Color.web("#6B6B66");
    public static final Color LIGHT_GREY = Color.web("#9A9A94");
    public static final Color WHITE = Color.WHITE;
    public static final Color AMBER = Color.web("#8A5A12");
    public static final Color BLUE = Color.web("#1F5AA6");
    public static final Color VIOLET = Color.web("#4B3FB0");

    private static final Map<String, String> PATHS = new HashMap<>();

    static {
        PATHS.put("plus", "M12 5v14M5 12h14");
        PATHS.put("minus", "M5 12h14");
        PATHS.put("x", "M6 6l12 12M18 6L6 18");
        PATHS.put("cup", "M6 4h12l-1.5 16h-9zM6.5 9h11");
        PATHS.put("bag", "M5 8h14l-1 12H6zM9 8V6a3 3 0 0 1 6 0v2");
        PATHS.put("user", "M12 4a4 4 0 1 0 0 8a4 4 0 1 0 0-8zM4 21c0-4 4-6 8-6s8 2 8 6");
        PATHS.put("search", "M11 4a7 7 0 1 0 0 14a7 7 0 1 0 0-14zM20 20l-4-4");
        PATHS.put("order", "M6 3h12v18l-3-2-3 2-3-2-3 2zM9 8h6M9 12h6");
        PATHS.put("list", "M8 6h12M8 12h12M8 18h12M4 6h.01M4 12h.01M4 18h.01");
        PATHS.put("chart", "M4 20V10M10 20V4M16 20v-8M22 20H2");
        PATHS.put("logout", "M9 4H5v16h4M16 8l4 4-4 4M20 12H9");
        PATHS.put("tag", "M3 12V4h8l10 10-8 8z");
        PATHS.put("plate", "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18zM12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8z");
        PATHS.put("cake", "M4 20h16v-7H4zM6 13c0-3 2-4 6-4s6 1 6 4M12 9V5");
        PATHS.put("box", "M4 8l8-4 8 4v9l-8 4-8-4zM4 8l8 4 8-4M12 12v9");
        PATHS.put("check", "M5 12l5 5 9-10");
        PATHS.put("print", "M6 9V3h12v6M6 18H4v-7h16v7h-2M7 14h10v7H7z");
        PATHS.put("edit", "M4 20h4L19 9l-4-4L4 16z");
    }

    private Icons() {
    }

    public static Node create(String name, double size, Color color) {
        SVGPath path = new SVGPath();
        path.setContent(PATHS.getOrDefault(name, PATHS.get("list")));
        path.setFill(Color.TRANSPARENT);
        path.setStroke(color);
        path.setStrokeWidth(2);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);

        Rectangle frame = new Rectangle(24, 24);
        frame.setFill(Color.TRANSPARENT);

        Group group = new Group(frame, path);
        double scale = size / 24.0;
        group.setScaleX(scale);
        group.setScaleY(scale);

        StackPane holder = new StackPane(group);
        holder.setMinSize(size, size);
        holder.setPrefSize(size, size);
        holder.setMaxSize(size, size);
        holder.setMouseTransparent(true);
        return holder;
    }
}
