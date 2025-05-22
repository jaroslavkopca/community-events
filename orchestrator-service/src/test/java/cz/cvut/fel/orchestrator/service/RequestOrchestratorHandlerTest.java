package cz.cvut.fel.orchestrator.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.contains;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cz.cvut.fel.infrastructure.dto.kafka.message.UpdateMessage;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import cz.cvut.fel.orchestrator.orchestrators.request.RequestOrchestratorHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestOrchestratorHandlerTest {

    @InjectMocks
    private RequestOrchestratorHandler handler;

    @Mock
    private RestClientFactory restClient;

    @Mock
    private SecureKafkaTemplate kafkaTemplate;

    private ServiceResponse<Void> successResponse() {
        return ServiceResponse.<Void>builder()
                .success(true)
                .code("TEST")
                .httpStatus(200)
                .build();
    }

    @Test
    void handleRequestCreated_shouldInitializeChatAndSetPending() {
        RequestDTO request = new RequestDTO();
        request.setId(1L);
        request.setEventId(100L);
        request.setRequesterId(10L);
        request.setRecipientId(20L);

        when(restClient.post(eq("/api/chat"), any(), eq(Void.class))).thenReturn(successResponse());
        when(restClient.patch(eq("/api/core/requests/1/status"), any(), eq(Void.class))).thenReturn(successResponse());

        handler.handleRequestCreated(request);

        verify(restClient).post(eq("/api/chat"), any(), eq(Void.class));
        verify(restClient).patch(eq("/api/core/requests/1/status"), any(), eq(Void.class));
        verify(kafkaTemplate, times(2)).send(eq("community-events.request-updates"), any(UpdateMessage.class));
    }

    @Test
    void handleRequestStatusModify_shouldHandleAcceptedAndAddUserToEvent() {
        RequestDTO request = new RequestDTO();
        request.setId(2L);
        request.setEventId(200L);
        request.setType("APPLICATION");
        request.setRequesterId(30L);
        request.setRecipientId(40L);

        when(restClient.patch(contains("/status"), any(), eq(Void.class))).thenReturn(successResponse());
        when(restClient.patch(eq("/api/core/events/200/participants/30"), isNull(), eq(Void.class)))
                .thenReturn(successResponse());

        handler.handleRequestStatusModify(request, "ACCEPTED");

        verify(restClient).patch(eq("/api/core/events/200/participants/30"), isNull(), eq(Void.class));
        verify(kafkaTemplate, times(2)).send(eq("community-events.request-updates"), any(UpdateMessage.class));
    }

    @Test
    void handleRequestStatusModify_shouldThrowOnUnknownType() {
        RequestDTO request = new RequestDTO();
        request.setId(3L);
        request.setEventId(300L);
        request.setType("UNKNOWN");
        request.setRequesterId(50L);
        request.setRecipientId(60L);

        when(restClient.patch(contains("/status"), any(), eq(Void.class))).thenReturn(successResponse());

        assertThrows(IllegalArgumentException.class,
                () -> handler.handleRequestStatusModify(request, "ACCEPTED"));
    }

    @Test
    void handleRequestStatusModify_shouldExpireCancelledRequest() throws InterruptedException {
        RequestDTO request = new RequestDTO();
        request.setId(4L);
        request.setEventId(400L);
        request.setType("APPLICATION");
        request.setRequesterId(70L);
        request.setRecipientId(80L);

        when(restClient.patch(contains("/status"), any(), eq(Void.class))).thenReturn(successResponse());
        when(restClient.patch(eq("/api/chat/deactivate"), eq(request), eq(Void.class))).thenReturn(successResponse());
        doNothing().when(restClient).delete("/api/core/requests/4");

        handler.handleRequestStatusModify(request, "CANCELLED");

        Thread.sleep(6000); // wait for scheduled EXPIRED handler

        verify(restClient).patch(eq("/api/chat/deactivate"), eq(request), eq(Void.class));
        verify(restClient).delete("/api/core/requests/4");
    }
}
