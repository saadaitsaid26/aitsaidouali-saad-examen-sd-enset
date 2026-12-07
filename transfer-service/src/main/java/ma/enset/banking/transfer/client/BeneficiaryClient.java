package ma.enset.banking.transfer.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class BeneficiaryClient {

    private final RestClient restClient;

    public BeneficiaryClient(RestClient.Builder builder,
                             @Value("${beneficiary.service.url:http://localhost:8081}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public boolean exists(String beneficiaryId) {
        try {
            restClient.get()
                    .uri("/queries/beneficiaries/{id}", beneficiaryId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound exception) {
            return false;
        }
    }
}
