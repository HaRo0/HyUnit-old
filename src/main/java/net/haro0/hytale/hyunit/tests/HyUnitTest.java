package net.haro0.hytale.hyunit.tests;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface HyUnitTest {
    String testName();
    int spaceX() default 10;
    int spaceY() default 10;
    int spaceZ() default 10;
    int iterations() default 1;
    boolean parallel() default true;
    String instanceName();
    String generatorName();
    int fakePlayerCount() default 0;
}
