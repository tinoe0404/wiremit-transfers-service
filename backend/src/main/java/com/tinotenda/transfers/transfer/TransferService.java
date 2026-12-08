package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.customer.CustomerRepository;
import com.tinotenda.transfers.domain.FeePolicy;
import com.tinotenda.transfers.domain.Transfer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService {

    private final TransferRepository transfers;
    private final CustomerRepository customers;
    private final FeePolicy policy;

    public TransferService(TransferRepository transfers, CustomerRepository customers, FeePolicy policy) {
        this.transfers = transfers;
        this.customers = customers;
        this.policy = policy;
    }

    public Transfer create(long customerId, long recipientId, BigDecimal amount) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Transfer get(long id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Transfer cancel(long id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Transfer> listForCustomer(long customerId, String status) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
