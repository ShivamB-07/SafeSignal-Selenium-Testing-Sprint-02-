package com.safesignal.tests;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metadata annotation linking each TestNG test method to its Test Case ID,
 * module, scenario, preconditions, test steps, and expected result.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface TestMeta {
    String id();
    String module();
    String title();
    String preconditions() default "SafeSignal deployed web app is reachable in Chrome";
    String steps() default "";
    String testData() default "N/A";
    String expected();
}
