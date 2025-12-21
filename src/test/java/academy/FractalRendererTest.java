package academy;

import static java.lang.Math.sqrt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.offset;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.configuration.Config;
import academy.configuration.Config.AffineParams;
import academy.configuration.Config.Size;
import academy.configuration.Config.TransformFunction;
import academy.render.FractalImage;
import academy.render.FractalImage.Pixel;
import academy.render.FractalRenderer;
import java.io.File;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FractalRendererTest {

    private FractalRenderer renderer;

    private static final double EPSILON = 1e-4;

    @BeforeEach
    void setUp() {
        Config config = Config.builder()
                .size(new Size(100, 100))
                .iterations(1000L)
                .threads(1)
                .seed(1L)
                .symmetry(1)
                .gamma(2.0)
                .enableGammaCorrection(true)
                .outputPath(new File("dummy.png"))
                .affineParams(List.of(new AffineParams(0.5, 0, 0, 0, 0.5, 0)))
                .functions(List.of(new TransformFunction("linear", 1.0)))
                .build();

        renderer = new FractalRenderer(config);
    }

    @Test
    void testRenderBasic() {
        FractalImage image = renderer.render();

        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(100);
        assertThat(image.getHeight()).isEqualTo(100);
        assertTrue(image.getPixel(50, 50).counter > 0);
    }

    @Test
    void testRenderMultithreaded() {
        FractalImage image = renderer.render();

        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(100);
    }

    @Test
    void testMergeLogic() throws Exception {
        FractalImage target = new FractalImage(100, 100);
        FractalImage source = new FractalImage(100, 100);

        Pixel p1 = target.getPixel(0, 0);
        p1.red = 100;
        p1.green = 0;
        p1.blue = 0;
        p1.counter = 10;

        Pixel p2 = source.getPixel(0, 0);
        p2.red = 0;
        p2.green = 0;
        p2.blue = 200;
        p2.counter = 30;

        Pixel p3 = source.getPixel(1, 1);
        p3.red = 50;
        p3.green = 50;
        p3.blue = 50;
        p3.counter = 5;

        Method mergeMethod = FractalRenderer.class.getDeclaredMethod("merge", FractalImage.class, FractalImage.class);
        mergeMethod.setAccessible(true);
        mergeMethod.invoke(renderer, target, source);

        FractalImage.Pixel res1 = target.getPixel(0, 0);
        assertThat(res1.counter).isEqualTo(40);
        assertThat(res1.red).isCloseTo(25.0, offset(EPSILON));
        assertThat(res1.green).isCloseTo(0.0, offset(EPSILON));
        assertThat(res1.blue).isCloseTo(150.0, offset(EPSILON));

        FractalImage.Pixel res2 = target.getPixel(1, 1);
        assertThat(res2.counter).isEqualTo(5);
        assertThat(res2.red).isCloseTo(50.0, offset(EPSILON));
    }

    @Test
    void testGammaLogLogic() throws Exception {
        FractalImage image = new FractalImage(100, 100);

        Pixel lowIntensity = image.getPixel(0, 0);
        lowIntensity.red = 100;
        lowIntensity.green = 100;
        lowIntensity.blue = 100;
        lowIntensity.counter = 100;

        Pixel highIntensity = image.getPixel(1, 1);
        highIntensity.red = 200;
        highIntensity.green = 200;
        highIntensity.blue = 200;
        highIntensity.counter = 10000;

        Method gammaMethod = FractalRenderer.class.getDeclaredMethod("gammaLog", FractalImage.class);
        gammaMethod.setAccessible(true);
        gammaMethod.invoke(renderer, image);

        assertThat(lowIntensity.normal).isCloseTo(0.5, offset(EPSILON));
        assertThat(lowIntensity.red).isCloseTo(100 * sqrt(0.5), offset(EPSILON));

        assertThat(highIntensity.normal).isCloseTo(1.0, offset(EPSILON));
        assertThat(highIntensity.red).isCloseTo(200.0, offset(EPSILON));
    }
}
