package ma.enset.banking.beneficiary.controllers;

import ma.enset.banking.beneficiary.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.dto.BeneficiaryCreatedResponse;
import ma.enset.banking.beneficiary.dto.CreateBeneficiaryRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/commands/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<BeneficiaryCreatedResponse> create(@RequestBody CreateBeneficiaryRequest request) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                id,
                request.firstName(),
                request.lastName(),
                request.rib(),
                request.type()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BeneficiaryCreatedResponse(id, "Bénéficiaire créé"));
    }
}
