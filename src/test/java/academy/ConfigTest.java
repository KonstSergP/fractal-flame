package academy;

import academy.configuration.Config;
import academy.configuration.Config.Size;
import java.io.File;
import org.junit.jupiter.api.Test;
import static academy.configuration.ConfigLoader.loadConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfigTest {

    @Test
    void testValidationInvalidSize() {
        Config config = new Config();
        config.setSize(new Size(-100, 100));

        assertThatThrownBy(() -> loadConfig(config));
    }

    @Test
    void testExceptionOnNonExistingJson() {
        Config config = new Config();
        config.setConfigPath(new File("not_exist.json"));

        assertThatThrownBy(() -> loadConfig(config));
    }

    @Test
    void testMergeWithDefaults() {
        Config cli = Config.builder()
                           .outputPath(new File("out.png"))
                           .build();

        Config loaded = loadConfig(cli);

        assertThat(loaded.getSize().getWidth()).isEqualTo(1920);
        assertThat(loaded.getThreads()).isEqualTo(1);
        assertThat(loaded.getIterations()).isEqualTo(1000000L);
    }
}
