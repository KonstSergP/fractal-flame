package academy.render;

import academy.configuration.Config;
import java.util.List;
import java.util.Random;
import static academy.render.FractalImage.Pixel;
import static academy.configuration.Config.*;

public class FractalRenderer {

    private final Random random;
    private final int width, height;
    private final double xMin, xMax, yMin, yMax;
    private final List<AffineParams> affineParams;


    public FractalRenderer(Config config) {
        Size size = config.size();
        width = size.width();
        height = size.height();
        xMin = (width > height) ? (double) -width / height : -1;
        xMax = (width > height) ? (double)  width / height :  1;
        yMin = (width > height) ? -1 : (double) -height / width;
        yMax = (width > height) ?  1 : (double)  height / width;
        affineParams = config.affineParams();
        random = new Random(config.seed());
    }


    public FractalImage render() {

        FractalImage image = new FractalImage(width, height);
        Pixel[][] pixels = image.getPixels();

        for (int num = 0; num < 100000; num++)
        {
            double x = random.nextDouble(xMin, xMax);
            double y = random.nextDouble(yMin, yMax);

            for (int step = -20; step < 100; step++)
            {
                AffineParams affine = affineParams.get(random.nextInt(affineParams.size()));

                double newX = affine.a()*x + affine.b()*y + affine.c();
                double newY = affine.d()*x + affine.e()*y + affine.f();
                x = newX;
                y = newY;

                if (step >= 0) {
                    double x1 = x - xMin;
                    double y1 = y - yMin;

                    int pixelX = (int) (x1 / (xMax - xMin) * width);
                    int pixelY = (int) (y1 / (yMax - yMin) * height);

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
        }

        return image;
    }
}
