package academy.render.transformations;

import lombok.Getter;

public record Variation(double weight, Transformation function) {

    @Getter
    public static class Point {
        public double x, y;
    }

    public interface Transformation {
        void update(double x, double y, double weight, Point p);
    }
}
