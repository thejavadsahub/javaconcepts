package demos.transactional;

//Author @dsa.java.hub
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * THE FIX: the @Transactional method lives in a different bean. When OrderService calls
 * orderWriter.saveThenFail(...), the call goes through the Spring proxy of OrderWriter, and the proxy starts the transaction.
 */
@Service
public class OrderWriter {

    private final OrderRowRepository repository;

    public OrderWriter(OrderRowRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveThenFail(String item) {
        System.out.println("   inside OrderWriter.saveThenFail: transaction active = "
                + TransactionSynchronizationManager.isActualTransactionActive());
        repository.save(new OrderRow(item));
        throw new IllegalStateException("payment failed");
    }
}
