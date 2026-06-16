package se.osman.todocli;

/** Thrown when an input line cannot be parsed into a valid command. */
public class CommandParseException extends RuntimeException {

    public CommandParseException(String message) {
        super(message);
    }
}
