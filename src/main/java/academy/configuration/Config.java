package academy.configuration;

import java.io.File;
import java.util.List;
import lombok.Builder;

@Builder
public record Config(
        Size size,
        long iterationCount,
        File outputPath,
        int threads,
        long seed,
        List<TransformFunction> functions,
        List<AffineParams> affineParams,
        boolean enableGammaCorrection,
        double gamma,
        int symmetryLevel) {

    public record Size(int width, int height) {}

    public record TransformFunction(String name, double weight) {}

    public record AffineParams(double a, double b, double c, double d, double e, double f) {}

    public Config {
        if (symmetryLevel < 1) {
            symmetryLevel = 1;
        }
        if (enableGammaCorrection && gamma < 0.01) {
            gamma = 1;
        }
    }
}
