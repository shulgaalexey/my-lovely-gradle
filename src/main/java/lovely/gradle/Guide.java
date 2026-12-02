package lovely.gradle;

import java.io.PrintWriter;
import java.io.Reader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Pattern;

/** A small, read-only Gradle guide for humans and automation. */
public final class Guide {
    private record Topic(String id, String title, String keywords, String answer) {}
    private static final Topic[] TOPICS = {
        new Topic("start", "Getting started", "start|init|new project|new java|getting started|initialize", """
            Install a supported JDK (Java 21 is a good starting point) and Gradle.
            In an empty project directory, run: gradle init
            Choose the Java application or library template and your preferred DSL.
            Commit the generated wrapper, settings and build scripts.
            Run ./gradlew build (Windows: gradlew.bat build).
            Docs: https://docs.gradle.org/current/userguide/build_init_plugin.html
            """),
        new Topic("wrapper", "Gradle Wrapper", "wrapper|gradlew|gradlew.bat", """
            Use the project's wrapper instead of relying on a global Gradle installation.
            ./gradlew --version
            Windows: gradlew.bat --version
            If a trusted project has no wrapper, use installed Gradle: gradle wrapper
            Commit gradlew, gradlew.bat and gradle/wrapper/ (including the JAR).
            Pin the distribution version and verify its SHA-256 checksum.
            Docs: https://docs.gradle.org/current/userguide/gradle_wrapper.html
            """),
        new Topic("build", "Build and package", "build|compile|package|assemble", """
            From the project root: ./gradlew build
            List tasks: ./gradlew tasks
            Package without running verification tasks: ./gradlew assemble
            Use clean only when you need to remove existing outputs.
            Windows users can replace ./gradlew with gradlew.bat.
            Docs: https://docs.gradle.org/current/userguide/command_line_interface.html
            """),
        new Topic("test", "Run tests", "test|tests|testing|junit|coverage|jacoco", """
            Run tests: ./gradlew test
            Run a particular test class: ./gradlew test --tests 'com.example.MyTest'
            Open build/reports/tests/test/index.html in your browser.
            For coverage, apply the JaCoCo plugin and configure report and verification tasks.
            Docs: https://docs.gradle.org/current/userguide/java_testing.html
            """),
        new Topic("scan", "Build Scans", "scan|scans|develocity|build scan", """
            Run ./gradlew build --scan
            Review the data collected and accept the service terms only if appropriate.
            Open the published URL and activate it by email if requested.
            Inspect the summary, timeline, performance, tests and dependencies.
            Never publish confidential build data; use --no-scan to disable publishing.
            Docs: https://docs.gradle.org/current/userguide/build_scans.html
            """),
        new Topic("cache", "Build Cache", "cache|caching|faster|speed up|from-cache", """
            Enable the build cache: ./gradlew build --build-cache
            Run the same command again; unchanged outputs may be UP-TO-DATE.
            Run ./gradlew clean build --build-cache and look for FROM-CACHE tasks.
            Only cacheable tasks with matching inputs can reuse saved outputs.
            Docs: https://docs.gradle.org/current/userguide/build_cache.html
            """),
        new Topic("configuration-cache", "Configuration Cache", "configuration cache|configuration-cache", """
            Try ./gradlew build --configuration-cache twice with identical inputs.
            The second invocation may reuse the configured task graph.
            Fix reported incompatibilities before enabling it by default.
            This is distinct from caching task outputs with the build cache.
            Docs: https://docs.gradle.org/current/userguide/configuration_cache.html
            """),
        new Topic("dependencies", "Dependencies", "dependencies|dependency|dependency tree|maven central", """
            Inspect dependencies: ./gradlew dependencies
            Investigate a dependency: ./gradlew dependencyInsight --dependency NAME --configuration runtimeClasspath
            Use trusted repositories, explicit versions and dependency verification.
            Docs: https://docs.gradle.org/current/userguide/viewing_debugging_dependencies.html
            """),
        new Topic("ci", "GitHub Actions", "ci|github actions|github workflow|pipeline|continuous integration", """
            Create a workflow under .github/workflows/ to run on pushes and pull requests.
            Check out the repository, install a compatible JDK, and use gradle/actions/setup-gradle.
            Run ./gradlew build in the workflow; fail the job on test or coverage failures.
            Pin trusted actions, use least-privilege permissions and avoid publishing secrets.
            Docs: https://github.com/gradle/actions
            """),
        new Topic("troubleshoot", "Troubleshooting", "fail|failed|failure|error|troubleshoot|stacktrace|broken", """
            Reproduce the failing command: ./gradlew build --stacktrace
            Add --info if more diagnostic output is needed.
            Check the first meaningful error, JDK compatibility and dependencies.
            Use --scan only if it is safe to share build metadata externally.
            Docs: https://docs.gradle.org/current/userguide/troubleshooting.html
            """)
    };

    public static void main(String[] args) {
        boolean color = System.console() != null && System.getenv("NO_COLOR") == null
                && !"dumb".equals(System.getenv("TERM"));
        int status = run(args, new InputStreamReader(System.in), new PrintWriter(System.out, true), color);
        if (status != 0) System.exit(status);
    }

    static int run(String[] args, Reader input, PrintWriter out, boolean color) {
        int start = 0;
        while (start < args.length && (args[start].equals("--plain") || args[start].equals("--color"))) {
            color = args[start++].equals("--color");
        }
        if (start == args.length) return interactive(input, out, color);
        String command = args[start];
        if (command.equals("--help") || command.equals("help")) {
            usage(out); return 0;
        }
        if (command.equals("topics")) { menu(out, color); return 0; }
        if (command.equals("ask")) {
            if (start + 1 == args.length) { usage(out); return 2; }
            return answer(String.join(" ", Arrays.copyOfRange(args, start + 1, args.length)), out, color);
        }
        if (start + 1 == args.length && !command.startsWith("--")) return answer(command, out, color);
        usage(out); return 2;
    }

    private static int interactive(Reader input, PrintWriter out, boolean color) {
        out.println(paint("╔══ MY LOVELY GRADLE ══╗", "1;36", color));
        out.println("Your friendly build companion. Type a number, a question, or quit.");
        menu(out, color);
        // Do not close caller-owned input (including System.in).
        Scanner scanner = new Scanner(input);
        while (true) {
            out.print(paint("❯ ", "1;36", color)); out.flush();
            if (!scanner.hasNextLine()) return 0;
            String question = scanner.nextLine().strip();
            if (question.equalsIgnoreCase("quit") || question.equalsIgnoreCase("exit")) return 0;
            if (question.isBlank()) continue;
            if (question.equalsIgnoreCase("topics")) menu(out, color);
            else answer(question, out, color);
        }
    }

    private static void usage(PrintWriter out) {
        out.println("Usage: my-lovely-gradle [--plain|--color] [topics|ask QUESTION|TOPIC|--help]");
        out.println("No command starts an interactive session. Exit codes: 0 success, 2 unknown question or usage error.");
    }

    private static void menu(PrintWriter out, boolean color) {
        for (int i = 0; i < TOPICS.length; i++) {
            Topic topic = TOPICS[i];
            out.println(paint(String.format("%2d. %-20s", i + 1, topic.id()), "33", color) + " " + topic.title());
        }
    }

    private static int answer(String question, PrintWriter out, boolean color) {
        String query = question.strip().toLowerCase(Locale.ROOT);
        Topic topic = find(query);
        if (topic == null) {
            out.println("No matching topic. Use 'topics' or ask about a listed Gradle capability.");
            return 2;
        }
        out.println(paint("◆ " + topic.title(), "1;32", color));
        out.print(topic.answer()); out.flush();
        return 0;
    }

    private static Topic find(String query) {
        for (int i = 0; i < TOPICS.length; i++) {
            if (query.equals(TOPICS[i].id()) || query.equals(Integer.toString(i + 1))) return TOPICS[i];
        }
        // Specific topics must win over generic words such as build or cache.
        int[] priority = {9, 6, 4, 8, 7, 5, 3, 1, 0, 2};
        for (int i : priority) {
            Topic topic = TOPICS[i];
            if (Pattern.compile("\\b(?:" + topic.keywords() + ")\\b").matcher(query).find()) return topic;
        }
        return null;
    }

    private static String paint(String value, String code, boolean color) {
        return color ? "\u001b[" + code + "m" + value + "\u001b[0m" : value;
    }
}
