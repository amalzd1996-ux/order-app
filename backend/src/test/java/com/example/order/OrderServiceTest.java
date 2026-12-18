package com.example.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    PaymentGateway gateway;

    OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(gateway);
    }

    @Test
    void successfulCheckout_returnsPaidAndCorrectTotal() {
        when(gateway.charge("C-1", 60.0)).thenReturn(true);
        Order order = service.checkout("C-1", 2, 30.0);
        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 60.0);
    }

    @Test
    void declinedPayment_returnsFailed() {
        when(gateway.charge("C-1", 60.0)).thenReturn(false);
        Order order = service.checkout("C-1", 2, 30.0);
        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge("C-1", 60.0);
    }

    @Test
    void nullCustomerId_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(null, 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void blankCustomerId_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("  ", 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void quantityZero_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 0, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantity_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", -1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void unitPriceZero_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 1, 0.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeUnitPrice_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 1, -5.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalExactly100_hasNoDiscount() {
    	when(gateway.charge(eq("C-1"), anyDouble())).thenReturn(true);
        Order order = service.checkout("C-1", 1, 100.0);
        assertEquals(100.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 100.0);
    }

    @Test
    void subtotalJustAbove100_gets10PercentDiscount() {
        when(gateway.charge(eq("C-1"), anyDouble())).thenReturn(true);
        Order order = service.checkout("C-1", 1, 100.01);
        assertEquals(90.009, order.getTotal(), 0.001);
        verify(gateway).charge(eq("C-1"), eq(order.getTotal()));
    }
}