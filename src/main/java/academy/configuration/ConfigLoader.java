package academy.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import static academy.configuration.Config.AffineParams;
import static academy.configuration.Config.TransformFunction;
import static academy.configuration.Config.Size;
import static java.lang.Double.parseDouble;

public class ConfigLoader {

    public static Config loadConfig(CommandLineOptions options) {
        File config = options.config;

        if (config != null)
            if (config.isFile())
                return loadJsonConfig(config);
            else
                throw new IllegalArgumentException("Invalid config path: " + config);

        return loadCliConfig(options);
    }

    private static Config loadJsonConfig(File configFile) {
        ObjectReader objectMapper = new ObjectMapper()
            .addMixIn(Config.class, ConfigJsonMixin.class)
            .readerFor(Config.class);
        try {
            return objectMapper.readValue(configFile);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config: ", e);
        }
    }

    private static Config loadCliConfig(CommandLineOptions options) {
        return Config.builder()
                     .size(new Size(options.getWidth(), options.getHeight()))
                     .iterationCount(options.getIterations())
                     .outputPath(options.getOutput())
                     .threads(options.getThreads())
                     .seed(options.getSeed())
                     .functions(parseFunctions(options.getFunctions()))
                     .affineParams(parseAffineParams(options.getAffineParams()))
                     .enableGammaCorrection(options.isEnableGammaCorrection())
                     .symmetryLevel(options.getSymmetryLevel())
                     .gamma(options.getGamma()).build();
    }

    private static List<TransformFunction> parseFunctions(String input) {
        List<TransformFunction> result = new ArrayList<>();

        for (String part : input.split(",")) {
            String[] pieces = part.split(":");
            if (pieces.length != 2) {
                throw new IllegalArgumentException("Invalid entry: " + part);
            }
            String name = pieces[0];
            double weight = parseDouble(pieces[1]);
            result.add(new TransformFunction(name, weight));
        }
        return result;
    }

    private static List<AffineParams> parseAffineParams(String input) {
        List<AffineParams> result = new ArrayList<>();

        for (String part : input.split("/")) {
            String[] pieces = part.split(",");

            if (pieces.length != 6) {
                throw new IllegalArgumentException("Invalid entry: " + input);
            }

            double a = parseDouble(pieces[0]);
            double b = parseDouble(pieces[1]);
            double c = parseDouble(pieces[2]);
            double d = parseDouble(pieces[3]);
            double e = parseDouble(pieces[4]);
            double f = parseDouble(pieces[5]);
            result.add(new AffineParams(a, b, c, d, e, f));
        }

        return result;
    }
}
