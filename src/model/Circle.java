package model;

import util.Messages;

public class Circle extends Shape {
    private final double radius;

    public Circle(String shapeColor, double radius) {
        super(shapeColor);
        this.radius = radius;
    }

    @Override
    public double calcArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public void draw() {
        System.out.println(Messages.get("draw.circle", radius, getColorName()));
    }

    @Override
    public String toString() {
        return Messages.get("shape.circle", getColorName(), radius, calcArea());
    }
}
