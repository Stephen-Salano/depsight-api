package io.depsight.api.analyse.service;

import io.depsight.api.analyse.dto.request.AnalyseRequest;
import io.depsight.api.analyse.dto.request.MavenCooridinates;
import io.depsight.api.analyse.dto.request.ParsedDependency;
import io.depsight.api.analyse.dto.response.AnalysisResult;
import io.depsight.api.analyse.parser.PomParser;
import io.depsight.api.analyse.resolver.AnalysisOrchestrator;
import io.depsight.api.analyse.resolver.BfsResolver;
import io.depsight.api.analyse.resolver.ParentBomResolver;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.maven.model.Model;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyseServiceImpl implements AnalyseService {

    private final ParentBomResolver parentBomResolver;
    private final BfsResolver bfsResolver;
    private final AnalysisOrchestrator orchestrator;

    /** (non-Javadoc)
     * @see io.depsight.api.analyse.service.AnalyseService#analyse(io.depsight.api.analyse.dto.request.AnalyseRequest)
     */
    @Override
    public Mono<AnalysisResult> analyse(AnalyseRequest request) {
        return Mono.defer(() -> {
            int maxDepth = Objects.requireNonNullElse(request.maxDepth(), 6);

            log.info("Parsing Pom from request");
            Model model = PomParser.parse(request.pomXml());
            Map<String, String> properties = PomParser.extractProperties(model);
            List<ParsedDependency> dependenices = PomParser.extractDependencies(model, properties);
            MavenCooridinates cooridinates = PomParser.extractParent(model);

            if (cooridinates == null) {
                return bfsResolver.resolve(dependenices, maxDepth).flatMap(orchestrator::enrichTree);
            }

            return parentBomResolver
                    .resolveParent(cooridinates, dependenices)
                    .flatMap(resolved -> bfsResolver.resolve(resolved, maxDepth))
                    .flatMap(orchestrator::enrichTree);
        });
    }
}
