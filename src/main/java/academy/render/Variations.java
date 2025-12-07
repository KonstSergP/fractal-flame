package academy.render;

import academy.render.transformations.Variation;
import academy.render.transformations.VariationFactory;
import java.util.ArrayList;
import java.util.List;
import static academy.configuration.Config.TransformFunction;
import static academy.render.transformations.Variation.Point;

public final class Variations {

    private final List<Variation> functions;

    public Variations(List<TransformFunction> variations) {
        functions = new ArrayList<>(variations.size());
        for (TransformFunction transformation : variations) {
            functions.add(VariationFactory.createVariation(transformation));
        }
    }

    public void apply(double x, double y, Point point) {
        for (Variation variation : functions) {
            variation.function().update(x, y, variation.weight(), point);
        }
    }


}
