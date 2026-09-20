package oop;

//Author @dsa.java.hub
public class AbstractionDemo {

    static abstract class Shape {
        abstract double area();
    }

    static class Circle extends Shape {
        private final double radius;

        Circle(double radius) {
            this.radius = radius;
        }

        @Override
        double area() {
            return Math.PI * radius * radius;
        }
    }

    static class Rectangle extends Shape {
        private final double width;
        private final double height;

        Rectangle(double width, double height) {
            this.width = width;
            this.height = height;
        }

        @Override
        double area() {
            return width * height;
        }
    }

    public static void main(String[] args) {
        Shape[] shapes = {new Circle(5), new Rectangle(4, 6)};

        for (Shape shape : shapes) {
            // the caller only knows "Shape" and area(), never how each area is computed
            System.out.println(shape.getClass().getSimpleName() + " area: " + String.format("%.2f", shape.area()));
        }
    }
}
