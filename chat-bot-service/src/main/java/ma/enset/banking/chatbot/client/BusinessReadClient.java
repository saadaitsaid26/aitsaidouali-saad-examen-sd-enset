package ma.enset.banking.chatbot.client;

import ma.enset.banking.chatbot.dto.BeneficiaryResponse;
import ma.enset.banking.chatbot.dto.TransferResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Component
public class BusinessReadClient {

    private final RestClient beneficiaryClient;
    private final RestClient transferClient;

    public BusinessReadClient(RestClient.Builder builder,
                              @Value("${beneficiary.service.url}") String beneficiaryUrl,
                              @Value("${transfer.service.url}") String transferUrl) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.beneficiaryClient = builder.clone().requestFactory(requestFactory).baseUrl(beneficiaryUrl).build();
        this.transferClient = builder.clone().requestFactory(requestFactory).baseUrl(transferUrl).build();
    }

    public List<BeneficiaryResponse> listBeneficiaries() {
        return beneficiaryClient.get().uri("/queries/beneficiaries").retrieve()
                .body(new ParameterizedTypeReference<List<BeneficiaryResponse>>() { });
    }

    public BeneficiaryResponse getBeneficiary(String id) {
        return beneficiaryClient.get().uri("/queries/beneficiaries/{id}", id).retrieve()
                .body(BeneficiaryResponse.class);
    }

    public List<TransferResponse> listTransfers() {
        return transferClient.get().uri("/queries/transfers").retrieve()
                .body(new ParameterizedTypeReference<List<TransferResponse>>() { });
    }

    public TransferResponse getTransfer(String id) {
        return transferClient.get().uri("/queries/transfers/{id}", id).retrieve()
                .body(TransferResponse.class);
    }
}
