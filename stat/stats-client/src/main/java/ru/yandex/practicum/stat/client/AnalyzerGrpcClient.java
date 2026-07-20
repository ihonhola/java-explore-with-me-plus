package ru.yandex.practicum.stat.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import stats.service.dashboard.RecommendationsControllerGrpc;
import stats.service.dashboard.Recommendations.RecommendedEventProto;
import stats.service.dashboard.Recommendations.UserPredictionsRequestProto;
import stats.service.dashboard.Recommendations.SimilarEventsRequestProto;
import stats.service.dashboard.Recommendations.InteractionsCountRequestProto;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyzerGrpcClient {

    @GrpcClient("analyzer")
    private RecommendationsControllerGrpc.RecommendationsControllerBlockingStub analyzerStub;

    public List<RecommendedEventProto> getRecommendationsForUser(long userId, int maxResults) {
        UserPredictionsRequestProto request = UserPredictionsRequestProto.newBuilder()
                .setUserId(userId)
                .setMaxResults(maxResults)
                .build();
        List<RecommendedEventProto> result = new ArrayList<>();
        Iterator<RecommendedEventProto> iterator = analyzerStub.getRecommendationsForUser(request);
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }
        return result;
    }

    public List<RecommendedEventProto> getSimilarEvents(long eventId, long userId, int maxResults) {
        SimilarEventsRequestProto request = SimilarEventsRequestProto.newBuilder()
                .setEventId(eventId)
                .setUserId(userId)
                .setMaxResults(maxResults)
                .build();
        List<RecommendedEventProto> result = new ArrayList<>();
        Iterator<RecommendedEventProto> iterator = analyzerStub.getSimilarEvents(request);
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }
        return result;
    }

    public List<RecommendedEventProto> getInteractionsCount(List<Long> eventIds) {
        InteractionsCountRequestProto request = InteractionsCountRequestProto.newBuilder()
                .addAllEventId(eventIds)
                .build();
        List<RecommendedEventProto> result = new ArrayList<>();
        Iterator<RecommendedEventProto> iterator = analyzerStub.getInteractionsCount(request);
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }
        return result;
    }
}