package com.demo.search.index;

import com.demo.search.service.IndexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class IndexInitializer implements ApplicationRunner {

    private final IndexService indexService;

    @Value("${app.index.auto-create:true}")
    private boolean autoCreate;

    @Override
    public void run(ApplicationArguments args) {
        if (!autoCreate) {
            log.info("Index auto-creation is disabled");
            return;
        }
        log.info("Initializing Elasticsearch indices...");
        indexService.initAllIndices();
        log.info("Index initialization completed");
    }
}
