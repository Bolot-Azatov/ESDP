package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;
import org.test.esdp.model.User;
import org.test.esdp.repository.OrderEventRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.OrderEventService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderEventServiceImpl implements OrderEventService {

    private static final Logger PAYMENTS = LoggerFactory.getLogger("PAYMENTS");

    private final OrderEventRepository orderEventRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void record(Order order, OrderEvent.Action action,
                       Order.OrderStatus oldStatus, Order.OrderStatus newStatus, String comment) {
        User actor = currentUser();
        OrderEvent event = OrderEvent.builder()
                .order(order)
                .action(action)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .actor(actor)
                .comment(comment)
                .build();
        orderEventRepository.save(event);
        PAYMENTS.info("Заказ #{} {}: {} -> {}, кто: {}{}",
                order.getId(), action,
                oldStatus != null ? oldStatus : "-",
                newStatus != null ? newStatus : "-",
                actor != null ? actor.getId() : "система",
                comment != null ? ", комментарий приложен" : "");
    }

    @Override
    public void recordFailure(Long orderId, String reason) {
        User actor = currentUser();
        PAYMENTS.warn("Заказ #{}: {}, кто: {}", orderId, reason, actor != null ? actor.getId() : "система");
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderEvent> getHistory(Long orderId) {
        return orderEventRepository.findByOrderIdOrderByCreatedAtAsc(orderId);
    }

    private User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return userRepository.findByEmail(authentication.getName()).orElse(null);
    }
}
