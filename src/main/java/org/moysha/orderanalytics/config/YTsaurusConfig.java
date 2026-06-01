package org.moysha.orderanalytics.config;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.ytsaurus.client.YTsaurusClient;
import tech.ytsaurus.client.rpc.YTsaurusClientAuth;

@Configuration
public class YTsaurusConfig {
    @Bean(destroyMethod = "close")
    public YTsaurusClient yTsaurusClient(@Value("${ytsaurus.proxy}") String proxy) {
        return YTsaurusClient.builder()
                .setCluster(proxy)
                .setAuth(YTsaurusClientAuth.empty())
                .build();

    }

}
