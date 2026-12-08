package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.domain.Transfer;
import com.tinotenda.transfers.domain.TransferStatus;

import java.util.List;
import java.util.Optional;

public interface TransferRepository {

    Transfer save(Transfer draft);

    Optional<Transfer> findById(long id);

    List<Transfer> findByCustomer(long customerId);

    List<Transfer> findByCustomerAndStatus(long customerId, TransferStatus status);

    Optional<Transfer> cancelIfPending(long id);
}
