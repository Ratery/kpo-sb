package org.springframework.context;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class SimpleApplicationContext implements AutoCloseable {

    private final Map<BeanKey, BeanDefinition> beanDefinitions = new HashMap<>();
    private final Map<BeanKey, Object> singletons = new HashMap<>();
    private final Map<Class<?>, Object> assignableSingletons = new HashMap<>();
    private final Set<BeanKey> beansInCreation = new HashSet<>();

    public SimpleApplicationContext(Class<?>... configurationClasses) {
        for (Class<?> configurationClass : configurationClasses) {
            registerConfiguration(configurationClass);
        }
    }

    public <T> T getBean(Class<T> type) {
        Object bean = resolveBean(BeanKey.from(type));
        if (bean == null) {
            throw new IllegalStateException("No bean found for type " + type.getName());
        }
        return type.cast(bean);
    }

    public Object getBean(Type type) {
        BeanKey requestedKey = BeanKey.from(type);
        Object bean = resolveBean(requestedKey);
        if (bean == null) {
            throw new IllegalStateException("No bean found for type " + type.getTypeName());
        }
        return bean;
    }

    private Object resolveBean(BeanKey requestedKey) {
        Object direct = singletons.get(requestedKey);
        if (direct != null) {
            return direct;
        }

        Object assignable = null;
        if (!requestedKey.hasGenerics()) {
            assignable = assignableSingletons.get(requestedKey.rawType());
        }
        if (assignable != null && requestedKey.matches(BeanKey.from(assignable.getClass()))) {
            return assignable;
        }

        BeanDefinition definition = beanDefinitions.get(requestedKey);
        if (definition == null) {
            definition = findDefinition(requestedKey);
        }
        if (definition == null) {
            return null;
        }
        return createSingleton(definition);
    }

    private BeanDefinition findDefinition(BeanKey requestedKey) {
        for (Map.Entry<BeanKey, BeanDefinition> entry : beanDefinitions.entrySet()) {
            if (entry.getKey().matches(requestedKey)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private Object createSingleton(BeanDefinition definition) {
        BeanKey key = definition.key();
        if (singletons.containsKey(key)) {
            return singletons.get(key);
        }
        if (!beansInCreation.add(key)) {
            throw new IllegalStateException("Circular dependency detected for bean " + key);
        }
        try {
            Method method = definition.method();
            Type[] genericParameterTypes = method.getGenericParameterTypes();
            Object[] args = new Object[genericParameterTypes.length];
            for (int i = 0; i < genericParameterTypes.length; i++) {
                args[i] = getBean(genericParameterTypes[i]);
            }
            Object bean = method.invoke(definition.configurationInstance(), args);
            registerSingleton(key, bean);
            return bean;
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Failed to create bean for method " + definition.method().getName(), e);
        } finally {
            beansInCreation.remove(key);
        }
    }

    private void registerSingleton(BeanKey key, Object bean) {
        singletons.put(key, bean);
        BeanKey rawKey = key.withoutGenerics();
        singletons.putIfAbsent(rawKey, bean);
        cacheAssignable(bean.getClass(), bean);
    }

    private void cacheAssignable(Class<?> type, Object bean) {
        Class<?> current = type;
        while (current != null && !Object.class.equals(current)) {
            assignableSingletons.putIfAbsent(current, bean);
            for (Class<?> iface : current.getInterfaces()) {
                assignableSingletons.putIfAbsent(iface, bean);
            }
            current = current.getSuperclass();
        }
    }

    private void registerConfiguration(Class<?> configurationClass) {
        if (!configurationClass.isAnnotationPresent(Configuration.class)
            && !configurationClass.isAnnotationPresent(SpringBootApplication.class)) {
            throw new IllegalArgumentException(
                "Configuration class " + configurationClass.getName()
                    + " must be annotated with @Configuration or @SpringBootApplication");
        }
        Object instance = instantiate(configurationClass);
        for (Method method : configurationClass.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(Bean.class)) {
                continue;
            }
            method.setAccessible(true);
            Bean annotation = method.getAnnotation(Bean.class);
            BeanKey key = BeanKey.from(method.getGenericReturnType());
            if (beanDefinitions.containsKey(key)) {
                throw new IllegalStateException("Duplicate bean definition for " + key);
            }
            beanDefinitions.put(key, new BeanDefinition(key, instance, method, annotation.destroyMethod()));
        }
    }

    private Object instantiate(Class<?> configurationClass) {
        try {
            Constructor<?> constructor = configurationClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(
                "Configuration class must declare a no-argument constructor: " + configurationClass.getName(), e);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Failed to instantiate configuration class " + configurationClass.getName(), e);
        }
    }

    @Override
    public void close() {
        for (BeanDefinition definition : beanDefinitions.values()) {
            if (definition.destroyMethod().isBlank()) {
                continue;
            }
            Object bean = singletons.get(definition.key());
            if (bean == null) {
                continue;
            }
            invokeDestroy(bean, definition.destroyMethod());
        }
    }

    private void invokeDestroy(Object bean, String destroyMethod) {
        try {
            Method method = bean.getClass().getMethod(destroyMethod);
            method.setAccessible(true);
            method.invoke(bean);
        } catch (NoSuchMethodException ignored) {
            // Ignore missing destroy methods to mimic Spring's lenient behaviour.
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Failed to invoke destroy method " + destroyMethod + " on bean "
                + bean.getClass().getName(), e);
        }
    }

    private record BeanDefinition(BeanKey key, Object configurationInstance, Method method, String destroyMethod) {
    }

    private static final class BeanKey {
        private final Class<?> rawType;
        private final Class<?> mapKeyType;
        private final Class<?> mapValueType;
        private final Class<?> elementType;

        private BeanKey(Class<?> rawType, Class<?> mapKeyType, Class<?> mapValueType, Class<?> elementType) {
            this.rawType = rawType;
            this.mapKeyType = mapKeyType;
            this.mapValueType = mapValueType;
            this.elementType = elementType;
        }

        static BeanKey from(Type type) {
            if (type instanceof ParameterizedType parameterizedType) {
                Class<?> raw = toClass(parameterizedType.getRawType());
                if (Map.class.isAssignableFrom(raw)) {
                    Type[] arguments = parameterizedType.getActualTypeArguments();
                    Class<?> key = toClass(arguments[0]);
                    Class<?> value = toClass(arguments[1]);
                    return new BeanKey(raw, key, value, null);
                }
                if (Iterable.class.isAssignableFrom(raw)) {
                    Type[] arguments = parameterizedType.getActualTypeArguments();
                    Class<?> element = arguments.length == 0 ? Object.class : toClass(arguments[0]);
                    return new BeanKey(raw, null, null, element);
                }
                return new BeanKey(raw, null, null, null);
            }
            if (type instanceof Class<?> clazz) {
                return new BeanKey(clazz, null, null, null);
            }
            throw new IllegalArgumentException("Unsupported type " + type.getTypeName());
        }

        private static Class<?> toClass(Type type) {
            if (type instanceof Class<?> clazz) {
                return clazz;
            }
            if (type instanceof ParameterizedType parameterizedType) {
                return toClass(parameterizedType.getRawType());
            }
            throw new IllegalArgumentException("Unsupported type argument " + type.getTypeName());
        }

        BeanKey withoutGenerics() {
            if (mapKeyType == null && mapValueType == null && elementType == null) {
                return this;
            }
            return new BeanKey(rawType, null, null, null);
        }

        Class<?> rawType() {
            return rawType;
        }

        boolean hasGenerics() {
            return mapKeyType != null || mapValueType != null || elementType != null;
        }

        boolean matches(BeanKey other) {
            if (!other.rawType.isAssignableFrom(this.rawType) && !this.rawType.isAssignableFrom(other.rawType)) {
                return false;
            }
            if (!matchesMapTypes(other)) {
                return false;
            }
            if (!matchesElementType(other)) {
                return false;
            }
            return true;
        }

        private boolean matchesMapTypes(BeanKey other) {
            if (!Map.class.isAssignableFrom(rawType) && !Map.class.isAssignableFrom(other.rawType)) {
                return true;
            }
            if (mapKeyType == null || mapValueType == null || other.mapKeyType == null || other.mapValueType == null) {
                return true;
            }
            return Objects.equals(mapKeyType, other.mapKeyType) && Objects.equals(mapValueType, other.mapValueType);
        }

        private boolean matchesElementType(BeanKey other) {
            if (!Iterable.class.isAssignableFrom(rawType) && !Iterable.class.isAssignableFrom(other.rawType)) {
                return true;
            }
            if (elementType == null || other.elementType == null) {
                return true;
            }
            return Objects.equals(elementType, other.elementType);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            BeanKey beanKey = (BeanKey) o;
            return Objects.equals(rawType, beanKey.rawType)
                && Objects.equals(mapKeyType, beanKey.mapKeyType)
                && Objects.equals(mapValueType, beanKey.mapValueType)
                && Objects.equals(elementType, beanKey.elementType);
        }

        @Override
        public int hashCode() {
            return Objects.hash(rawType, mapKeyType, mapValueType, elementType);
        }

        @Override
        public String toString() {
            return "BeanKey{"
                + "rawType=" + rawType
                + ", mapKeyType=" + mapKeyType
                + ", mapValueType=" + mapValueType
                + ", elementType=" + elementType
                + '}';
        }
    }
}
