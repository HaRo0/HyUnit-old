package net.haro0.hytale.hyunit.commands;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.buildertool.config.args.StringArg;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.ArgWrapper;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import net.haro0.hytale.hyunit.tests.TestRegistry;
import net.haro0.hytale.hyunit.tests.runner.RunOptions;
import net.haro0.hytale.hyunit.tests.runner.TestExecutionReport;
import net.haro0.hytale.hyunit.tests.runner.TestRunner;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import java.util.concurrent.CompletableFuture;

public class RunCommand extends AbstractCommand {

    private final OptionalArg<String> nameArg = withOptionalArg("name", "Run only tests with a name that contains this string", ArgTypes.STRING);
    private final FlagArg failedFlag = withFlagArg("failed", "Run only failed tests");
    private final FlagArg noInstanceFlag = withFlagArg("noinstance", "Run all tests that dont create a new instance");
    private final FlagArg serialFlag = withFlagArg("serial", "Run tests in series instead of in parallel");



    public RunCommand() {
        super("run", "");
        requirePermission("hyunit");
    }

    @NullableDecl
    @Override
    protected CompletableFuture<Void> execute(@NonNullDecl CommandContext commandContext) {

        var name = nameArg.get(commandContext);
        var fails = failedFlag.get(commandContext);
        var noInstance = noInstanceFlag.get(commandContext);
        var serial = serialFlag.get(commandContext);

        // Build options string for display
        StringBuilder optionsStr = new StringBuilder();
        if (fails) optionsStr.append("[FAILED] ");
        if (noInstance) optionsStr.append("[NOINSTANCE] ");
        if (serial) optionsStr.append("[SERIAL] ");
        if (name != null && !name.isEmpty()) optionsStr.append("[NAME: ").append(name).append("] ");

        commandContext.sendMessage(Message.raw("Running tests with options: " +
            (optionsStr.length() > 0 ? optionsStr.toString() : "[ALL]")));

        // Build run options
        RunOptions options = RunOptions.builder()
            .nameFilter(name)
            .onlyFailed(fails)
            .noInstance(noInstance)
            .serial(serial)
            .build();

        // Execute tests asynchronously
        return CompletableFuture.runAsync(() -> {
            try {
                // Get all registered tests
                var allTests = TestRegistry.get().getAllTestCases();

                if (allTests.isEmpty()) {
                    commandContext.sendMessage(Message.raw("No tests found! Register tests with TestRegistry.get().registerTestClasses()"));
                    return;
                }

                commandContext.sendMessage(Message.raw("Found " + allTests.size() + " test(s). Starting execution..."));

                // Create and run test runner
                TestRunner runner = new TestRunner(HytaleServer.get());
                var t = new Thread(() -> {
                    TestExecutionReport report = runner.runTests(allTests, options);

                    // Send results
                    commandContext.sendMessage(Message.raw("\n" + report.getDetailedReport()));

                    // Shutdown runner
                    runner.shutdown();
                });
                t.start();


            } catch (Exception e) {
                commandContext.sendMessage(Message.raw("Error running tests: " + e.getMessage()));
                e.printStackTrace();
            }
        });
    }
}

