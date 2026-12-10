package com.indigo.client.master;

import com.indigo.config.MasterCatalogApiProperties;
import com.indigo.model.master.MasterCatalogTokenRequest;
import feign.Request;
import feign.codec.Encoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.concurrent.TimeUnit;

public class MasterCatalogTokenConfiguration {
    
    private static final String GRANT_TYPE = "grant_type";
    private static final String SCOPE = "scope";
    private static final String CLIENT_SECRET = "client_secret";
    private static final String CLIENT_ID = "client_id";

    @Bean
    Request.Options masterCatalogTokenRequestOptions(MasterCatalogApiProperties properties) {
        return new Request.Options(properties.getConnectTimeoutMillis(), TimeUnit.MILLISECONDS,
                properties.getReadTimeoutMillis(), TimeUnit.MILLISECONDS, true);
    }

    @Bean
    Encoder masterCatalogTokenFormEncoder(ObjectFactory<HttpMessageConverters> messageConverters) {
        Encoder defaultEncoder = new SpringEncoder(messageConverters);
        return (object, bodyType, template) -> {
            if (object instanceof MasterCatalogTokenRequest request) {
                MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
                form.add(CLIENT_ID, request.getClientId());
                form.add(CLIENT_SECRET, request.getClientSecret());
                form.add(SCOPE, request.getScope());
                form.add(GRANT_TYPE, request.getGrantType());
                defaultEncoder.encode(form, MultiValueMap.class, template);
                return;
            }
            defaultEncoder.encode(object, bodyType, template);
        };
    }
}
