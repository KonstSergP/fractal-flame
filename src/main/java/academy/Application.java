package academy;

import academy.configuration.CommandLineOptions;
import academy.render.FractalImage;
import academy.utils.ImageUtils;
import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Command;
import static academy.configuration.ConfigLoader.loadConfig;
import static academy.utils.ImageUtils.save;

@Slf4j
@Command(name = "Fractal flame", version = "0.0.1")
public class Application implements Runnable {

    @Mixin
    CommandLineOptions commandLineOptions;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        var config = loadConfig(commandLineOptions);
        log.atInfo().addKeyValue("config", config).log("Config content");

        FractalImage image = new FractalImage();

        save(image, config.output_path());
    }
}
