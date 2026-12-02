package lovely.gradle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.PrintWriter;
import static org.junit.jupiter.api.Assertions.*;

class GuideTest {
    record Result(int status, String output) {}
    private Result run(String input, String... args) {
        var buffer = new StringWriter();
        int status = Guide.run(args, new StringReader(input), new PrintWriter(buffer, true), false);
        return new Result(status, buffer.toString());
    }

    @ParameterizedTest
    @CsvSource({
        "How do I start a new Java project?,gradle init",
        "How do I use the wrapper?,./gradlew",
        "How do I build?,./gradlew build",
        "How do I run tests?,./gradlew test",
        "How do I publish a build scan?,--scan",
        "How can I speed up my build with caching?,--build-cache",
        "How do I use configuration cache?,--configuration-cache",
        "How do I inspect dependencies?,dependencies",
        "How do I set up GitHub Actions?,setup-gradle",
        "Why did my build fail?,--stacktrace"
    })
    void givenKnownQuestion_whenAsked_thenShowsRelevantCommand(String question, String expected) {
        var result = run("", "--plain", "ask", question);
        assertEquals(0, result.status());
        assertTrue(result.output().contains(expected), result.output());
        assertFalse(result.output().contains("\u001b"));
    }

    @Test void givenUnknownQuestion_whenAsked_thenOffersTopics() {
        var result = run("", "ask", "What is the weather?");
        assertEquals(2, result.status());
        assertTrue(result.output().contains("topics"));
    }
    @Test void givenNoQuestion_whenAsked_thenShowsUsage() {
        assertEquals(2, run("", "ask").status());
    }
    @Test void givenBlankQuestion_whenAsked_thenReturnsError() {
        assertEquals(2, run("", "ask", "  ").status());
    }
    @Test void givenInteractiveSession_whenSelectedAndQuit_thenAnswers() {
        var result = run("5\nunknown\n\nquit\n", "--plain");
        assertEquals(0, result.status());
        assertTrue(result.output().contains("--scan"));
        assertTrue(result.output().contains("No matching topic"));
    }
    @Test void givenEndOfInput_whenInteractive_thenExitsNormally() {
        assertEquals(0, run("").status());
    }
    @Test void givenTopics_whenRequested_thenListsAvailableTopics() {
        assertTrue(run("", "topics").output().contains("configuration-cache"));
    }
    @Test void givenColorRequested_whenAsked_thenUsesAnsi() {
        assertTrue(run("", "--color", "ask", "scan").output().contains("\u001b["));
    }
    @Test void givenHelp_whenRequested_thenShowsUsage() {
        assertEquals(0, run("", "--help").status());
        assertTrue(run("", "--help").output().contains("ask"));
    }
    @Test void givenInvalidCommand_whenRun_thenReturnsUsageError() {
        assertEquals(2, run("", "invalid").status());
    }
    @Test void givenDirectTopic_whenRun_thenAnswers() {
        assertTrue(run("", "wrapper").output().contains("gradlew.bat"));
    }
    @Test void givenUnknownOption_whenRun_thenReturnsError() {
        assertEquals(2, run("", "--wrong").status());
    }
    @Test void givenOutOfRangeMenuNumber_whenAsked_thenReturnsError() {
        assertEquals(2, run("", "ask", "99").status());
    }
}
