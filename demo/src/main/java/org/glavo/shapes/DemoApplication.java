/*
 * Hello Minecraft! Launcher
 * Copyright (C) 2025 huangyuhui <huanghongxun2008@126.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package org.glavo.shapes;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;

public final class DemoApplication extends Application {

    private static final double SHAPE_SIZE = 80;
    private static final Color FILL = Color.web("#6750a4");
    private static final int SHAPES_PER_ROW = 7;

    private static Pane createPane(MaterialShape shape) {
        BorderPane pane = new BorderPane();
        pane.setPrefSize(SHAPE_SIZE * 1.5, SHAPE_SIZE * 1.5);

        Shape svg = shape.createShape(SHAPE_SIZE);
        svg.setFill(FILL);
        Group center = new Group(svg);
        BorderPane.setAlignment(center, Pos.CENTER);
        pane.setCenter(center);

        Label label = new Label(shape.getDisplayName());
        BorderPane.setAlignment(label, Pos.CENTER);
        pane.setBottom(label);

        return pane;
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("MaterialShapesFX Demo");

        MaterialShape[] materialShapes = MaterialShape.values();

        GridPane gridPane = new GridPane();
        for (int i = 0; i < materialShapes.length; i++) {
            MaterialShape shape = materialShapes[i];
            int row = i / SHAPES_PER_ROW;
            int col = i % SHAPES_PER_ROW;

            gridPane.add(createPane(shape), col, row);
        }

        StackPane.setMargin(gridPane, new Insets(8));
        StackPane root = new StackPane(gridPane);
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        primaryStage.show();
    }
}
