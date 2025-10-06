package com.example.dashboard.service.scheduler;

import com.example.dashboard.service.service.MessagePublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardDataSchedulerTest {

    @Mock
    private MessagePublisher messagePublisher;

    private DashboardDataScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new DashboardDataScheduler(messagePublisher);
    }

    @Test
    @DisplayName("시스템 메트릭 데이터를 생성하고 발행한다")
    void sendSystemMetrics_ShouldPublishData() {
        // when
        scheduler.sendSystemMetrics();

        // then
        ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagePublisher, times(1))
            .publishDashboardEvent(eq("system-metrics"), dataCaptor.capture());

        Map<String, Object> capturedData = dataCaptor.getValue();
        assertThat(capturedData).containsKeys("timestamp", "cpuUsage", "memoryUsage", "diskUsage", "networkIO");
        assertThat(capturedData.get("cpuUsage")).isInstanceOf(Integer.class);
        assertThat(capturedData.get("memoryUsage")).isInstanceOf(Integer.class);
        assertThat(capturedData.get("diskUsage")).isInstanceOf(Integer.class);
        assertThat(capturedData.get("networkIO")).isInstanceOf(Integer.class);
    }

    @Test
    @DisplayName("사용자 활동 데이터를 생성하고 발행한다")
    void sendUserActivity_ShouldPublishData() {
        // when
        scheduler.sendUserActivity();

        // then
        ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagePublisher, times(1))
            .publishDashboardEvent(eq("user-activity"), dataCaptor.capture());

        Map<String, Object> capturedData = dataCaptor.getValue();
        assertThat(capturedData).containsKeys("timestamp", "activeUsers", "newRegistrations", "pageViews");
        assertThat(capturedData.get("activeUsers")).isInstanceOf(Integer.class);
        assertThat(capturedData.get("newRegistrations")).isInstanceOf(Integer.class);
        assertThat(capturedData.get("pageViews")).isInstanceOf(Integer.class);
    }

    @Test
    @DisplayName("비즈니스 메트릭 데이터를 생성하고 발행한다")
    void sendBusinessMetrics_ShouldPublishData() {
        // when
        scheduler.sendBusinessMetrics();

        // then
        ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagePublisher, times(1))
            .publishDashboardEvent(eq("business-metrics"), dataCaptor.capture());

        Map<String, Object> capturedData = dataCaptor.getValue();
        assertThat(capturedData).containsKeys("timestamp", "revenue", "orders", "conversionRate");
        assertThat(capturedData.get("revenue")).isInstanceOf(Double.class);
        assertThat(capturedData.get("orders")).isInstanceOf(Integer.class);
        assertThat(capturedData.get("conversionRate")).isInstanceOf(Double.class);
    }

    @Test
    @DisplayName("시스템 메트릭 값이 유효한 범위 내에 있다")
    void sendSystemMetrics_ShouldHaveValidValues() {
        // when
        scheduler.sendSystemMetrics();

        // then
        ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagePublisher).publishDashboardEvent(eq("system-metrics"), dataCaptor.capture());

        Map<String, Object> data = dataCaptor.getValue();
        int cpuUsage = (Integer) data.get("cpuUsage");
        int memoryUsage = (Integer) data.get("memoryUsage");
        int diskUsage = (Integer) data.get("diskUsage");
        int networkIO = (Integer) data.get("networkIO");

        assertThat(cpuUsage).isBetween(0, 99);
        assertThat(memoryUsage).isBetween(0, 99);
        assertThat(diskUsage).isBetween(0, 99);
        assertThat(networkIO).isBetween(0, 999);
    }

    @Test
    @DisplayName("사용자 활동 값이 유효한 범위 내에 있다")
    void sendUserActivity_ShouldHaveValidValues() {
        // when
        scheduler.sendUserActivity();

        // then
        ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagePublisher).publishDashboardEvent(eq("user-activity"), dataCaptor.capture());

        Map<String, Object> data = dataCaptor.getValue();
        int activeUsers = (Integer) data.get("activeUsers");
        int newRegistrations = (Integer) data.get("newRegistrations");
        int pageViews = (Integer) data.get("pageViews");

        assertThat(activeUsers).isBetween(100, 599);
        assertThat(newRegistrations).isBetween(0, 19);
        assertThat(pageViews).isBetween(500, 1499);
    }

    @Test
    @DisplayName("비즈니스 메트릭 값이 유효한 범위 내에 있다")
    void sendBusinessMetrics_ShouldHaveValidValues() {
        // when
        scheduler.sendBusinessMetrics();

        // then
        ArgumentCaptor<Map<String, Object>> dataCaptor = ArgumentCaptor.forClass(Map.class);
        verify(messagePublisher).publishDashboardEvent(eq("business-metrics"), dataCaptor.capture());

        Map<String, Object> data = dataCaptor.getValue();
        double revenue = (Double) data.get("revenue");
        int orders = (Integer) data.get("orders");
        double conversionRate = (Double) data.get("conversionRate");

        assertThat(revenue).isBetween(0.0, 10000.0);
        assertThat(orders).isBetween(10, 59);
        assertThat(conversionRate).isBetween(0.0, 10.0);
    }

    @Test
    @DisplayName("여러 메트릭을 순차적으로 발행할 수 있다")
    void sendMultipleMetrics_ShouldPublishAll() {
        // when
        scheduler.sendSystemMetrics();
        scheduler.sendUserActivity();
        scheduler.sendBusinessMetrics();

        // then
        verify(messagePublisher, times(1)).publishDashboardEvent(eq("system-metrics"), any());
        verify(messagePublisher, times(1)).publishDashboardEvent(eq("user-activity"), any());
        verify(messagePublisher, times(1)).publishDashboardEvent(eq("business-metrics"), any());
    }
}
