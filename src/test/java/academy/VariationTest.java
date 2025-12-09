package academy;

import academy.render.transformations.Variation;
import academy.render.transformations.Variation.Point;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static academy.configuration.Config.TransformFunction;
import static academy.render.transformations.VariationFactory.createVariation;
import static java.lang.Math.cos;
import static java.lang.Math.sin;
import static java.lang.Math.sqrt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class VariationTest {

    private static final double EPSILON = 1e-5;
    private Point p;

    @BeforeEach
    void setUp() {
        p = new Point();
    }


    @Test
    void testLinear() {
        Variation variation = createVariation(new TransformFunction("linear", 1.0));

        variation.function().update(10, 20, 1.0, p);

        assertThat(p.x).isCloseTo(10.0, offset(EPSILON));
        assertThat(p.y).isCloseTo(20.0, offset(EPSILON));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 0",
        "1.570796, 0, 1, 0",
        "0, 1.570796, 0, 1"
    })
    void testSinusoidal(double inX, double inY, double expectedX, double expectedY) {
        Variation variation = createVariation(new TransformFunction("sinusoidal", 1.0));

        variation.function().update(inX, inY, 1.0, p);

        assertThat(p.x).isCloseTo(expectedX, offset(EPSILON));
        assertThat(p.y).isCloseTo(expectedY, offset(EPSILON));
    }

    @Test
    void testSpherical() {
        Variation variation = createVariation(new TransformFunction("spherical", 1.0));
        double x = 2.0;
        double y = 0.0;

        variation.function().update(x, y, 1.0, p);

        assertThat(p.x).isCloseTo(0.5, offset(EPSILON));
        assertThat(p.y).isCloseTo(0.0, offset(EPSILON));
    }

    @Test
    void testSwirl() {
        Variation variation = createVariation(new TransformFunction("swirl", 1.0));
        double x = 1.0;
        double y = 0.0;

        variation.function().update(x, y, 1.0, p);

        assertThat(p.x).isCloseTo(sin(1.0), offset(EPSILON));
        assertThat(p.y).isCloseTo(cos(1.0), offset(EPSILON));
    }

    @Test
    void testHorseshoe() {
        Variation variation = createVariation(new TransformFunction("horseshoe", 1.0));

        variation.function().update(1.0, 1.0, 1.0, p);

        assertThat(p.x).isCloseTo(0.0, offset(EPSILON));
        assertThat(p.y).isCloseTo(sqrt(2), offset(EPSILON));
    }

    @Test
    void testPolar() {
        Variation variation = createVariation(new TransformFunction("polar", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(0.5, offset(EPSILON));
        assertThat(p.y).isCloseTo(0.0, offset(EPSILON));
    }

    @Test
    void testHandkerchief() {
        Variation variation = createVariation(new TransformFunction("handkerchief", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(cos(1.0), offset(EPSILON));
        assertThat(p.y).isCloseTo(sin(1.0), offset(EPSILON));
    }

    @Test
    void testHeart() {
        Variation variation = createVariation(new TransformFunction("heart", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(1, offset(EPSILON));
        assertThat(p.y).isCloseTo(0, offset(EPSILON));
    }

    @Test
    void testDisk() {
        Variation variation = createVariation(new TransformFunction("disk", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(0, offset(EPSILON));
        assertThat(p.y).isCloseTo(-0.5, offset(EPSILON));
    }

    @Test
    void testSpiral() {
        Variation variation = createVariation(new TransformFunction("spiral", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(sin(1.0), offset(EPSILON));
        assertThat(p.y).isCloseTo(1 - cos(1.0), offset(EPSILON));
    }

    @Test
    void testHyperbolic() {
        Variation variation = createVariation(new TransformFunction("hyperbolic", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(1.0, offset(EPSILON));
        assertThat(p.y).isCloseTo(0, offset(EPSILON));
    }

    @Test
    void testDiamond() {
        Variation variation = createVariation(new TransformFunction("diamond", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(cos(1.0), offset(EPSILON));
        assertThat(p.y).isCloseTo(0, offset(EPSILON));
    }

    @Test
    void testEx() {
        Variation variation = createVariation(new TransformFunction("ex", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(0.75355, offset(EPSILON));
        assertThat(p.y).isCloseTo(-0.43809, offset(EPSILON));
    }

    @Test
    void testEyefish() {
        Variation variation = createVariation(new TransformFunction("eyefish", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(1, offset(EPSILON));
        assertThat(p.y).isCloseTo(0, offset(EPSILON));
    }

    @Test
    void testTangent() {
        Variation variation = createVariation(new TransformFunction("tangent", 1.0));

        variation.function().update(1.0, 0.0, 1.0, p);

        assertThat(p.x).isCloseTo(sin(1), offset(EPSILON));
        assertThat(p.y).isCloseTo(0, offset(EPSILON));
    }

    @Test
    void testUnknownFunction() {
        assertThatThrownBy(() ->
            createVariation(new TransformFunction("invalid_name", 1.0))
        );
    }
}
