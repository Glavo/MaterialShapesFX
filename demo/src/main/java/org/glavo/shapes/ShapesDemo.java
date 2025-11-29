/*
 * Copyright 2025 Glavo
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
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

public final class ShapesDemo extends Application {

    private static final Color FILL = Color.web("#6750a4");
    private static final double SHAPE_SIZE = 80;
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
