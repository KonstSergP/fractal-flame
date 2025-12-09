package academy.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import static academy.configuration.Config.AffineParams;
import static academy.configuration.Config.Size;
import static academy.configuration.Config.TransformFunction;
import static java.lang.Boolean.TRUE;

public class ConfigLoader {

    private static final int DEFAULT_WIDTH = 1920;
    private static final int DEFAULT_HEIGHT = 1080;
    private static final long DEFAULT_ITERATIONS = 1000000;
    private static final int DEFAULT_THREADS = 1;
    private static final int DEFAULT_SYMMETRY = 1;
    private static final long DEFAULT_SEED = 5;
    private static final double DEFAULT_GAMMA = 2.2;
    private static final boolean DEFAULT_ENABLE_GAMMA = false;
    private static final File DEFAULT_OUTPUT = new File("result.png");
    private static final List<TransformFunction> DEFAULT_FUNCTIONS =
        List.of(new TransformFunction("linear", 1));
    private static final List<AffineParams> DEFAULT_AFFINE = List.of(
        new AffineParams(0.5, 0, 0, 0, 0.5, 0),
        new AffineParams(0.5, 0, 0.5, 0, 0.5, 0),
        new AffineParams(0.5, 0, 0.25, 0, 0.5, 0.5));


    public static Config loadConfig(Config cliParams) {
        Config config = Config.builder()
                              .size(new Size(DEFAULT_WIDTH, DEFAULT_HEIGHT))
                              .seed(DEFAULT_SEED)
                              .iterations(DEFAULT_ITERATIONS)
                              .threads(DEFAULT_THREADS)
                              .symmetry(DEFAULT_SYMMETRY)
                              .outputPath(DEFAULT_OUTPUT)
                              .enableGammaCorrection(DEFAULT_ENABLE_GAMMA)
                              .gamma(DEFAULT_GAMMA)
                              .affineParams(DEFAULT_AFFINE)
                              .functions(DEFAULT_FUNCTIONS)
                              .build();

        if (cliParams.getConfigPath() != null) {
            try {
                Config jsonParams = new ObjectMapper().readValue(cliParams.getConfigPath(), Config.class);
                config.merge(jsonParams);
            } catch (Exception e) {
                throw new RuntimeException("Ошибка чтения конфигурационного файла: " + e.getMessage());
            }
        }
        config.merge(cliParams);
        validate(config);
        return config;
    }

    private static void validate(Config config) {
        List<String> errors = new ArrayList<>();

        if (config.getSize() == null) {
            errors.add("Отсутствует информация о размере изображения");
        } else {
            if (config.getSize().getWidth() == null || config.getSize().getWidth() <= 0) {
                errors.add("Ширина изображения должна быть > 0.");
            }
            if (config.getSize().getHeight() == null || config.getSize().getHeight() <= 0) {
                errors.add("Высота изображения должна быть > 0.");
            }
        }

        if (config.getIterations() == null || config.getIterations() <= 0) {
            errors.add("Количество итераций должно быть > 0.");
        }

        if (config.getThreads() == null || config.getThreads() < 1) {
            errors.add("Количество потоков должно быть >= 1.");
        }

        if (config.getSeed() == null) {
            errors.add("Seed не инициализирован.");
        }

        if (config.getFunctions() == null || config.getFunctions().isEmpty()) {
            errors.add("Не задано ни одной функции трансформации.");
        } else {
            var funcs = config.getFunctions();
            for (int i = 0; i < funcs.size(); i++) {
                var f = funcs.get(i);
                if (f.name() == null || f.name().isBlank()) {
                    errors.add("Имя функции " + (i + 1) + " пустое.");
                }
            }
        }

        if (config.getAffineParams() == null || config.getAffineParams().isEmpty()) {
            errors.add("Не заданы параметры аффинных преобразований.");
        }

        if (config.getOutputPath() == null ||  !config.getOutputPath().toString().endsWith(".png")) {
            errors.add("Некорректный путь для сохранения изображения.");
        }

        if (config.getEnableGammaCorrection().equals(TRUE)) {
            if (config.getGamma() == null || config.getGamma() <= 0) {
                errors.add("При включенной гамма-коррекции параметр 'gamma' должен быть > 0.");
            }
        }

        if (config.getSymmetry() != null && config.getSymmetry() < 1) {
            errors.add("Уровень симметрии должен быть >= 1.");
        }

        if (!errors.isEmpty()) {
            String message = "Обнаружены ошибки в конфигурации:\n - " +
                String.join("\n - ", errors);
            throw new IllegalArgumentException(message);
        }
    }
}
