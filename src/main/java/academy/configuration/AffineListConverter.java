package academy.configuration;

import static academy.configuration.Config.*;
import static java.lang.Double.parseDouble;
import static picocli.CommandLine.*;

import java.util.ArrayList;
import java.util.List;

public class AffineListConverter implements ITypeConverter<List<AffineParams>> {
    @Override
    public List<AffineParams> convert(String value) {
        List<AffineParams> list = new ArrayList<>();
        for (String group : value.split("/")) {
            String[] n = group.split(",");
            if (n.length != 6)
                throw new IllegalArgumentException("Некорректные параметры аффинного преобразования: " + group);
            list.add(new AffineParams(
                    parseDouble(n[0]),
                    parseDouble(n[1]),
                    parseDouble(n[2]),
                    parseDouble(n[3]),
                    parseDouble(n[4]),
                    parseDouble(n[5])));
        }
        return list;
    }
}
