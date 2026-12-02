package model;

import util.Messages;

import java.text.Collator;
import java.util.Comparator;

/** Компаратори для впорядкування фігур. */
public final class ShapeComparators {
    private ShapeComparators() {
    }

    
    public static final Comparator<Shape> BY_AREA_ASC =
            Comparator.comparingDouble(Shape::calcArea);

   
    public static Comparator<Shape> byColor() {
        return Comparator.comparing(Shape::getColorName, Collator.getInstance(Messages.locale()));
    }
}
