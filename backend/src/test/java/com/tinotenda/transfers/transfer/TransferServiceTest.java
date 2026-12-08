package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.customer.CustomerRepository;
import com.tinotenda.transfers.domain.ConflictException;
import com.tinotenda.transfers.domain.FeePolicy;
import com.tinotenda.transfers.domain.InvalidTransferException;
import com.tinotenda.transfers.domain.NotFoundException;
import com.tinotenda.transfers.domain.Transfer;
import com.tinotenda.transfers.domain.TransferStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transfers;

    @Mock
    private CustomerRepository customers;

    private TransferService service;

    @BeforeEach
    void setUp() {
        service = new TransferService(transfers, customers, new FeePolicy());
    }

    @Test
    void createValidTransferSavesPendingDraftAndReturnsSaved() {
        Transfer saved = sampleTransfer(10L, TransferStatus.PENDING);
        when(customers.exists(1L)).thenReturn(true);
        when(customers.ownsRecipient(1L, 2L)).thenReturn(true);
        when(transfers.save(any(Transfer.class))).thenReturn(saved);

        Transfer result = service.create(1L, 2L, new BigDecimal("100.00"));

        assertThat(result).isEqualTo(saved);
        ArgumentCaptor<Transfer> captor = ArgumentCaptor.forClass(Transfer.class);
        verify(transfers).save(captor.capture());
        Transfer draft = captor.getValue();
        assertThat(draft.status()).isEqualTo(TransferStatus.PENDING);
        assertThat(draft.fee()).isEqualTo(new BigDecimal("3.00"));
        assertThat(draft.total()).isEqualTo(new BigDecimal("103.00"));
    }

    @Test
    void createInvalidAmountFailsFastWithoutTouchingRepositories() {
        assertThatThrownBy(() -> service.create(1L, 2L, new BigDecimal("9.99")))
                .isInstanceOf(InvalidTransferException.class);

        verifyNoInteractions(customers, transfers);
    }

    @Test
    void createUnknownCustomerThrowsAndDoesNotSave() {
        when(customers.exists(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(99L, 2L, new BigDecimal("100.00")))
                .isInstanceOf(InvalidTransferException.class);

        verify(transfers, never()).save(any());
    }

    @Test
    void createUnownedRecipientThrowsAndDoesNotSave() {
        when(customers.exists(1L)).thenReturn(true);
        when(customers.ownsRecipient(1L, 99L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(1L, 99L, new BigDecimal("100.00")))
                .isInstanceOf(InvalidTransferException.class);

        verify(transfers, never()).save(any());
    }

    @Test
    void getReturnsTransferWhenFound() {
        Transfer expected = sampleTransfer(10L, TransferStatus.PENDING);
        when(transfers.findById(10L)).thenReturn(Optional.of(expected));

        assertThat(service.get(10L)).isEqualTo(expected);
    }

    @Test
    void getThrowsNotFoundWhenMissing() {
        when(transfers.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(10L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancelReturnsCancelledTransferWhenPending() {
        Transfer cancelled = sampleTransfer(10L, TransferStatus.CANCELLED);
        when(transfers.cancelIfPending(10L)).thenReturn(Optional.of(cancelled));

        assertThat(service.cancel(10L)).isEqualTo(cancelled);
    }

    @Test
    void cancelThrowsConflictWhenAlreadyTerminal() {
        when(transfers.cancelIfPending(10L)).thenReturn(Optional.empty());
        when(transfers.findById(10L)).thenReturn(Optional.of(sampleTransfer(10L, TransferStatus.PAID)));

        assertThatThrownBy(() -> service.cancel(10L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void cancelThrowsNotFoundWhenMissing() {
        when(transfers.cancelIfPending(10L)).thenReturn(Optional.empty());
        when(transfers.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(10L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listForCustomerThrowsNotFoundForUnknownCustomer() {
        when(customers.exists(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.listForCustomer(99L, null))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listForCustomerRejectsInvalidStatus() {
        when(customers.exists(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.listForCustomer(1L, "NOPE"))
                .isInstanceOf(InvalidTransferException.class);
    }

    @Test
    void listForCustomerFiltersByStatusWhenProvided() {
        List<Transfer> expected = List.of(sampleTransfer(10L, TransferStatus.PENDING));
        when(customers.exists(1L)).thenReturn(true);
        when(transfers.findByCustomerAndStatus(1L, TransferStatus.PENDING)).thenReturn(expected);

        assertThat(service.listForCustomer(1L, "PENDING")).isEqualTo(expected);
        verify(transfers).findByCustomerAndStatus(1L, TransferStatus.PENDING);
    }

    @Test
    void listForCustomerReturnsAllWhenStatusIsNull() {
        List<Transfer> expected = List.of(sampleTransfer(10L, TransferStatus.PAID));
        when(customers.exists(1L)).thenReturn(true);
        when(transfers.findByCustomer(1L)).thenReturn(expected);

        assertThat(service.listForCustomer(1L, null)).isEqualTo(expected);
        verify(transfers).findByCustomer(1L);
    }

    private static Transfer sampleTransfer(long id, TransferStatus status) {
        return new Transfer(
                id,
                1L,
                2L,
                new BigDecimal("100.00"),
                new BigDecimal("3.00"),
                new BigDecimal("103.00"),
                status,
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }
}
