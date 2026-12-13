package com.freshmart.ui;

import com.freshmart.model.StockStatus;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.Locale;
import java.util.function.Function;

// table and column builders
public final class Tables {

    private Tables() {
    }

    // table with fill-width columns and empty message
    public static <T> TableView<T> table(String emptyText) {
        TableView<T> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label(emptyText));
        return table;
    }

    // read-only column from a getter
    public static <T, V> TableColumn<T, V> column(String title, Function<T, V> value, double width) {
        TableColumn<T, V> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    // stock status column shown as a coloured badge
    public static <T> TableColumn<T, StockStatus> stockColumn(Function<T, StockStatus> value) {
        TableColumn<T, StockStatus> column = column("Status", value, 110);
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StockStatus status, boolean empty) {
                super.updateItem(status, empty);
                setGraphic(empty || status == null ? null : badge(status));
            }
        });
        return column;
    }

    // coloured badge label for a stock status
    public static Label badge(StockStatus status) {
        Label badge = new Label(status.toString());
        String style = "badge-" + status.name().toLowerCase(Locale.ROOT).replace('_', '-');
        badge.getStyleClass().addAll("badge", style);
        return badge;
    }
}
