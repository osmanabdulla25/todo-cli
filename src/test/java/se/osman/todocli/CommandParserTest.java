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

    static void parseCollectsArgsOptionsAndTags() {
        Command command = PARSER.parse("ADD \"Buy milk\" --priority high --due 2026-06-10 --tag home --tag shop");
        assertEquals("add", command.name());
        assertEquals("Buy milk", command.argsAsText());
        assertEquals("high", command.option("priority").orElseThrow());
        assertEquals("2026-06-10", command.option("due").orElseThrow());
        assertEquals(List.of("home", "shop"), command.tags());
        assertTrue(PARSER.parse("list --overdue").hasOption("overdue"), "flag should be recorded");
    }

    static void invalidInputIsRejected() {
        assertThrows(CommandParseException.class, () -> PARSER.parse("add \"Buy milk"));
        assertThrows(CommandParseException.class, () -> PARSER.parse("   "));
        assertThrows(CommandParseException.class, () -> PARSER.parse("add x --priority"));
        assertThrows(CommandParseException.class, () -> PARSER.parse("add x --colour red"));
    }

    static void parsesDatesAndIds() {
        assertEquals(LocalDate.of(2026, 6, 10), CommandParser.parseDate("2026-06-10"));
        assertEquals(3, CommandParser.parseId(" 3 "));
        assertThrows(CommandParseException.class, () -> CommandParser.parseDate("10/06/2026"));
        assertThrows(CommandParseException.class, () -> CommandParser.parseId("abc"));
        assertThrows(CommandParseException.class, () -> CommandParser.parseId("0"));
    }

    static void run() {
        System.out.println("CommandParserTest");
        TestRunner.check("tokenize keeps quoted text", CommandParserTest::tokenizeKeepsQuotedText);
        TestRunner.check("parse args, options and tags", CommandParserTest::parseCollectsArgsOptionsAndTags);
        TestRunner.check("invalid input is rejected", CommandParserTest::invalidInputIsRejected);
        TestRunner.check("parse dates and ids", CommandParserTest::parsesDatesAndIds);
    }
}
