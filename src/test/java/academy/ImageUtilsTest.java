package academy;

import static academy.render.FractalImage.Pixel;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import academy.render.FractalImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import academy.utils.ImageUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImageUtilsTest {

    @Test
    void testSaveImage(@TempDir Path tempDir) throws IOException {
        int width = 10;
        int height = 10;
        FractalImage image = new FractalImage(width, height);

        Pixel pixel = image.getPixel(5, 5);
        pixel.r = 255;
        pixel.g = 0;
        pixel.b = 0;

        File outputFile = tempDir.resolve("test_output.png").toFile();

        assertDoesNotThrow(() -> ImageUtils.save(image, outputFile));

        assertThat(outputFile).exists();
        assertThat(outputFile.length()).isGreaterThan(0);

        BufferedImage readImage = ImageIO.read(outputFile);
        assertThat(readImage).isNotNull();
        assertThat(readImage.getWidth()).isEqualTo(width);
        assertThat(readImage.getHeight()).isEqualTo(height);

        int rgb = readImage.getRGB(5, 5) & 0x00FFFFFF;
        assertThat(rgb).isEqualTo(0xFF0000);
    }
}
