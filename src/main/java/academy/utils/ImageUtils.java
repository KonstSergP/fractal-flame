package academy.utils;

import static academy.render.FractalImage.Pixel;
import static java.awt.image.BufferedImage.TYPE_INT_RGB;

import academy.render.FractalImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ImageUtils {

    public static void save(FractalImage image, File output) {
        BufferedImage pngImage = new BufferedImage(image.getWidth(), image.getHeight(), TYPE_INT_RGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Pixel pixel = image.getPixel(x, y);

                int r = (int) pixel.red;
                int g = (int) pixel.green;
                int b = (int) pixel.blue;

                int color = (r << 16) | (g << 8) | b;
                pngImage.setRGB(x, y, color);
            }
        }

        try {
            ImageIO.write(pngImage, "png", output);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при попытке сохранить изображение: ", e);
        }
        log.info("Изображение успешно сохранено");
    }
}
