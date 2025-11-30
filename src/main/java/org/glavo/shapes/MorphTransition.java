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

import javafx.animation.Transition;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ObjectPropertyBase;
import javafx.beans.value.WritableValue;
import javafx.scene.shape.Path;
import javafx.scene.shape.Shape;
import javafx.util.Duration;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

// TODO: Currently in an experimental stage. The API will need to be redesigned in the future.
public class MorphTransition extends Transition {

    private static final MethodHandle NEW_SHAPE_EVALUATOR;
    private static final MethodHandle SHAPE_EVALUATOR_EVALUATE;
    private static final MethodHandle TO_SHAPE;
    private static final MethodHandle TO_IMPL_SHAPE;

    static {
        try {
            Class<?> shapeEvaluatorClass = Class.forName("com.sun.javafx.sg.prism.ShapeEvaluator");
            Class<?> implShapeClass = Class.forName("com.sun.javafx.geom.Shape");
            Class<?> shapeHelperClass = Class.forName("com.sun.javafx.scene.shape.ShapeHelper");

            MethodHandles.Lookup lookupInShapeEvaluator = MethodHandles.privateLookupIn(shapeEvaluatorClass, MethodHandles.lookup());
            NEW_SHAPE_EVALUATOR = lookupInShapeEvaluator
                    .findConstructor(shapeEvaluatorClass, MethodType.methodType(void.class))
                    .asType(MethodType.methodType(Object.class));
            SHAPE_EVALUATOR_EVALUATE = lookupInShapeEvaluator
                    .findVirtual(shapeEvaluatorClass, "evaluate", MethodType.methodType(implShapeClass, implShapeClass, implShapeClass, float.class))
                    .asType(MethodType.methodType(Object.class, Object.class, Object.class, Object.class, float.class));

            TO_SHAPE = MethodHandles.privateLookupIn(Shape.class, MethodHandles.lookup())
                    .findStatic(Shape.class, "createFromGeomShape", MethodType.methodType(Path.class, implShapeClass))
                    .asType(MethodType.methodType(Path.class, Object.class));
            TO_IMPL_SHAPE = MethodHandles.privateLookupIn(shapeHelperClass, MethodHandles.lookup())
                    .findStatic(shapeHelperClass, "configShape", MethodType.methodType(implShapeClass, Shape.class))
                    .asType(MethodType.methodType(Object.class, Shape.class));

        } catch (Throwable e) {
            throw new ExceptionInInitializerError(e); // TODO
        }
    }

    private final Shape fromShape;
    private final Shape toShape;
    private final Object fromShapeImpl;
    private final Object toShapeImpl;
    private final WritableValue<? super Shape> targetValue;

    private final Object shapeEvaluator;

    {
        try {
            shapeEvaluator = NEW_SHAPE_EVALUATOR.invokeExact();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public MorphTransition(Shape fromShape, Shape toShape, WritableValue<? super Shape> targetValue) {
        try {
            this.fromShape = fromShape;
            this.toShape = toShape;
            this.fromShapeImpl = TO_IMPL_SHAPE.invokeExact(fromShape);
            this.toShapeImpl = TO_IMPL_SHAPE.invokeExact(toShape);
            this.targetValue = targetValue;
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void interpolate(double frac) {
        try {
            Object result = SHAPE_EVALUATOR_EVALUATE.invokeExact(shapeEvaluator, fromShapeImpl, toShapeImpl, (float) frac);
            targetValue.setValue((Path) TO_SHAPE.invokeExact(result));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    private static final Duration DEFAULT_DURATION = Duration.millis(400);

    private ObjectProperty<Duration> duration;

    public final void setDuration(Duration value) {
        if ((duration != null) || (!DEFAULT_DURATION.equals(value))) {
            durationProperty().set(value);
        }
    }

    public final Duration getDuration() {
        return (duration == null) ? DEFAULT_DURATION : duration.get();
    }

    public final ObjectProperty<Duration> durationProperty() {
        if (duration == null) {
            duration = new ObjectPropertyBase<>(DEFAULT_DURATION) {

                @Override
                public void invalidated() {
                    try {
                        setCycleDuration(getDuration());
                    } catch (IllegalArgumentException e) {
                        if (isBound()) {
                            unbind();
                        }
                        set(getCycleDuration());
                        throw e;
                    }
                }

                @Override
                public Object getBean() {
                    return MorphTransition.this;
                }

                @Override
                public String getName() {
                    return "duration";
                }
            };
        }
        return duration;
    }
}
