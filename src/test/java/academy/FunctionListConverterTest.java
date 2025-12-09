package academy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.configuration.Config.TransformFunction;
import academy.configuration.FunctionListConverter;
import java.util.List;
import org.junit.jupiter.api.Test;

public class FunctionListConverterTest {

    @Test
    void testFunctionListConverter() {
        FunctionListConverter converter = new FunctionListConverter();
        String input = "linear:1.0,swirl:0.5";

        List<TransformFunction> result = converter.convert(input);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("linear");
        assertThat(result.get(0).weight()).isEqualTo(1.0);
        assertThat(result.get(1).name()).isEqualTo("swirl");
        assertThat(result.get(1).weight()).isEqualTo(0.5);
    }

    @Test
    void testFunctionConverterInvalidInput() {
        FunctionListConverter converter = new FunctionListConverter();
        String invalidInput = "swirl";

        assertThatThrownBy(() -> converter.convert(invalidInput));
    }

    @Test
    void testFunctionConverterInvalidInput2() {
        FunctionListConverter converter = new FunctionListConverter();
        String invalidInput = "swirl:abc";

        assertThatThrownBy(() -> converter.convert(invalidInput));
    }
}
