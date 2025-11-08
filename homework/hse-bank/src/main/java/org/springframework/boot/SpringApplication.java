package org.springframework.boot;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.SimpleApplicationContext;

import java.lang.reflect.Constructor;

public final class SpringApplication {

    private SpringApplication() {
    }

    public static Object run(Class<?> primarySource, String... args) {
        if (!CommandLineRunner.class.isAssignableFrom(primarySource)) {
            throw new IllegalArgumentException("Primary source must implement CommandLineRunner");
        }

        SpringBootApplication annotation = primarySource.getAnnotation(SpringBootApplication.class);
        Class<?>[] configurationClasses = annotation == null ? new Class<?>[0] : annotation.classes();
        if (configurationClasses.length == 0) {
            configurationClasses = new Class<?>[]{primarySource};
        }

        try {
            try (SimpleApplicationContext context = new SimpleApplicationContext(configurationClasses)) {
                Constructor<?> targetConstructor = findConstructor(primarySource);
                Object[] constructorArgs = resolveConstructorArgs(targetConstructor.getGenericParameterTypes(), context);
                CommandLineRunner runner = (CommandLineRunner) targetConstructor.newInstance(constructorArgs);
                runner.run(args);
                return runner;
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to bootstrap application", e);
        }
    }

    private static Constructor<?> findConstructor(Class<?> primarySource) {
        Constructor<?>[] constructors = primarySource.getConstructors();
        if (constructors.length == 0) {
            throw new IllegalArgumentException("Primary source must have a public constructor");
        }
        if (constructors.length == 1) {
            return constructors[0];
        }
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() > 0) {
                return constructor;
            }
        }
        return constructors[0];
    }

    private static Object[] resolveConstructorArgs(java.lang.reflect.Type[] genericParameterTypes,
                                                   SimpleApplicationContext context) {
        Object[] args = new Object[genericParameterTypes.length];
        for (int i = 0; i < genericParameterTypes.length; i++) {
            args[i] = context.getBean(genericParameterTypes[i]);
        }
        return args;
    }
}
