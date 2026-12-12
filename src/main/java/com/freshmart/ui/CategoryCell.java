package com.freshmart.ui;

import com.freshmart.model.Category;
import javafx.scene.control.ListCell;

// category list cell showing "All categories" for null
class CategoryCell extends ListCell<Category> {

    @Override
    protected void updateItem(Category item, boolean empty) {
        super.updateItem(item, empty);
        setText(empty ? null : item == null ? "All categories" : item.toString());
    }
}
