package pets.payment.ttl.dlx.worker.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pets.payment.ttl.dlx.common.mq.RabbitNames;
import pets.payment.ttl.dlx.common.model.Payment;
import pets.payment.ttl.dlx.common.model.PaymentStatus;
import pets.payment.ttl.dlx.worker.service.PaymentStoreClient;

@Component
@RequiredArgsConstructor
public class PaymentExpireListener {

    private final PaymentStoreClient client;

    @RabbitListener(queues = RabbitNames.DLQ)
    public void onExpired(String paymentId) {
        try {
            Payment payment = client.get(paymentId);
            if (payment.getStatus() == PaymentStatus.PENDING) {
                Payment cancelled = client.cancel(paymentId);
                System.out.println("[DLQ] Payment " + paymentId + " -> " + cancelled.getStatus());
            } else {
                System.out.println("[DLQ] Payment " + paymentId + " already " + payment.getStatus());
            }

        } catch (Exception e) {
            // логируем и не requeue (сообщение уже в DLQ)
            System.err.println("[DLQ] Failed to process " + paymentId + ": " + e.getMessage());
        }
    }
}
