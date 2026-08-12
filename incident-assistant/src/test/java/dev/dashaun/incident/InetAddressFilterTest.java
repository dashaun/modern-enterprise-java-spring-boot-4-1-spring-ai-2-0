package dev.dashaun.incident;
import java.net.InetAddress;
import org.junit.jupiter.api.Test;
import org.springframework.boot.http.client.InetAddressFilter;
import static org.assertj.core.api.Assertions.assertThat;
class InetAddressFilterTest {
  private final InetAddressFilter filter=InetAddressFilter.externalAddresses();
  @Test void blocks_loopback_and_link_local_addresses() throws Exception {
    assertThat(filter.matches(InetAddress.getByName("127.0.0.1"))).isFalse();
    assertThat(filter.matches(InetAddress.getByName("169.254.169.254"))).isFalse();
  }
  @Test void allows_public_addresses() throws Exception {
    assertThat(filter.matches(InetAddress.getByName("93.184.216.34"))).isTrue();
  }
}
