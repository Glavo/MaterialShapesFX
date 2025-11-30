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

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public final class AnimationDemo extends Application {

    /// A cubic polynomial mapping of the unit interval.
    private static final class Cubic extends Interpolator {
        private static final double CUBIC_ERROR_BOUND = 0.001;

        /// The x coordinate of the first control point.
        ///
        /// The line through the point (0, 0) and the first control point is tangent
        /// to the curve at the point (0, 0).
        private final double a;

        /// The y coordinate of the first control point.
        ///
        /// The line through the point (0, 0) and the first control point is tangent
        /// to the curve at the point (0, 0).
        private final double b;

        /// The x coordinate of the second control point.
        ///
        /// The line through the point (1, 1) and the second control point is tangent
        /// to the curve at the point (1, 1).
        private final double c;

        /// The y coordinate of the second control point.
        ///
        /// The line through the point (1, 1) and the second control point is tangent
        /// to the curve at the point (1, 1).
        private final double d;

        private Cubic(double a, double b, double c, double d) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
        }

        double _evaluateCubic(double a, double b, double m) {
            return 3 * a * (1 - m) * (1 - m) * m + 3 * b * (1 - m) * m * m + m * m * m;
        }

        @Override
        protected double curve(double t) {
            double start = 0.0;
            double end = 1.0;
            while (true) {
                final double midpoint = (start + end) / 2;
                final double estimate = _evaluateCubic(a, c, midpoint);
                if (Math.abs(t - estimate) < CUBIC_ERROR_BOUND) {
                    return _evaluateCubic(b, d, midpoint);
                }
                if (estimate < t) {
                    start = midpoint;
                } else {
                    end = midpoint;
                }
            }
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Cubic cubic
                    && this.a == cubic.a
                    && this.b == cubic.b
                    && this.c == cubic.c
                    && this.d == cubic.d;
        }

        @Override
        public int hashCode() {
            return Objects.hash(a, b, c, d);
        }

        @Override
        public String toString() {
            return "Cubic[a=%s, b=%s, c=%s, d=%s]".formatted(a, b, c, d);
        }
    }

    private record Offset(double dx, double dy) {
    }

    private static final class ThreePointCubic extends Interpolator {

        /// The coordinates of the first control point of the first curve.
        ///
        /// The line through the point (0, 0) and this control point is tangent to the
        /// curve at the point (0, 0).
        private final Offset a1;

        /// The coordinates of the second control point of the first curve.
        ///
        /// The line through the [#midpoint] and this control point is tangent to the
        /// curve approaching the [#midpoint].
        private final Offset b1;

        /// The coordinates of the middle shared point.
        ///
        /// The curve will go through this point. If the control points surrounding
        /// this middle point ([#b1], and [#a2]) are not colinear with this point, then
        /// the curve's derivative will have a discontinuity (a cusp) at this point.
        private final Offset midpoint;

        /// The coordinates of the first control point of the second curve.
        ///
        /// The line through the [#midpoint] and this control point is tangent to the
        /// curve approaching the [#midpoint].
        private final Offset a2;

        /// The coordinates of the second control point of the second curve.
        ///
        /// The line through the point (1, 1) and this control point is tangent to the
        /// curve at (1, 1).
        private final Offset b2;

        /// Creates two cubic curves that share a common control point.
        ///
        /// Rather than creating a new instance, consider using one of the common
        /// three-point cubic curves in [Interpolator].
        ///
        /// The arguments correspond to the control points for the two curves,
        /// including the [#midpoint], but do not include the two implied end points at
        /// (0,0) and (1,1), which are fixed.
        private ThreePointCubic(Offset a1, Offset b1, Offset midpoint, Offset a2, Offset b2) {
            this.a1 = a1;
            this.b1 = b1;
            this.midpoint = midpoint;
            this.a2 = a2;
            this.b2 = b2;
        }

        @Override
        protected double curve(double t) {
            final boolean firstCurve = t < midpoint.dx;
            final double scaleX = firstCurve ? midpoint.dx : 1.0 - midpoint.dx;
            final double scaleY = firstCurve ? midpoint.dy : 1.0 - midpoint.dy;
            final double scaledT = (t - (firstCurve ? 0.0 : midpoint.dx)) / scaleX;
            if (firstCurve) {
                return new Cubic(
                        a1.dx / scaleX,
                        a1.dy / scaleY,
                        b1.dx / scaleX,
                        b1.dy / scaleY
                ).curve(scaledT) *
                        scaleY;
            } else {
                return new Cubic(
                        (a2.dx - midpoint.dx) / scaleX,
                        (a2.dy - midpoint.dy) / scaleY,
                        (b2.dx - midpoint.dx) / scaleX,
                        (b2.dy - midpoint.dy) / scaleY
                ).curve(scaledT) *
                        scaleY +
                        midpoint.dy;
            }
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ThreePointCubic that
                    && a1.equals(that.a1)
                    && b1.equals(that.b1)
                    && midpoint.equals(that.midpoint)
                    && a2.equals(that.a2)
                    && b2.equals(that.b2);
        }

        @Override
        public int hashCode() {
            return Objects.hash(a1, b1, midpoint, a2, b2);
        }

        @Override
        public String toString() {
            return "ThreePointCubic[a1=%s, b1=%s, midpoint=%s, a2=%s, b2=%s]".formatted(a1, b1, midpoint, a2, b2);
        }
    }

    public static final Interpolator EASE_IN_OUT_CUBIC_EMPHASIZED = new ThreePointCubic(
            new Offset(0.05, 0),
            new Offset(0.133333, 0.06),
            new Offset(0.166666, 0.4),
            new Offset(0.208333, 0.82),
            new Offset(0.25, 1)
    );

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("MaterialShapesFX Demo");

        Duration duration = Duration.seconds(1);
        Interpolator interpolator = EASE_IN_OUT_CUBIC_EMPHASIZED;


        var transition = new SequentialTransition();

        Region region = new Region();
        region.setPrefSize(300, 300);
        region.setStyle("-fx-background-color: #6750a4");

        List<Shape> shapes = Stream.of(
                MaterialShape.SOFT_BURST,
                MaterialShape.COOKIE9SIDED,
                MaterialShape.PENTAGON,
                MaterialShape.PILL,
                MaterialShape.VERY_SUNNY,
                MaterialShape.CLOVER4LEFT,
                MaterialShape.OVAL
        ).map(MaterialShape::createShape).toList();

        region.setShape(shapes.get(0));
        for (int i = 0; i < shapes.size(); i++) {
            Shape from = shapes.get(i);
            Shape to = shapes.get((i + 1) % shapes.size());

            MorphTransition morph = new MorphTransition(from, to, region.shapeProperty());
            morph.setDuration(duration);
            morph.setInterpolator(interpolator);
            transition.getChildren().add(morph);
        }
        transition.setCycleCount(Animation.INDEFINITE);


        BorderPane root = new BorderPane(region);
        BorderPane.setAlignment(region, Pos.CENTER);
        BorderPane.setMargin(region, new Insets(120));
        primaryStage.setScene(new Scene(root, 500, 500));
        primaryStage.show();

        RotateTransition rotate = new RotateTransition(duration, region);
        rotate.setByAngle(180);
        rotate.setInterpolator(interpolator);
        rotate.setDuration(duration);
        rotate.setCycleCount(Animation.INDEFINITE);

        ParallelTransition parallelTransition = new ParallelTransition(
                transition,
                rotate
        );

        parallelTransition.play();
    }
}
