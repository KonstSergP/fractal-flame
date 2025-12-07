package academy.configuration;

import static academy.configuration.Config.AffineParams;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.File;

public record ConfigJsonMixin(
        @JsonProperty("output_path") File outputPath,
        @JsonProperty("affine_params") AffineParams affineParams,
        @JsonProperty("iteration_count") long iterationCount,
        @JsonProperty("gamma_correction") boolean enableGammaCorrection,
        @JsonProperty("symmetry_level") int symmetryLevel) {}
