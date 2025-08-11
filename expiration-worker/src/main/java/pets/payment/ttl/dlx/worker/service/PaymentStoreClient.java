package pets.payment.ttl.dlx.worker.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pets.payment.ttl.dlx.common.model.Payment;

@Component
@RequiredArgsConstructor
public class PaymentStoreClient {

    @Value("${BASE_URL:http://api-service:8080}")
    private String baseUrl;

    private RestClient rest;

    @PostConstruct
    void init() {
        rest = RestClient.builder().baseUrl(baseUrl).build();
    }

    public Payment get(String id) {
        return rest.get()
                .uri("/payments/{id}", id)
                .retrieve()
                .body(Payment.class);
    }

    public Payment cancel(String id) {
        return rest.post()
                .uri("/payments/{id}/cancel", id)
                .retrieve()
                .body(Payment.class);
    }
}
