package academy.render;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import static academy.configuration.Config.TransformFunction;
import static java.lang.Math.PI;
import static java.lang.Math.atan;
import static java.lang.Math.cos;
import static java.lang.Math.exp;
import static java.lang.Math.sin;
import static java.lang.Math.sqrt;
import static java.lang.Math.tan;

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
            case "horseshoe" -> new Horseshoe();
            case "swirl" -> new Swirl();
            case "polar" -> new Polar();
            case "handkerchief" -> new Handkerchief();
            case "heart" -> new Heart();
            case "disk" -> new Disk();
            case "spiral" -> new Spiral();
            case "hyperbolic"  -> new Hyperbolic();
            case "diamond" -> new Diamond();
            case "ex" -> new Ex();
            case "eyefish" -> new Eyefish();
            case "tangent" ->  new Tangent();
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

    static class Polar implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += (theta / PI) * weight;
            p.y += (r - 1) * weight;
        }
    }

    static class Handkerchief implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += r * sin(theta + r) * weight;
            p.y += r * cos(theta - r) * weight;
        }
    }

    static class Heart implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += r *  sin(theta * r) * weight;
            p.y += r * -cos(theta * r) * weight;
        }
    }

    static class Disk implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += (theta / PI) * sin(PI * r) * weight;
            p.y += (theta / PI) * cos(PI * r) * weight;
        }
    }

    static class Spiral implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += (1 / r) * (cos(theta) + sin(r)) * weight;
            p.y += (1 / r) * (sin(theta) - cos(r)) * weight;
        }
    }

    static class Hyperbolic implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += (sin(theta) / r) * weight;
            p.y += r * cos(theta) * weight;
        }
    }

    static class Diamond implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            p.x += sin(theta) * cos(r) * weight;
            p.y += cos(theta) * sin(r) * weight;
        }
    }

    static class Ex implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double r = sqrt(x*x + y*y);
            double theta = atan(x/y);
            double p0 = sin(theta + r);
            double p1 = cos(theta - r);
            p.x += r * (p0*p0*p0 + p1*p1*p1) * weight;
            p.y += r * (p0*p0*p0 - p1*p1*p1) * weight;
        }
    }

    static class Eyefish implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            double coef = 2 / (sqrt(x*x + y*y)+1);
            p.x += coef * x * weight;
            p.y += coef * y * weight;
        }
    }

    static class Tangent implements Transformation {
        @Override
        public void update(double x, double y, double weight, Point p) {
            p.x += (sin(x) / cos(y)) * weight;
            p.y += tan(y) * weight;
        }
    }
}
