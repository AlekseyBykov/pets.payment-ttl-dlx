package pets.payment.ttl.dlx.api.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import pets.payment.ttl.dlx.common.mq.RabbitNames;

@Component
@RequiredArgsConstructor
public class PaymentTimerProducer {

    private final RabbitTemplate rabbit;

    public void scheduleExpire(String paymentId) {
        // Send directly to the delay queue (TTL set at queue level)
        rabbit.convertAndSend("", RabbitNames.DELAY_QUEUE, paymentId);
    }
}
