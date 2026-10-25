package spring;

//Author @dsa.java.hub
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Dependency injection / IoC in Spring.
 *
 * This file models what Spring does. It is a tiny IoC container, the idea behind Spring's
 * ApplicationContext: it creates the beans and injects them through the constructor, so
 * OrderService never calls "new" for its dependencies. That is why the same OrderService class gets
 * the MySQL repository in production and a mock repository in a test.
 */
public class DependencyInjectionDemo {

    interface OrderRepo {
        String save(String order);
    }

    static class MySqlRepo implements OrderRepo {
        public String save(String order) {
            return order + " saved to MySQL";
        }
    }

    static class MockRepo implements OrderRepo {
        public String save(String order) {
            return order + " saved to MOCK (test)";
        }
    }

    static class EmailSender {
        String send(String order) {
            return "email sent for " + order;
        }
    }

    /** Its dependencies are handed in through the constructor (constructor injection). */
    static class OrderService {
        final OrderRepo repo;
        final EmailSender mail;

        OrderService(OrderRepo repo, EmailSender mail) {
            this.repo = repo;
            this.mail = mail;
        }

        String place(String order) {
            return repo.save(order) + ", " + mail.send(order);
        }
    }

    /** For comparison: the same service with its dependencies hard-wired, so it can never use a mock. */
    static class HardWiredOrderService {
        final OrderRepo repo = new MySqlRepo();
        final EmailSender mail = new EmailSender();

        String place(String order) {
            return repo.save(order) + ", " + mail.send(order);
        }
    }

    /** Creates beans on demand: reads a constructor's parameter types, creates those beans first, then calls it. */
    static class Container {
        final Map<Class<?>, Class<?>> bindings = new HashMap<>();   // interface -> chosen implementation
        final Map<Class<?>, Object> beans = new HashMap<>();        // already created beans (singleton scope)

        Container bind(Class<?> type, Class<?> implementation) {
            bindings.put(type, implementation);
            return this;
        }

        @SuppressWarnings("unchecked")
        <T> T get(Class<T> type) {
            if (beans.containsKey(type)) return (T) beans.get(type);
            try {
                Class<?> implementation = bindings.getOrDefault(type, type);
                Constructor<?> constructor = implementation.getDeclaredConstructors()[0];
                Object[] dependencies = Arrays.stream(constructor.getParameterTypes()).map(this::get).toArray();
                T bean = (T) constructor.newInstance(dependencies);
                beans.put(type, bean);                               // one shared instance per container
                return bean;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("hard-wired: " + new HardWiredOrderService().place("order#1"));

        Container prod = new Container().bind(OrderRepo.class, MySqlRepo.class);
        System.out.println("prod  DI : " + prod.get(OrderService.class).place("order#1"));

        Container test = new Container().bind(OrderRepo.class, MockRepo.class);
        System.out.println("test  DI : " + test.get(OrderService.class).place("order#2"));

        System.out.println("same bean? " + (prod.get(OrderService.class) == prod.get(OrderService.class)));
    }
}
