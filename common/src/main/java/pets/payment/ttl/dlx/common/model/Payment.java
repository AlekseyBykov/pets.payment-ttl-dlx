package pets.payment.ttl.dlx.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    private String id;
    private long amount;
    private PaymentStatus status;
}
