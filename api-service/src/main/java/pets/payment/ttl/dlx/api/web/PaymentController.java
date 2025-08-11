package pets.payment.ttl.dlx.api.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pets.payment.ttl.dlx.api.messaging.PaymentTimerProducer;
import pets.payment.ttl.dlx.api.service.PaymentStore;
import pets.payment.ttl.dlx.common.model.Payment;
import pets.payment.ttl.dlx.common.model.PaymentStatus;

import java.util.UUID;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentStore store;
    private final PaymentTimerProducer timer;

    @PostMapping
    public ResponseEntity<Payment> create(@RequestBody CreatePayment req) {
        String id = UUID.randomUUID().toString();
        Payment payment = new Payment(id, req.amount(), PaymentStatus.PENDING);

        store.save(payment);

        timer.scheduleExpire(id);

        return ResponseEntity.ok(payment);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<Payment> confirm(@PathVariable String id) {
        Payment payment = store.get(id);
        if (payment == null) {
            return ResponseEntity.notFound().build();
        }

        if (payment.getStatus() == PaymentStatus.PENDING) {
            payment = store.setStatus(id, PaymentStatus.CONFIRMED);
        }

        return ResponseEntity.ok(payment);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Payment> cancel(@PathVariable String id) {
        Payment payment = store.get(id);
        if (payment == null) {
            return ResponseEntity.notFound().build();
        }

        if (payment.getStatus() == PaymentStatus.PENDING) {
            payment = store.setStatus(id, PaymentStatus.CANCELLED);
        }

        return ResponseEntity.ok(payment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> get(@PathVariable String id) {
        Payment payment = store.get(id);
        return payment == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(payment);
    }

    public record CreatePayment(long amount) {
    }
}
