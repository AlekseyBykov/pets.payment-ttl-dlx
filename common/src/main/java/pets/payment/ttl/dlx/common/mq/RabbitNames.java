package pets.payment.ttl.dlx.common.mq;

public final class RabbitNames {

    private RabbitNames() {
    }

    // delay queue (TTL) -> DLX -> DLQ
    public static final String DELAY_QUEUE = "payment.confirm.delay.queue";
    public static final String DLX_EXCHANGE = "payment.dlx.exchange";
    public static final String DLX_ROUTING_KEY = "payment.expired";
    public static final String DLQ = "payment.expired.queue";

    // TTL (15 min) in ms when set at queue level
    public static final int TTL_MILLIS_15_MIN = 900_000;
}
