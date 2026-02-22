package net.haro0.hytale.hyunit.commands;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import net.haro0.hytale.hyunit.tests.TestCase;
import net.haro0.hytale.hyunit.tests.TestRegistry;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class ListCommand extends AbstractCommand {

    public ListCommand() {
        super("list", "List all registered tests");
        requirePermission("hyunit");
    }

    @NullableDecl
    @Override
    protected CompletableFuture<Void> execute(@NonNullDecl CommandContext commandContext) {

        var registry = TestRegistry.get();
        var plugins = registry.getRegisteredPlugins();

        if (plugins.isEmpty()) {
            commandContext.sendMessage(Message.raw("No tests registered yet."));
            return CompletableFuture.completedFuture(null);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("Registered Tests\n");
        sb.append("=".repeat(60)).append("\n");

        int totalTests = 0;
        for (String pluginName : plugins) {
            Collection<TestCase> tests = registry.getTestCases(pluginName);
            totalTests += tests.size();

            sb.append("\nPlugin: ").append(pluginName).append(" (").append(tests.size()).append(" tests)\n");
            sb.append("-".repeat(60)).append("\n");

            for (TestCase test : tests) {
                sb.append("  • ").append(test.getName());
                if (test.requiresInstance()) {
                    sb.append(" [INSTANCE: ").append(test.getAnnotation().instanceName()).append("]");
                }
                if (!test.isParallel()) {
                    sb.append(" [SERIAL]");
                }
                sb.append("\n");
            }
        }

        sb.append("\n").append("=".repeat(60)).append("\n");
        sb.append("Total: ").append(totalTests).append(" tests across ").append(plugins.size()).append(" plugin(s)\n");
        sb.append("=".repeat(60));

        commandContext.sendMessage(Message.raw(sb.toString()));

        return CompletableFuture.completedFuture(null);
    }
}

