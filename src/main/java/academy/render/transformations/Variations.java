package academy.render.transformations;

import static academy.configuration.Config.TransformFunction;
import static academy.render.transformations.Variation.Point;
import static academy.render.transformations.VariationFactory.createVariation;

import java.util.ArrayList;
import java.util.List;

public final class Variations {

    private final List<Variation> functions;

    public Variations(List<TransformFunction> transforms) {
        functions = new ArrayList<>(transforms.size());
        for (TransformFunction transform : transforms) {
            functions.add(createVariation(transform));
        }
    }

    public void apply(double x, double y, Point point) {
        for (Variation variation : functions) {
            variation.function().update(x, y, variation.weight(), point);
        }
    }
}
