package com.tinotenda.transfers.customer;

public interface CustomerRepository {

    boolean exists(long id);

    boolean ownsRecipient(long customerId, long recipientId);
}
