package academy.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.Getter;
import static academy.configuration.Config.TransformFunction;
import static java.lang.Math.sin;

public class Variations {

    private final Random random;
    private final List<Variation> functions;


    Variations(long seed, List<TransformFunction> variations) {
        random = new Random(seed);
        functions = new ArrayList<>(variations.size());
        for (TransformFunction transformation : variations) {
            functions.add(new Variation(transformation.weight(), mapNameToFunc(transformation.name())));
        }
    }

    public Point apply(double x, double y) {
        Point point = new Point();
        for (Variation variation : functions) {
            variation.function.update(x, y, variation.weight, point);
        }
        return point;
    }

    private Transformation mapNameToFunc(String name) {
        return switch (name) {
            case "linear" -> new Linear();
            case "sinusoidal" -> new Sinusoidal();
            case "spherical" -> new Spherical();
            default -> throw new IllegalArgumentException("Unexpected function: " + name);
        };
    }

    @Getter
    public static class Point {double x, y;}
    record Variation(double weight, Transformation function) {}

    interface Transformation {
        void update(double x, double y, double weight, Point p);
    }

    static class Linear implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            p.x += x * weight;
            p.y += y * weight;
        }
    }

    static class Sinusoidal implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            p.x += sin(x) * weight;
            p.y += sin(y) * weight;
        }
    }

    static class Spherical implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = 1.0 / (x * x + y * y);
            p.x += x * r * weight;
            p.y += y * r * weight;
        }
    }
}
