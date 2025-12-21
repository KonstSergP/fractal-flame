package academy.configuration;

import static academy.configuration.Config.TransformFunction;
import static java.lang.Double.parseDouble;

import java.util.ArrayList;
import java.util.List;
import picocli.CommandLine.ITypeConverter;

public class FunctionListConverter implements ITypeConverter<List<TransformFunction>> {
    @Override
    public List<TransformFunction> convert(String value) {
        List<TransformFunction> list = new ArrayList<>();
        for (String part : value.split(",")) {
            String[] s = part.split(":");
            if (s.length != 2) throw new IllegalArgumentException("Некорректные параметры функции: " + part);
            list.add(new TransformFunction(s[0], parseDouble(s[1])));
        }
        return list;
    }
}
