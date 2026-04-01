//package com.mysoft.ai.platform.module.llm.handler;
//
//
//import com.volcengine.ark.runtime.model.responses.event.outputtext.OutputTextDeltaEvent;
//import com.volcengine.ark.runtime.model.responses.event.outputtext.OutputTextDoneEvent;
//import com.volcengine.ark.runtime.model.responses.event.reasoningsummary.ReasoningSummaryTextDeltaEvent;
//import com.volcengine.ark.runtime.model.responses.event.response.ResponseCompletedEvent;
//import com.volcengine.ark.runtime.model.responses.request.CreateResponsesRequest;
//import com.volcengine.ark.runtime.service.ArkService;
//import lombok.extern.slf4j.Slf4j;
//import reactor.core.publisher.FluxSink;
//
//import java.util.concurrent.atomic.AtomicReference;
//import java.util.function.Consumer;
//
///**
// * DoubaoResponseHandler.
// * @author wgq
// * @since 2026/1/22 11:38
// */
//@Slf4j
//public class DoubaoResponseHandler {
//    /**
//     * 处理流式事件并收集响应
//     */
//    public static String handleStreamEvents(ArkService service, CreateResponsesRequest request) {
//        StringBuilder responseBuilder = new StringBuilder();
//        service.streamResponse(request).doOnError(error -> log.error("流式响应处理失败", error))
//                .blockingForEach(event -> {
//                    if (event instanceof ReasoningSummaryTextDeltaEvent) {
//                        String delta = ((ReasoningSummaryTextDeltaEvent) event).getDelta();
//                        responseBuilder.append(delta);
//                    }
//                    if (event instanceof OutputTextDeltaEvent) {
//                        String delta = ((OutputTextDeltaEvent) event).getDelta();
//                        responseBuilder.append(delta);
//                    }
//                    if (event instanceof ResponseCompletedEvent) {
//                        log.debug("响应完成");
//                    }
//                });
//        return responseBuilder.toString();
//    }
//
//    /**
//     * 处理流式事件并输出到 Flux
//     */
//    public static void handleStreamEventsToFlux(ArkService service, CreateResponsesRequest request, FluxSink<String> sink, AtomicReference<StringBuilder> contentBuilderRef) {
//        service.streamResponse(request).doOnError(sink::error).blockingForEach(event -> {
//            if (event instanceof ReasoningSummaryTextDeltaEvent) {
//                String delta = ((ReasoningSummaryTextDeltaEvent) event).getDelta();
//                sink.next(delta);
//                contentBuilderRef.get().append(delta);
//            }
//            if (event instanceof OutputTextDeltaEvent) {
//                String delta = ((OutputTextDeltaEvent) event).getDelta();
//                sink.next(delta);
//                contentBuilderRef.get().append(delta);
//            }
//            if (event instanceof OutputTextDoneEvent) {
//                sink.next("\n");
//            }
//            if (event instanceof ResponseCompletedEvent completedEvent) {
//                log.debug("响应完成，使用情况: {}", completedEvent.getResponse().getUsage());
//            }
//        });
//    }
//
//    /**
//     * 处理流式事件并输出到 Flux
//     */
//    public static void handleStreamEventsToFlux(ArkService service, CreateResponsesRequest request, FluxSink<String> sink,
//                                                AtomicReference<StringBuilder> contentBuilderRef, Consumer<String> completeCallback) {
//        service.streamResponse(request)
//                .doOnError(sink::error)
//                .blockingForEach(event -> {
//                    handleEvent(event, contentBuilderRef.get(), sink, completeCallback, null);
//                });
//    }
//
//    /**
//     * 处理单个事件
//     */
//    private static void handleEvent(Object event, StringBuilder contentBuilder, FluxSink<String> sink,
//                                    Consumer<String> completeCallback, Consumer<String> deltaCallback) {
//
//        if (event instanceof ReasoningSummaryTextDeltaEvent) {
//            String delta = ((ReasoningSummaryTextDeltaEvent) event).getDelta();
//            if (sink != null) {
//                sink.next(delta);
//            }
//            if (contentBuilder != null) {
//                contentBuilder.append(delta);
//            }
//            if (deltaCallback != null) {
//                deltaCallback.accept(delta);
//            }
//        }
//        if (event instanceof OutputTextDeltaEvent) {
//            String delta = ((OutputTextDeltaEvent) event).getDelta();
//            if (sink != null) {
//                sink.next(delta);
//            }
//            if (contentBuilder != null) {
//                contentBuilder.append(delta);
//            }
//            if (deltaCallback != null) {
//                deltaCallback.accept(delta);
//            }
//        }
//        if (event instanceof OutputTextDoneEvent && sink != null) {
//            sink.next("\n");
//        }
//        if (event instanceof ResponseCompletedEvent completedEvent) {
//            if (completeCallback != null && contentBuilder != null) {
//                completeCallback.accept(contentBuilder.toString());
//            }
//            if (sink != null) {
//                sink.complete();
//            }
//            if (log.isDebugEnabled()) {
//                log.debug("响应完成，使用情况: {}", completedEvent.getResponse().getUsage());
//            }
//        }
//    }
//}
