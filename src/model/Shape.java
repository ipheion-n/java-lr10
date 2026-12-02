package model;

import util.Messages;

/** Абстрактна фігура: колір (зберігається як ключ, відображається локалізованою назвою) та площа. */
public abstract class Shape implements Drawable, java.io.Serializable {
    private static final long serialVersionUID = 2L;
    private final String shapeColor;     // ключ: red, blue, green, yellow, black, white

    protected Shape(String shapeColor) {
        this.shapeColor = shapeColor;
    }

    
    public String getShapeColor() {
        return shapeColor;
    }

    
    public String getColorName() {
        return Messages.get("color." + shapeColor);
    }

    
    public abstract double calcArea();
}
