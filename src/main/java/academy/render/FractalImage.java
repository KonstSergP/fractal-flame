package academy.render;

import lombok.Getter;

@Getter
public class FractalImage {

    private final int width;
    private final int height;
    private final Pixel[][] pixels;

    public static class Pixel {
        public double red, green, blue, normal;
        public int counter;
    }

    public FractalImage(int width, int height) {
        this.width = width;
        this.height = height;
        pixels = new Pixel[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                pixels[i][j] = new Pixel();
            }
        }
    }

    public Pixel getPixel(int x, int y) {
        return pixels[y][x];
    }
}
