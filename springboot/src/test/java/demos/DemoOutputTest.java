package demos;

//Author @dsa.java.hub
import static org.assertj.core.api.Assertions.assertThat;

import demos.advice.ControllerAdviceDemo;
import demos.lazyloading.LazyLoadingDemo;
import demos.security.SecurityFilterChainDemo;
import demos.singleton.SingletonStateDemo;
import demos.transactional.TransactionalSelfInvocationDemo;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Runs each demo for real and checks the lines that tell its story, so ./gradlew test proves the demos still behave. */
class DemoOutputTest {

    private static String run(Runnable demo) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            demo.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void selfInvocationIgnoresTransactionalAndTheFixRollsBack() {
        String out = run(() -> TransactionalSelfInvocationDemo.main(new String[0]));
        assertThat(out).contains("inside OrderService.saveThenFail: transaction active = true");
        assertThat(out).contains("'phone' rows saved: 0");
        assertThat(out).contains("inside OrderService.saveThenFail: transaction active = false");
        assertThat(out).contains("'laptop' rows saved: 1");
        assertThat(out).contains("inside OrderWriter.saveThenFail: transaction active = true");
        assertThat(out).contains("'tablet' rows saved: 0");
    }

    @Test
    void singletonStateLeaksBetweenUsersAndTheFixKeepsThemApart() {
        String out = run(() -> SingletonStateDemo.main(new String[0]));
        assertThat(out).contains("same CartService instance every time: true");
        assertThat(out).contains("Ben's cart:  [phone, book]");
        assertThat(out).contains("Ben's cart:  [book]");
        assertThat(out).contains("Asha's cart: [phone]");
    }

    @Test
    void lazyCollectionFailsOutsideTheTransactionAndBothFixesWork() {
        String out = run(() -> LazyLoadingDemo.main(new String[0]));
        assertThat(out).contains("LazyInitializationException");
        assertThat(out).contains("FIX 1");
        assertThat(out).contains("FIX 2");
        assertThat(out).contains("Cy has 3 books");
    }

    @Test
    void oneControllerAdviceGivesEveryErrorTheSameShape() {
        String out = run(() -> ControllerAdviceDemo.main(new String[0]));
        assertThat(out).contains("/plain/users/99        -> 500");
        assertThat(out).contains("/advised/users/99      -> 404");
        assertThat(out).contains("/advised/orders/abc    -> 400");
        assertThat(out).contains("\"message\":\"something went wrong\"");
        assertThat(out).doesNotContain("internal-db-host");
    }

    @Test
    void securityFilterChainRunsInOrderAndAnswers401And403() {
        String out = run(() -> SecurityFilterChainDemo.main(new String[0]));
        // the first mention of each name is in the numbered list of filters, which is printed before any request
        int exceptionTranslation = out.indexOf("ExceptionTranslationFilter");
        int audit = out.indexOf("AuditFilter   <- our own filter");
        int authorization = out.indexOf("AuthorizationFilter");
        assertThat(exceptionTranslation).isPositive();
        assertThat(audit).isGreaterThan(exceptionTranslation);
        assertThat(authorization).isGreaterThan(audit);
        assertThat(out).contains("-> 401");
        assertThat(out).contains("-> 403");
        assertThat(out).contains("private page for ben");
    }
}
