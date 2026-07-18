package ru.yandex.practicum.analyzer.controller;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.yandex.practicum.analyzer.service.RecommendationService;
import stats.service.dashboard.RecommendationsControllerGrpc;
import stats.service.dashboard.Recommendations.RecommendedEventProto;
import stats.service.dashboard.Recommendations.SimilarEventsRequestProto;
import stats.service.dashboard.Recommendations.UserPredictionsRequestProto;
import stats.service.dashboard.Recommendations.InteractionsCountRequestProto;

import java.util.List;

@GrpcService
@RequiredArgsConstructor
public class RecommendationsController extends RecommendationsControllerGrpc.RecommendationsControllerImplBase {

    private final RecommendationService service;

    @Override
    public void getRecommendationsForUser(UserPredictionsRequestProto request,
                                          StreamObserver<RecommendedEventProto> responseObserver) {
        List<RecommendedEventProto> events = service.getRecommendationsForUser(
                request.getUserId(), request.getMaxResults());
        events.forEach(responseObserver::onNext);
        responseObserver.onCompleted();
    }

    @Override
    public void getSimilarEvents(SimilarEventsRequestProto request,
                                 StreamObserver<RecommendedEventProto> responseObserver) {
        List<RecommendedEventProto> events = service.getSimilarEvents(
                request.getEventId(), request.getUserId(), request.getMaxResults());
        events.forEach(responseObserver::onNext);
        responseObserver.onCompleted();
    }

    @Override
    public void getInteractionsCount(InteractionsCountRequestProto request,
                                     StreamObserver<RecommendedEventProto> responseObserver) {
        List<RecommendedEventProto> events = service.getInteractionsCount(request.getEventIdList());
        events.forEach(responseObserver::onNext);
        responseObserver.onCompleted();
    }
}