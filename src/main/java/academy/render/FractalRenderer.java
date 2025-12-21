package academy.render;

import static academy.configuration.Config.AffineParams;
import static academy.configuration.Config.Size;
import static academy.render.FractalImage.Pixel;
import static academy.render.transformations.Variation.Point;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.log10;
import static java.lang.Math.pow;
import static java.lang.Math.sin;

import academy.configuration.Config;
import academy.render.transformations.AffineTransform;
import academy.render.transformations.Variations;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FractalRenderer {

    private final int width, height, threads, symmetry;
    private final long iterations;
    private final double xMin, xMax, yMin, yMax;
    private final List<AffineTransform> affineParams;
    private final Variations functions;
    private final boolean enableGamma;
    private final double gamma;

    private static final int NON_DRAWING_ITERATIONS = 20;

    public FractalRenderer(Config config) {
        Size size = config.getSize();
        width = size.getWidth();
        height = size.getHeight();
        threads = config.getThreads();
        iterations = config.getIterations();
        symmetry = config.getSymmetry();
        functions = new Variations(config.getFunctions());
        xMin = (width > height) ? (double) -width / height : -1;
        xMax = (width > height) ? (double) width / height : 1;
        yMin = (width > height) ? -1 : (double) -height / width;
        yMax = (width > height) ? 1 : (double) height / width;
        affineParams = setupAffineTransforms(config.getAffineParams(), config.getSeed());
        enableGamma = config.getEnableGammaCorrection();
        gamma = config.getGamma();
    }

    private List<AffineTransform> setupAffineTransforms(List<AffineParams> affineParams, long seed) {
        Random random = new Random(seed);
        List<AffineTransform> affineTransforms = new ArrayList<>();

        for (AffineParams p : affineParams) {
            double r = random.nextDouble(0, 255);
            double g = random.nextDouble(0, 255);
            double b = random.nextDouble(0, 255);
            affineTransforms.add(new AffineTransform(p.a(), p.b(), p.c(), p.d(), p.e(), p.f(), r, g, b));
        }
        return affineTransforms;
    }

    public FractalImage render() {

        List<Callable<FractalImage>> tasks = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            tasks.add(() -> {
                FractalImage localImage = new FractalImage(width, height);
                draw(localImage, iterations / threads);
                return localImage;
            });
        }

        FractalImage image = new FractalImage(width, height);

        try (ExecutorService executorService = Executors.newFixedThreadPool(threads)) {
            List<Future<FractalImage>> futures = executorService.invokeAll(tasks);

            for (Future<FractalImage> future : futures) {
                merge(image, future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Рендеринг был прерван: ", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            throw new RuntimeException("Ошибка рендеринга: ", cause);
        }

        if (enableGamma) {
            log.info("Применение гамма-коррекции");
            gammaLog(image);
        }

        return image;
    }

    void draw(FractalImage image, long iterations) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        double x = random.nextDouble(xMin, xMax);
        double y = random.nextDouble(yMin, yMax);
        double cosTheta = cos(2 * PI / symmetry);
        double sinTheta = sin(2 * PI / symmetry);
        Point transformed = new Point();

        for (long step = -NON_DRAWING_ITERATIONS; step < iterations; step++) {
            var affine = affineParams.get(random.nextInt(affineParams.size()));

            double newX = affine.a() * x + affine.b() * y + affine.c();
            double newY = affine.d() * x + affine.e() * y + affine.f();
            x = newX;
            y = newY;

            transformed.x = 0;
            transformed.y = 0;
            functions.apply(x, y, transformed);
            x = transformed.x;
            y = transformed.y;

            if (step < 0) continue;

            double rotX = x;
            double rotY = y;

            for (int i = 0; i < symmetry; i++) {
                int pixelX = (int) ((rotX - xMin) / (xMax - xMin) * width);
                int pixelY = (int) ((rotY - yMin) / (yMax - yMin) * height);
                double newRotX = rotX * cosTheta - rotY * sinTheta;
                double newRotY = rotX * sinTheta + rotY * cosTheta;
                rotX = newRotX;
                rotY = newRotY;
                if (pixelX < 0 || pixelX >= width || pixelY < 0 || pixelY >= height) continue;

                Pixel pixel = image.getPixel(pixelX, pixelY);

                if (pixel.counter == 0) {
                    pixel.r = affine.red();
                    pixel.g = affine.green();
                    pixel.b = affine.blue();
                } else {
                    pixel.r = (pixel.r * pixel.counter + affine.red()) / (pixel.counter + 1);
                    pixel.g = (pixel.g * pixel.counter + affine.green()) / (pixel.counter + 1);
                    pixel.b = (pixel.b * pixel.counter + affine.blue()) / (pixel.counter + 1);
                }
                pixel.counter++;
            }
        }
    }

    private void gammaLog(FractalImage image) {
        double max = 0.0;

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                Pixel pixel = image.getPixel(col, row);
                if (pixel.counter != 0) {
                    pixel.normal = log10(pixel.counter);
                    if (pixel.normal > max) max = pixel.normal;
                }
            }
        }

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                Pixel pixel = image.getPixel(col, row);
                pixel.normal /= max;
                pixel.r = pixel.r * pow(pixel.normal, 1.0 / gamma);
                pixel.g = pixel.g * pow(pixel.normal, 1.0 / gamma);
                pixel.b = pixel.b * pow(pixel.normal, 1.0 / gamma);
            }
        }
    }

    private void merge(FractalImage target, FractalImage source) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p1 = target.getPixel(x, y);
                Pixel p2 = source.getPixel(x, y);

                if (p2.counter == 0) continue;

                if (p1.counter == 0) {
                    p1.r = p2.r;
                    p1.g = p2.g;
                    p1.b = p2.b;
                } else {
                    p1.r = (p1.r * p1.counter + p2.r * p2.counter) / (p1.counter + p2.counter);
                    p1.g = (p1.g * p1.counter + p2.g * p2.counter) / (p1.counter + p2.counter);
                    p1.b = (p1.b * p1.counter + p2.b * p2.counter) / (p1.counter + p2.counter);
                }
                p1.counter += p2.counter;
            }
        }
    }
}
