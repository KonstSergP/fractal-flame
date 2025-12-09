package academy;

import static academy.configuration.ConfigLoader.loadConfig;
import static academy.utils.ImageUtils.save;

import academy.configuration.Config;
import academy.exception.LoggerExceptionHandler;
import academy.render.FractalImage;
import academy.render.FractalRenderer;
import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;

@Slf4j
@Command(name = "Fractal flame", version = "0.0.1")
public class Application implements Runnable {

    @Mixin
    Config commandLineOptions;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application())
                .setParameterExceptionHandler(new LoggerExceptionHandler())
                .setExecutionExceptionHandler(new LoggerExceptionHandler())
                .execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        var config = loadConfig(commandLineOptions);
        log.atInfo().addKeyValue("config", config).log("Конфигурация программы: ");

        FractalImage image = new FractalRenderer(config).render();

        log.info("Рендеринг завершен, сохранение изображения в файл");
        save(image, config.getOutputPath());
    }
}
