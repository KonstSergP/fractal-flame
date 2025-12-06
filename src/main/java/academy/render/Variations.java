package academy.render;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import static academy.configuration.Config.TransformFunction;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.exp;
import static java.lang.Math.sin;
import static java.lang.Math.sqrt;

public class Variations {

    private final List<Variation> functions;


    Variations(List<TransformFunction> variations) {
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
            case "exponential" -> new Exponential();
            case "horseshoe" -> new Horseshoe();
            case "swirl" -> new Swirl();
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

    static class Exponential implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double exponent = exp(x-1);
            p.x += cos(PI * y) * exponent * weight;
            p.y += sin(PI * y) * exponent * weight;
        }
    }

    static class Horseshoe implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double coef = 1.0 / sqrt(x * x + y * y);
            p.x += (x-y) * (x+y) * coef * weight;
            p.y += 2 * x * y * coef * weight;
        }
    }

    static class Swirl implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r2 = x * x + y * y;
            p.x += (x * sin(r2) - y * cos(r2)) * weight;
            p.y += (x * cos(r2) + y * sin(r2)) * weight;
        }
    }
}
