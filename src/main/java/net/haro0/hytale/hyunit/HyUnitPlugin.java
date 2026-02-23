package net.haro0.hytale.hyunit;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.events.AddWorldEvent;
import lombok.Getter;
import lombok.SneakyThrows;
import net.haro0.hytale.hyunit.commands.HyUnitCommand;
import net.haro0.hytale.hyunit.tests.TestRegistry;
import net.haro0.hytale.hyunit.tests.examples.ExampleTests;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class HyUnitPlugin extends JavaPlugin {

    @Getter
    private static HyUnitPlugin instance;

    public HyUnitPlugin(@NonNullDecl JavaPluginInit init) {
        super(init);
        instance = this;
    }

    @Override
    @SneakyThrows
    public void setup() {
        // Register commands
        getCommandRegistry().registerCommand(new HyUnitCommand());

        TestRegistry.get().registerTestClasses(this, ExampleTests.class);

        System.out.println("[HyUnit] Initialized! Use /hyunit list to see registered tests.");
        System.out.println("[HyUnit] Use /hyunit run to execute all tests.");
    }

}
