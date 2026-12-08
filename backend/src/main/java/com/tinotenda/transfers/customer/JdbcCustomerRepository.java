package com.tinotenda.transfers.customer;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCustomerRepository implements CustomerRepository {

    private final JdbcClient jdbc;

    public JdbcCustomerRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean exists(long id) {
        Boolean found = jdbc.sql("SELECT EXISTS (SELECT 1 FROM customers WHERE id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
        return Boolean.TRUE.equals(found);
    }

    @Override
    public boolean ownsRecipient(long customerId, long recipientId) {
        Boolean owned = jdbc.sql(
                        "SELECT EXISTS (SELECT 1 FROM recipients WHERE id = :recipientId AND customer_id = :customerId)"
                )
                .param("recipientId", recipientId)
                .param("customerId", customerId)
                .query(Boolean.class)
                .single();
        return Boolean.TRUE.equals(owned);
    }
}
