package academy.exception;

import static picocli.CommandLine.*;

import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine;

@Slf4j
public class LoggerExceptionHandler implements IExecutionExceptionHandler, IParameterExceptionHandler {

    @Override
    public int handleExecutionException(Exception e, CommandLine cmd, ParseResult parseResult) {
        log.error("Ошибка исполнения: {}", e.getMessage());
        cmd.getErr().println(cmd.getColorScheme().errorText(e.getMessage()));

        return (e instanceof IllegalArgumentException)
                ? cmd.getCommandSpec().exitCodeOnInvalidInput()
                : cmd.getCommandSpec().exitCodeOnExecutionException();
    }

    @Override
    public int handleParseException(ParameterException e, String[] args) {
        log.error("Ошибка чтения аргументов: {}", e.getMessage());

        CommandLine cmd = e.getCommandLine();
        cmd.getErr().println(cmd.getColorScheme().errorText(e.getMessage()));
        UnmatchedArgumentException.printSuggestions(e, cmd.getErr());
        cmd.getErr()
                .printf(
                        "Используйте '%s --help' для получения дополнительной информации.%n",
                        cmd.getCommandSpec().qualifiedName());

        return cmd.getCommandSpec().exitCodeOnInvalidInput();
    }
}
