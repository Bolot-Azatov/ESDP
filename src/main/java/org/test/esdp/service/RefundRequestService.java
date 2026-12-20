package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.RefundGraceView;
import org.test.esdp.model.Order;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Map;

public interface RefundRequestService {

    /** Заказ ученика; чужой или несуществующий — 404. */
    Order getOwnOrder(User student, Long orderId);

    RefundRequest create(User student, Long orderId, String reason);

    List<RefundRequest> getHistory(Order order);

    boolean canRequest(Order order, List<RefundRequest> history);

    /** Последняя заявка по каждому заказу ученика, ключ — id заказа. */
    Map<Long, RefundRequest> getLatestByOrder(User student);

    Page<RefundRequest> getPage(RefundRequest.Status status, int page, int size);

    RefundRequest get(Long id);

    void approve(Long id, User admin, String comment);

    void reject(Long id, User admin, String comment);

    RefundGraceView checkGrace(Order order);
}
