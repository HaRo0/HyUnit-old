package net.haro0.hytale.hyunit;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.events.AddWorldEvent;
import lombok.Getter;
import lombok.SneakyThrows;
import net.haro0.hytale.hyunit.commands.HyUnitCommand;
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

        getEventRegistry().registerGlobal(AddWorldEvent.class, event -> {
            var w = event.getWorld();
            if (w.getName().startsWith("HyUnit")) {
                // Pause automatic ticking for HyUnit instances
                //w.hyunitSetTickEnabled(false);
                //w.ignorePause = true; // Allow manual ticking even when paused
                System.out.println("[HyUnit] Paused ticks for world: " + w.getName());
                System.out.println("[HyUnit] Paused ticks for world: " + w.getName());
            }
        });

        System.out.println("[HyUnit] Initialized! Use /hyunit list to see registered tests.");
        System.out.println("[HyUnit] Use /hyunit run to execute all tests.");
    }

}
