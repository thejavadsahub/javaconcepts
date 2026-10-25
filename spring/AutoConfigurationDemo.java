package spring;

//Author @dsa.java.hub
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Spring Boot auto-configuration: conditions decide which beans appear.
 *
 * This file models what Spring Boot does. It uses no Spring classes: @OnClass and @OnMissingBean
 * stand in for @ConditionalOnClass and @ConditionalOnMissingBean. Boot looks at every
 * auto-configuration class and only applies it when its conditions hold:
 *   - the library class it needs is on the classpath, and
 *   - you have not already defined your own bean of that type (then Boot "backs off").
 * The classpath is partly real (Class.forName on JDK classes) and partly the set of class names a
 * spring-boot-starter-web project would add.
 */
public class AutoConfigurationDemo {

    @Retention(RetentionPolicy.RUNTIME) @interface OnClass { String value(); }

    @Retention(RetentionPolicy.RUNTIME) @interface OnMissingBean { String value(); }

    @Retention(RetentionPolicy.RUNTIME) @interface Provides { String value(); }

    @OnClass("org.apache.catalina.startup.Tomcat") @Provides("TomcatWebServer :8080")
    static class ServletWebServerFactoryAutoConfiguration { }

    @OnClass("com.fasterxml.jackson.databind.ObjectMapper") @OnMissingBean("ObjectMapper") @Provides("ObjectMapper")
    static class JacksonAutoConfiguration { }

    @OnClass("javax.sql.DataSource") @OnMissingBean("DataSource") @Provides("DataSource (Hikari)")
    static class DataSourceAutoConfiguration { }

    @OnClass("org.springframework.data.redis.core.RedisOperations") @Provides("RedisTemplate")
    static class RedisAutoConfiguration { }

    @OnClass("com.mongodb.client.MongoClient") @Provides("MongoClient")
    static class MongoAutoConfiguration { }

    /** Class names that spring-boot-starter-web would put on the classpath. */
    static final Set<String> STARTER_CLASSES = Set.of(
            "org.apache.catalina.startup.Tomcat", "com.fasterxml.jackson.databind.ObjectMapper");

    static boolean onClasspath(String className) {
        if (STARTER_CLASSES.contains(className)) return true;
        try {
            Class.forName(className);                               // real lookup, e.g. javax.sql.DataSource is in the JDK
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        Map<String, String> beans = new LinkedHashMap<>();
        beans.put("DataSource", "myDataSource (yours)");            // you defined your own DataSource bean

        List<Class<?>> autoConfigurations = List.of(
                ServletWebServerFactoryAutoConfiguration.class, JacksonAutoConfiguration.class,
                DataSourceAutoConfiguration.class, RedisAutoConfiguration.class, MongoAutoConfiguration.class);

        for (Class<?> configuration : autoConfigurations) {
            String className = configuration.getAnnotation(OnClass.class).value();
            boolean applies = onClasspath(className);
            String why = "OnClass " + className.substring(className.lastIndexOf('.') + 1) + (applies ? " yes" : " no");

            OnMissingBean missingBean = configuration.getAnnotation(OnMissingBean.class);
            if (applies && missingBean != null) {
                boolean nobodyDefinedIt = !beans.containsKey(missingBean.value());
                why += ", OnMissingBean " + missingBean.value() + (nobodyDefinedIt ? " yes" : " no (backs off)");
                applies = nobodyDefinedIt;
            }

            if (applies) {
                String provided = configuration.getAnnotation(Provides.class).value();
                beans.put(provided.split(" ")[0], provided);
            }
            System.out.printf("%-42s %-9s %s%n", configuration.getSimpleName(), applies ? "MATCHED" : "SKIPPED", why);
        }
        System.out.println("context beans: " + beans.values());
    }
}
