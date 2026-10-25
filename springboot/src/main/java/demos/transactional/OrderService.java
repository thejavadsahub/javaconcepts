package demos.transactional;

//Author @dsa.java.hub
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Spring adds @Transactional behaviour by wrapping the bean in a PROXY. A call from another bean goes
 * through the proxy, which opens and closes the transaction. A call from one method of this class to another
 * method of the same class is just "this.method()": it never touches the proxy, so the annotation is ignored.
 */
@Service
public class OrderService {

    private final OrderRowRepository repository;
    private final OrderWriter writer;

    public OrderService(OrderRowRepository repository, OrderWriter writer) {
        this.repository = repository;
        this.writer = writer;
    }

    @Transactional
    public void saveThenFail(String item) {
        System.out.println("   inside OrderService.saveThenFail: transaction active = "
                + TransactionSynchronizationManager.isActualTransactionActive());
        repository.save(new OrderRow(item));
        throw new IllegalStateException("payment failed");
    }

    /** BUG: calls saveThenFail on "this", so the proxy is skipped and @Transactional does nothing. */
    public void placeOrder(String item) {
        saveThenFail(item);
    }

    /** FIX: the transactional method is on another bean, so the call goes through that bean's proxy. */
    public void placeOrderFixed(String item) {
        writer.saveThenFail(item);
    }
}
