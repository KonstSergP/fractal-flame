package academy.configuration;

import java.io.File;
import lombok.Getter;
import picocli.CommandLine.Option;

@Getter
public class CommandLineOptions {

    @Option(
            names = {"--help"},
            usageHelp = true)
    boolean help;

    @Option(
            names = {"-V", "--version"},
            versionHelp = true)
    boolean version;

    @Option(
            names = {"-s", "--symmetry-level"},
            description = "Количество поворотов точки вокруг центра")
    int symmetryLevel;

    @Option(
            names = {"-g", "--gamma-correction"},
            description = "Использование логарифмической гамма-коррекции")
    boolean enableGammaCorrection;

    @Option(
            names = {"--gamma"},
            defaultValue = "0.4",
            description = "Коэффициент гамма-коррекции")
    double gamma;

    @Option(
            names = {"-w", "--width"},
            defaultValue = "1920",
            description = "Ширина итогового изображения")
    int width;

    @Option(
            names = {"-h", "--height"},
            defaultValue = "1080",
            description = "Высота итогового изображения")
    int height;

    @Option(
            names = {"--seed"},
            defaultValue = "5",
            description = "Начальное значение генератора")
    long seed;

    @Option(
            names = {"-i", "--iteration-count"},
            defaultValue = "1000000",
            description = "Количество итераций генерации")
    long iterations;

    @Option(
            names = {"-o", "--output-path"},
            defaultValue = "result.png",
            description = "Путь до файла, в который нужно записать изображение в формате PNG")
    File output;

    @Option(
            names = {"-t", "--threads"},
            defaultValue = "1",
            description = "Количество потоков")
    int threads;

    @Option(
            names = {"-ap", "--affine-params"},
            defaultValue = "0.5,0,0,0,0.5,0/0.5,0,0.5,0,0.5,0/0.5,0,0.25,0,0.5,0.5",
            description =
                    "Конфигурация аффинных преобразований, строка формата <a>,<b>,<c>,<d>,<e>,<f>/<a_N>,<b_N>,<c_N>,<d_N>,<e_N>,<f_N>")
    String affineParams;

    @Option(
            names = {"-f", "--functions"},
            defaultValue = "linear:1",
            description =
                    "Конфигурация применяемых методов трансформации формата <функция_N>:<вес_функции>,<функция_N>:<вес_функции>")
    String functions;

    @Option(
            names = {"--config"},
            description = "Путь до файла конфигурации")
    File config;
}
