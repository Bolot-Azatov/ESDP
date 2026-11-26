package org.test.esdp.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;
import org.test.esdp.model.User;
import org.test.esdp.repository.OrderEventRepository;
import org.test.esdp.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderEventServiceImplTest {

    @Mock
    private OrderEventRepository orderEventRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private OrderEventServiceImpl service;

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private Order order() {
        Order order = new Order();
        order.setId(15L);
        return order;
    }

    @Test
    void recordSavesEventWithCurrentAdmin() {
        User admin = new User();
        admin.setEmail("admin@test.local");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@test.local", "x", AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
        when(userRepository.findByEmail("admin@test.local")).thenReturn(Optional.of(admin));
        Order order = order();

        service.record(order, OrderEvent.Action.PAID, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, "оплачен");

        ArgumentCaptor<OrderEvent> captor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(orderEventRepository).save(captor.capture());
        OrderEvent event = captor.getValue();
        assertSame(order, event.getOrder());
        assertEquals(OrderEvent.Action.PAID, event.getAction());
        assertEquals(Order.OrderStatus.PENDING, event.getOldStatus());
        assertEquals(Order.OrderStatus.PAID, event.getNewStatus());
        assertSame(admin, event.getActor());
        assertEquals("оплачен", event.getComment());
    }

    @Test
    void recordWithoutLoginHasNoActor() {
        service.record(order(), OrderEvent.Action.CREATED, null, Order.OrderStatus.PENDING, null);

        ArgumentCaptor<OrderEvent> captor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(orderEventRepository).save(captor.capture());
        assertNull(captor.getValue().getActor());
        verifyNoInteractions(userRepository);
    }

    @Test
    void anonymousUserIsNotActor() {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken("key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        service.recordFailure(15L, "ошибка оплаты");

        verifyNoInteractions(userRepository, orderEventRepository);
    }

    @Test
    void historyComesFromRepository() {
        List<OrderEvent> events = List.of(new OrderEvent());
        when(orderEventRepository.findByOrderIdOrderByCreatedAtAsc(15L)).thenReturn(events);

        assertSame(events, service.getHistory(15L));
    }
}
