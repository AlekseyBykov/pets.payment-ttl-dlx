package pets.payment.ttl.dlx.api.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pets.payment.ttl.dlx.common.mq.RabbitNames;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {

    // Delay queue with TTL + DLX redirection
    @Bean
    public Queue paymentDelayQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-message-ttl", RabbitNames.TTL_MILLIS_15_MIN);
        args.put("x-dead-letter-exchange", RabbitNames.DLX_EXCHANGE);
        args.put("x-dead-letter-routing-key", RabbitNames.DLX_ROUTING_KEY);

        return new Queue(RabbitNames.DELAY_QUEUE, true, false, false, args);
    }

    // DLX + DLQ (also declared here so worker can start after api-service)
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(RabbitNames.DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue(RabbitNames.DLQ, true);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(dlxExchange())
                .with(RabbitNames.DLX_ROUTING_KEY);
    }

    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory cf) {
        RabbitAdmin admin = new RabbitAdmin(cf);
        admin.setAutoStartup(true);
        return admin;
    }

    @Bean
    public ApplicationRunner declareOnStartup(AmqpAdmin admin) {
        return args -> admin.initialize();
    }

    @Bean
    public Declarables topology() {
        return new Declarables(
                dlxExchange(),
                deadLetterQueue(),
                dlqBinding(),
                paymentDelayQueue()
        );
    }
}
