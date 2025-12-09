package academy;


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
import static java.lang.Math.sqrt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.offset;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FractalRendererTest {

    private FractalRenderer renderer;

    private static final double EPSILON = 1e-4;

    @BeforeEach
    void setUp() {
        Config config = Config.builder()
                              .size(new Size(100, 100)).iterations(1000L)
                              .threads(1).seed(1L).symmetry(1).gamma(2.0).enableGammaCorrection(true)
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
        p1.r = 100;
        p1.g = 0;
        p1.b = 0;
        p1.counter = 10;

        Pixel p2 = source.getPixel(0, 0);
        p2.r = 0;
        p2.g = 0;
        p2.b = 200;
        p2.counter = 30;

        Pixel p3 = source.getPixel(1, 1);
        p3.r = 50;
        p3.g = 50;
        p3.b = 50;
        p3.counter = 5;

        Method mergeMethod = FractalRenderer.class.getDeclaredMethod("merge", FractalImage.class, FractalImage.class);
        mergeMethod.setAccessible(true);
        mergeMethod.invoke(renderer, target, source);

        FractalImage.Pixel res1 = target.getPixel(0, 0);
        assertThat(res1.counter).isEqualTo(40);
        assertThat(res1.r).isCloseTo(25.0, offset(EPSILON));
        assertThat(res1.g).isCloseTo(0.0, offset(EPSILON));
        assertThat(res1.b).isCloseTo(150.0, offset(EPSILON));

        FractalImage.Pixel res2 = target.getPixel(1, 1);
        assertThat(res2.counter).isEqualTo(5);
        assertThat(res2.r).isCloseTo(50.0, offset(EPSILON));
    }

    @Test
    void testGammaLogLogic() throws Exception {
        FractalImage image = new FractalImage(100, 100);

        Pixel lowIntensity = image.getPixel(0, 0);
        lowIntensity.r = 100;
        lowIntensity.g = 100;
        lowIntensity.b = 100;
        lowIntensity.counter = 100;

        Pixel highIntensity = image.getPixel(1, 1);
        highIntensity.r = 200;
        highIntensity.g = 200;
        highIntensity.b = 200;
        highIntensity.counter = 10000;

        Method gammaMethod = FractalRenderer.class.getDeclaredMethod("gammaLog", FractalImage.class);
        gammaMethod.setAccessible(true);
        gammaMethod.invoke(renderer, image);


        assertThat(lowIntensity.normal).isCloseTo(0.5, offset(EPSILON));
        assertThat(lowIntensity.r).isCloseTo(100 * sqrt(0.5), offset(EPSILON));

        assertThat(highIntensity.normal).isCloseTo(1.0, offset(EPSILON));
        assertThat(highIntensity.r).isCloseTo(200.0, offset(EPSILON));
    }
}
