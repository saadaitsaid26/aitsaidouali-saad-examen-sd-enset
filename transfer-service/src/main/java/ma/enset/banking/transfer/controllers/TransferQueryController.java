package ma.enset.banking.transfer.controllers;

import ma.enset.banking.transfer.dto.TransferResponse;
import ma.enset.banking.transfer.queries.TransferQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/queries/transfers")
public class TransferQueryController {

    private final TransferQueryService queryService;

    public TransferQueryController(TransferQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<TransferResponse> findAll() {
        return queryService.findAll();
    }

    @GetMapping("/{id}")
    public TransferResponse findById(@PathVariable String id) {
        return queryService.findById(id);
    }
}
