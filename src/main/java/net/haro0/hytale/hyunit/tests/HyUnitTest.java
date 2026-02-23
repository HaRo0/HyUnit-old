package net.haro0.hytale.hyunit.tests;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface HyUnitTest {
    String testName() default "";
    boolean parallel() default true;
    String instanceName() default "";
    String generatorName() default "";
    int fakePlayerCount() default 0;
}
