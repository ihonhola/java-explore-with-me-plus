package ru.yandex.practicum.stat.client;

import com.google.protobuf.Empty;
import com.google.protobuf.Timestamp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import stats.service.collector.UserAction;
import stats.service.collector.UserAction.ActionTypeProto;
import stats.service.collector.UserActionControllerGrpc;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class CollectorGrpcClient {

    @GrpcClient("collector")
    private UserActionControllerGrpc.UserActionControllerBlockingStub collectorStub;

    public void sendUserAction(long userId, long eventId, ActionTypeProto actionType, Instant timestamp) {
        UserAction.UserActionProto request = UserAction.UserActionProto.newBuilder()
                .setUserId(userId)
                .setEventId(eventId)
                .setActionType(actionType)
                .setTimestamp(Timestamp.newBuilder()
                        .setSeconds(timestamp.getEpochSecond())
                        .setNanos(timestamp.getNano())
                        .build())
                .build();

        try {
            Empty response = collectorStub.collectUserAction(request);
            log.debug("Sent user action: userId={}, eventId={}, type={}", userId, eventId, actionType);
        } catch (Exception e) {
            log.error("Failed to send user action to collector", e);
        }
    }
}