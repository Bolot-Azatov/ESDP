package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.RevenueMonthComparison;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.model.Order;
import org.test.esdp.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RevenueServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private RevenueServiceImpl revenueService;

    @Test
    void monthlyRevenueCoversTwelveMonthsNewestFirstWithEmptyMonths() {
        YearMonth current = YearMonth.now(clock);
        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any())).thenReturn(List.of(
                paid("3500.00", "KGS", current.atDay(1).atTime(0, 0)),
                paid("1500.50", "KGS", current.atDay(1).atTime(12, 0)),
                paid("40.00", "USD", current.atDay(1).atTime(18, 0)),
                paid("2000.00", "KGS", current.minusMonths(2).atDay(15).atTime(9, 30)),
                paid("1000.00", "KGS", current.minusMonths(11).atDay(1).atTime(0, 0)),
                paid("9999.00", "KGS", current.minusMonths(12).atEndOfMonth().atTime(23, 59))
        ));

        List<RevenueMonthRow> rows = revenueService.getMonthly();

        assertEquals(12, rows.size());
        for (int i = 0; i < 12; i++) {
            assertEquals(current.minusMonths(i), rows.get(i).getMonth());
        }

        RevenueMonthRow thisMonth = rows.get(0);
        assertEquals(3, thisMonth.getOrders());
        assertEquals(Map.of("KGS", new BigDecimal("5000.50"), "USD", new BigDecimal("40.00")), thisMonth.getAmounts());

        assertEquals(0, rows.get(1).getOrders());
        assertTrue(rows.get(1).getAmounts().isEmpty());

        assertEquals(1, rows.get(2).getOrders());
        assertEquals(new BigDecimal("2000.00"), rows.get(2).getAmounts().get("KGS"));

        assertEquals(1, rows.get(11).getOrders());
        assertEquals(new BigDecimal("1000.00"), rows.get(11).getAmounts().get("KGS"));

        RevenueMonthRow total = revenueService.getTotal(rows);
        assertEquals(5, total.getOrders());
        assertEquals(Map.of("KGS", new BigDecimal("8000.50"), "USD", new BigDecimal("40.00")), total.getAmounts());
    }

    @Test
    void onlyPaidOrdersFromStartOfFirstMonthToEndOfCurrentMonthAreRequested() {
        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any())).thenReturn(List.of());

        List<RevenueMonthRow> rows = revenueService.getMonthly();

        ArgumentCaptor<LocalDateTime> from = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> to = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(orderRepository).findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), from.capture(), to.capture());

        YearMonth current = YearMonth.now(clock);
        assertEquals(current.minusMonths(11).atDay(1).atStartOfDay(), from.getValue());
        assertEquals(current.plusMonths(1).atDay(1).atStartOfDay(), to.getValue());

        assertEquals(12, rows.size());
        assertEquals(0, revenueService.getTotal(rows).getOrders());
        assertTrue(revenueService.getTotal(rows).getAmounts().isEmpty());
    }

    @Test
    void revenueUsesPaidAtEvenIfUpdatedAtIsInDifferentMonth() {
        YearMonth current = YearMonth.now(clock);
        Order order = paid("7000.00", "KGS", current.minusMonths(2).atDay(10).atTime(14, 0));
        order.setUpdatedAt(current.atDay(1).atTime(10, 0));

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any())).thenReturn(List.of(order));

        List<RevenueMonthRow> rows = revenueService.getMonthly();

        assertEquals(0, rows.get(0).getOrders());
        assertEquals(1, rows.get(2).getOrders());
        assertEquals(new BigDecimal("7000.00"), rows.get(2).getAmounts().get("KGS"));
    }

    @Test
    void firstOfDecemberThreeAmInBishkekBelongsToDecemberNotNovember() {
        Clock bishkekThreeAm = Clock.fixed(
                Instant.parse("2026-11-30T21:00:00Z"),
                ZoneId.of("Asia/Bishkek")
        );
        RevenueServiceImpl bishkekService = new RevenueServiceImpl(orderRepository, bishkekThreeAm);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()))
                .thenReturn(List.of(paid("5000.00", "KGS", LocalDateTime.of(2026, 12, 1, 3, 0))));

        List<RevenueMonthRow> rows = bishkekService.getMonthly();

        assertEquals(YearMonth.of(2026, 12), rows.get(0).getMonth());
        assertEquals(1, rows.get(0).getOrders());
        assertEquals(new BigDecimal("5000.00"), rows.get(0).getAmounts().get("KGS"));
        assertEquals(YearMonth.of(2026, 11), rows.get(1).getMonth());
        assertEquals(0, rows.get(1).getOrders());
    }

    @Test
    void monthComparisonUsesSameAmountsAsMonthlyRevenue() {
        YearMonth current = YearMonth.now(clock);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()
        )).thenReturn(List.of(
                paid("10000.00", "KGS", current.atDay(5).atTime(10, 0)),
                paid("5000.00", "KGS", current.atDay(10).atTime(11, 0)),
                paid("10000.00", "KGS", current.minusMonths(1).atDay(10).atTime(12, 0))
        ));

        RevenueMonthComparison comparison = revenueService.getMonthComparison();

        assertEquals(new BigDecimal("15000.00"), comparison.getCurrentAmounts().get("KGS"));
        assertEquals(new BigDecimal("10000.00"), comparison.getPreviousAmounts().get("KGS"));
        assertEquals(new BigDecimal("50.0"), comparison.getChangesPercent().get("KGS"));
    }

    @Test
    void previousMonthZeroDoesNotShowPercentage() {
        YearMonth current = YearMonth.now(clock);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()
        )).thenReturn(List.of(
                paid("5000.00", "KGS", current.atDay(5).atTime(10, 0))
        ));

        RevenueMonthComparison comparison = revenueService.getMonthComparison();

        assertEquals(new BigDecimal("5000.00"), comparison.getCurrentAmounts().get("KGS"));
        assertTrue(comparison.getChangesPercent().isEmpty());
    }

    @Test
    void revenueDecreaseShowsNegativePercentage() {
        YearMonth current = YearMonth.now(clock);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()
        )).thenReturn(List.of(
                paid("5000.00", "KGS", current.atDay(5).atTime(10, 0)),
                paid("10000.00", "KGS", current.minusMonths(1).atDay(5).atTime(10, 0))
        ));

        RevenueMonthComparison comparison = revenueService.getMonthComparison();

        assertEquals(new BigDecimal("-50.0"), comparison.getChangesPercent().get("KGS"));
    }

    private Order paid(String amount, String currency, LocalDateTime paidAt) {
        Order order = Order.builder()
                .amount(new BigDecimal(amount))
                .currency(currency)
                .status(Order.OrderStatus.PAID)
                .paidAt(paidAt)
                .build();
        order.setUpdatedAt(paidAt);
        return order;
    }
}