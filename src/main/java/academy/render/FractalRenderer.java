package academy.render;

import academy.configuration.Config;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Random;
import static academy.render.FractalImage.Pixel;
import static academy.configuration.Config.*;

@RequiredArgsConstructor
public class FractalRenderer {

    private final Config config;
    private final Random random = new Random();

    List<AffineParams> affineTransformations = List.of(
        new AffineParams(0.5, 0, 0, 0, 0.5, 0),
        new AffineParams(0.5, 0, 0.5, 0, 0.5, 0),
        new AffineParams(0.5, 0, 0.25, 0, 0.5, 0.5)
    );

    double xMin = -1.77;
    double xMax = 1.77;
    double yMin = -1;
    double yMax = 1;


    public FractalImage render() {

        FractalImage image = new FractalImage(config.size().width(), config.size().height());
        Pixel[][] pixels = image.getPixels();

        for (int num = 0; num < 100000; num++)
        {
            double x = random.nextDouble(0, config.size().width());
            double y = random.nextDouble(0, config.size().height());

            for (int step = -20; step < 100; step++)
            {
                AffineParams affine = affineTransformations.get(random.nextInt(affineTransformations.size()));

                double newX = affine.a()*x + affine.b()*y + affine.c();
                double newY = affine.d()*x + affine.e()*y + affine.f();
                x = newX;
                y = newY;

                if (step >= 0) {
                    double x1 = x - xMin;
                    double y1 = y - yMin;

                    int pixelX = (int) (x1 / (xMax - xMin) * config.size().width());
                    int pixelY = (int) (y1 / (yMax - yMin) * config.size().height());

                    if (pixelX >= 0 && pixelX < config.size().width() &&
                        pixelY >= 0 && pixelY < config.size().height()) {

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
