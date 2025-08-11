package pets.payment.ttl.dlx.api.service;

import org.springframework.stereotype.Component;
import pets.payment.ttl.dlx.common.model.Payment;
import pets.payment.ttl.dlx.common.model.PaymentStatus;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PaymentStore {

    private final Map<String, Payment> db = new ConcurrentHashMap<>();

    public Payment save(Payment payment) {
        db.put(payment.getId(), payment);
        return payment;
    }

    public Payment get(String id) {
        return db.get(id);
    }

    public Payment setStatus(String id, PaymentStatus status) {
        return db.computeIfPresent(id, (k, v) -> { v.setStatus(status); return v; });
    }

    public boolean isPending(String id) {
        Payment payment = db.get(id);
        return payment != null && payment.getStatus() == PaymentStatus.PENDING;
    }
}
