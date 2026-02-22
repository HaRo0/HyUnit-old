package net.haro0.hytale.hyunit;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import net.haro0.hytale.hyunit.commands.HyUnitCommand;
import net.haro0.hytale.hyunit.examples.ExampleTests;
import net.haro0.hytale.hyunit.tests.TestRegistry;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class HyUnitPlugin extends JavaPlugin {

    private static HyUnitPlugin instance;

    public HyUnitPlugin(@NonNullDecl JavaPluginInit init) {
        super(init);
        instance = this;
    }

    @Override
    public void setup() {
        // Register commands
        getCommandRegistry().registerCommand(new HyUnitCommand());

        // Register example tests (for demonstration)
        TestRegistry.get().registerTestClasses(this, ExampleTests.class);

        System.out.println("[HyUnit] Initialized! Use /hyunit list to see registered tests.");
        System.out.println("[HyUnit] Use /hyunit run to execute all tests.");
    }

    public static HyUnitPlugin getInstance() {
        return instance;
    }
}
