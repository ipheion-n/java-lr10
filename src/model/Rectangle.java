package model;

import util.Messages;

public class Rectangle extends Shape {
    private final double width;
    private final double height;

    public Rectangle(String shapeColor, double width, double height) {
        super(shapeColor);
        this.width = width;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return width * height;
    }

    @Override
    public void draw() {
        System.out.println(Messages.get("draw.rectangle", width, height, getColorName()));
    }

    @Override
    public String toString() {
        return Messages.get("shape.rectangle", getColorName(), width, height, calcArea());
    }
}
