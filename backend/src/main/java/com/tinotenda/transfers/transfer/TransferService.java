package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.customer.CustomerRepository;
import com.tinotenda.transfers.domain.ConflictException;
import com.tinotenda.transfers.domain.FeePolicy;
import com.tinotenda.transfers.domain.InvalidTransferException;
import com.tinotenda.transfers.domain.NotFoundException;
import com.tinotenda.transfers.domain.Transfer;
import com.tinotenda.transfers.domain.TransferStatus;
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
        Transfer draft = Transfer.newPending(customerId, recipientId, amount, policy);
        if (!customers.exists(customerId)) {
            throw new InvalidTransferException("Customer " + customerId + " does not exist");
        }
        if (!customers.ownsRecipient(customerId, recipientId)) {
            throw new InvalidTransferException(
                    "Recipient " + recipientId + " does not belong to customer " + customerId
            );
        }
        return transfers.save(draft);
    }

    public Transfer get(long id) {
        return transfers.findById(id)
                .orElseThrow(() -> new NotFoundException("Transfer " + id + " not found"));
    }

    public Transfer cancel(long id) {
        // Single conditional UPDATE makes cancel atomic.
        return transfers.cancelIfPending(id)
                .orElseThrow(() -> transfers.findById(id).isPresent()
                        ? new ConflictException("Only PENDING transfers can be cancelled")
                        : new NotFoundException("Transfer " + id + " not found"));
    }

    public List<Transfer> listForCustomer(long customerId, String status) {
        TransferStatus parsed = status == null ? null : TransferStatus.parse(status);
        if (!customers.exists(customerId)) {
            throw new NotFoundException("Customer " + customerId + " not found");
        }
        return parsed == null
                ? transfers.findByCustomer(customerId)
                : transfers.findByCustomerAndStatus(customerId, parsed);
    }
}
