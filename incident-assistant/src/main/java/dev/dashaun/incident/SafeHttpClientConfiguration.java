package dev.dashaun.incident;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.InetAddressFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
@Configuration(proxyBeanMethods=false)
class SafeHttpClientConfiguration {
  @Bean("safeRestClient")
  RestClient safeRestClient(){
    var settings=HttpClientSettings.defaults().withInetAddressFilter(InetAddressFilter.externalAddresses());
    var requestFactory=ClientHttpRequestFactoryBuilder.detect().build(settings);
    return RestClient.builder().requestFactory(requestFactory).build();
  }
}
