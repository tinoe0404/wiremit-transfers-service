package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.domain.Transfer;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> create(@Valid @RequestBody CreateTransferRequest request) {
        Transfer created = service.create(request.customerId(), request.recipientId(), request.amount());
        return ResponseEntity
                .created(URI.create("/transfers/" + created.id()))
                .body(TransferResponse.from(created));
    }

    @GetMapping("/transfers/{id}")
    public TransferResponse get(@PathVariable long id) {
        return TransferResponse.from(service.get(id));
    }

    @PatchMapping("/transfers/{id}/cancel")
    public TransferResponse cancel(@PathVariable long id) {
        return TransferResponse.from(service.cancel(id));
    }

    @GetMapping("/customers/{id}/transfers")
    public List<TransferResponse> listForCustomer(
            @PathVariable long id,
            @RequestParam(required = false) String status
    ) {
        return service.listForCustomer(id, status).stream()
                .map(TransferResponse::from)
                .toList();
    }
}
