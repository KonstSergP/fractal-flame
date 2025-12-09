package academy.configuration;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.File;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Option;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Config {

    @Option(
            names = {"--help"},
            usageHelp = true)
    boolean help;

    @Option(
            names = {"-V", "--version"},
            versionHelp = true)
    boolean version;

    @Option(names = "--config", description = "Путь до файла конфигурации")
    private File configPath;

    @ArgGroup(validate = false, heading = "Размер изображения:%n")
    @Default
    private Size size = new Size();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Size {
        @Option(
                names = {"-w", "--width"},
                description = "Ширина итогового изображения")
        private Integer width;

        @Option(
                names = {"-h", "--height"},
                description = "Высота итогового изображения")
        private Integer height;

        public void merge(Size other) {
            if (other == null) return;
            if (other.width != null) this.width = other.width;
            if (other.height != null) this.height = other.height;
        }
    }

    @Option(names = "--seed", description = "Начальное значение генератора")
    private Long seed;

    @JsonProperty("iteration_count")
    @Option(
            names = {"-i", "--iteration-count"},
            description = "Количество итераций генерации")
    private Long iterations;

    @Option(
            names = {"-t", "--threads"},
            description = "Количество потоков")
    private Integer threads;

    @JsonProperty("output_path")
    @Option(
            names = {"-o", "--output-path"},
            description = "Путь до файла, в который нужно записать изображение в формате PNG")
    private File outputPath;

    @JsonProperty("gamma_correction")
    @Option(
            names = {"-g", "--gamma-correction"},
            description = "Использование логарифмической гамма-коррекции")
    private Boolean enableGammaCorrection;

    @Option(names = "--gamma", description = "Коэффициент гамма-коррекции")
    private Double gamma;

    @JsonProperty("symmetry_level")
    @Option(
            names = {"-s", "--symmetry-level"},
            description = "Количество поворотов точки вокруг центра")
    private Integer symmetry;

    @Option(
            names = {"-f", "--functions"},
            converter = FunctionListConverter.class,
            description =
                    "Конфигурация применяемых методов трансформации формата <функция_N>:<вес_функции>,<функция_N>:<вес_функции>")
    private List<TransformFunction> functions;

    @JsonProperty("affine_params")
    @Option(
            names = {"-ap", "--affine-params"},
            converter = AffineListConverter.class,
            description =
                    "Конфигурация аффинных преобразований, строка формата <a>,<b>,<c>,<d>,<e>,<f>/<a_N>,<b_N>,<c_N>,<d_N>,<e_N>,<f_N>")
    private List<AffineParams> affineParams;

    public void merge(Config other) {
        if (other == null) return;
        if (this.size == null) this.size = new Size();
        this.size.merge(other.size);
        if (other.seed != null) this.seed = other.seed;
        if (other.iterations != null) this.iterations = other.iterations;
        if (other.threads != null) this.threads = other.threads;
        if (other.outputPath != null) this.outputPath = other.outputPath;
        if (other.enableGammaCorrection != null) this.enableGammaCorrection = other.enableGammaCorrection;
        if (other.gamma != null) this.gamma = other.gamma;
        if (other.symmetry != null) this.symmetry = other.symmetry;
        if (other.functions != null && !other.functions.isEmpty()) this.functions = other.functions;
        if (other.affineParams != null && !other.affineParams.isEmpty()) this.affineParams = other.affineParams;
    }

    public record TransformFunction(String name, double weight) {}

    public record AffineParams(double a, double b, double c, double d, double e, double f) {}
}
