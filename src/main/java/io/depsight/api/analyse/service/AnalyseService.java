package io.depsight.api.analyse.service;

import io.depsight.api.analyse.dto.request.AnalyseRequest;
import io.depsight.api.analyse.dto.response.AnalysisResult;
import reactor.core.publisher.Mono;

public interface AnalyseService {

    Mono<AnalysisResult> analyse(AnalyseRequest request);
}
