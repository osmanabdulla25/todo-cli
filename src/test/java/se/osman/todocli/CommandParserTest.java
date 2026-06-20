package se.osman.todocli;

import static se.osman.todocli.Assert.assertEquals;
import static se.osman.todocli.Assert.assertThrows;
import static se.osman.todocli.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;

class CommandParserTest {
    private static final CommandParser PARSER = new CommandParser();

    static void tokenizeKeepsQuotedText() {
        assertEquals(List.of("add", "Buy milk", "--tag", "home"),
                PARSER.tokenize("  add \"Buy milk\"   --tag home "));
        assertEquals(List.of("add", ""), PARSER.tokenize("add \"\""));
    }
}
