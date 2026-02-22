package net.haro0.hytale.hyunit.tests;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TestRegistry {

    private static final TestRegistry INSTANCE = new TestRegistry();

    public static TestRegistry get() {
        return INSTANCE;
    }

    private final Map<String,Set<TestCase>> testCases = new ConcurrentHashMap<>();
    private final Map<String,Set<Class<?>>> classes = new ConcurrentHashMap<>();
    private final Map<String,Set<Object>> instances = new ConcurrentHashMap<>();

    public void registerTestCases(JavaPlugin plugin, Collection<TestCase> cases){

        if(!testCases.containsKey(plugin.getName())){
            testCases.put(plugin.getName(), new HashSet<>());
        }
        testCases.get(plugin.getName()).addAll(cases);
    }

    public void registerTestCases(JavaPlugin plugin, TestCase... cases){
        registerTestCases(plugin, Arrays.asList(cases));
    }

    public void registerTestClasses(JavaPlugin plugin, Collection<Class<?>> classes){

        if(!this.classes.containsKey(plugin.getName())){
            this.classes.put(plugin.getName(), new HashSet<>());
        }
        this.classes.get(plugin.getName()).addAll(classes);
    }

    public void registerTestClasses(JavaPlugin plugin, Class<?>... classes){
        registerTestClasses(plugin, Arrays.asList(classes));
    }

    public void registerTestInstances(JavaPlugin plugin, Collection<Object> instances){

        if(!this.instances.containsKey(plugin.getName())){
            this.instances.put(plugin.getName(), new HashSet<>());
        }
        this.instances.get(plugin.getName()).addAll(instances);
    }

    public void registerTestInstances(JavaPlugin plugin, Object... instances){
        registerTestInstances(plugin, Arrays.asList(instances));
    }

    /**
     * Get all test cases for a plugin.
     */
    public Collection<TestCase> getTestCases(String pluginName) {
        var tests = new ArrayList<TestCase>();

        // Add directly registered test cases
        if (testCases.containsKey(pluginName)) {
            tests.addAll(testCases.get(pluginName));
        }

        // Convert registered classes to test cases
        if (classes.containsKey(pluginName)) {
            for (Class<?> clazz : classes.get(pluginName)) {
                tests.addAll(convertClassToTestCases(clazz, pluginName));
            }
        }

        // Convert registered instances to test cases
        if (instances.containsKey(pluginName)) {
            for (Object instance : instances.get(pluginName)) {
                tests.addAll(convertInstanceToTestCases(instance, pluginName));
            }
        }

        return tests;
    }

    /**
     * Get all test cases from all plugins.
     */
    public Collection<TestCase> getAllTestCases() {
        var allTests = new ArrayList<TestCase>();

        // Collect from all plugins
        Set<String> allPlugins = new HashSet<>();
        allPlugins.addAll(testCases.keySet());
        allPlugins.addAll(classes.keySet());
        allPlugins.addAll(instances.keySet());

        for (String pluginName : allPlugins) {
            allTests.addAll(getTestCases(pluginName));
        }

        return allTests;
    }

    /**
     * Get all registered plugin names.
     */
    public Set<String> getRegisteredPlugins() {
        Set<String> plugins = new HashSet<>();
        plugins.addAll(testCases.keySet());
        plugins.addAll(classes.keySet());
        plugins.addAll(instances.keySet());
        return plugins;
    }

    private Collection<TestCase> convertClassToTestCases(Class<?> clazz, String pluginName){
        try {
            var instance = clazz.getDeclaredConstructor().newInstance();
            return convertInstanceToTestCases(instance, pluginName);
        } catch (Throwable e) {
            System.err.println("Failed to instantiate test class " + clazz.getName() + ": " + e.getMessage());
            return List.of();
        }
    }

    private Collection<TestCase> convertInstanceToTestCases(Object instance, String pluginName){
        var testCases = new ArrayList<TestCase>();
        for(var method : instance.getClass().getDeclaredMethods()){
            if(method.isAnnotationPresent(HyUnitTest.class)){
                var annotation = method.getAnnotation(HyUnitTest.class);
                testCases.add(new TestCaseWrapper(instance, method, annotation, pluginName));
            }
        }
        return testCases;
    }
}
