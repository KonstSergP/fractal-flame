package academy.render;

import academy.configuration.Config;
import java.util.List;
import java.util.Random;
import static academy.render.FractalImage.Pixel;
import static academy.configuration.Config.*;

public class FractalRenderer {

    private final Random random;
    private final int width, height, iterations;
    private final double xMin, xMax, yMin, yMax;
    private final List<AffineParams> affineParams;
    private final Variations functions;


    public FractalRenderer(Config config) {
        Size size = config.size();
        width = size.width();
        height = size.height();
        random = new Random(config.seed());
        iterations = config.iterationCount();
        affineParams = config.affineParams();
        functions = new Variations(config.functions());
        xMin = (width > height) ? (double) -width / height : -1;
        xMax = (width > height) ? (double)  width / height :  1;
        yMin = (width > height) ? -1 : (double) -height / width;
        yMax = (width > height) ?  1 : (double)  height / width;
    }


    public FractalImage render() {

        FractalImage image = new FractalImage(width, height);
        Pixel[][] pixels = image.getPixels();

        double x = random.nextDouble(xMin, xMax);
        double y = random.nextDouble(yMin, yMax);

        for (int step = -20; step < iterations; step++)
        {
            var affine = affineParams.get(random.nextInt(affineParams.size()));

            double newX = affine.a()*x + affine.b()*y + affine.c();
            double newY = affine.d()*x + affine.e()*y + affine.f();
            x = newX;
            y = newY;

            var transformed = functions.apply(x, y);
            x = transformed.getX();
            y = transformed.getY();

            if (step >= 0) {

                int pixelX = (int) ((x - xMin) / (xMax - xMin) * width);
                int pixelY = (int) ((y - yMin) / (yMax - yMin) * height);

                if (pixelX >= 0 && pixelX < width &&
                    pixelY >= 0 && pixelY < height) {

                    Pixel pixel = pixels[pixelY][pixelX];

                    if (pixel.counter == 0) {
                        pixel.r = 255;
                        pixel.g = 255;
                        pixel.b = 255;
                    } else {
                        pixel.r = (pixel.r + 255) / 2;
                        pixel.g = (pixel.g + 255) / 2;
                        pixel.b = (pixel.b + 255) / 2;
                    }
                    pixel.counter++;
                }
            }
        }

        return image;
    }
}
