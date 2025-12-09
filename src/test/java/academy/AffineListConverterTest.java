package academy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.configuration.AffineListConverter;
import academy.configuration.Config.AffineParams;
import java.util.List;
import org.junit.jupiter.api.Test;

public class AffineListConverterTest {

    @Test
    void testAffineListConverter() {
        AffineListConverter converter = new AffineListConverter();
        String input = "1,0,0,0,1,0/0.5,0,0,0,0.5,0.5";

        List<AffineParams> result = converter.convert(input);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).a()).isEqualTo(1.0);
        assertThat(result.get(1).f()).isEqualTo(0.5);
    }

    @Test
    void testAffineConverterInvalidInput() {
        AffineListConverter converter = new AffineListConverter();
        String invalidInput = "1,0,0,0,1";

        assertThatThrownBy(() -> converter.convert(invalidInput));
    }
}
