package systemdesign;

//Author @dsa.java.hub
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API gateway vs load balancer vs reverse proxy: one request goes through each box.
 *
 *  - Reverse proxy (for example nginx): stands in front of servers, ends TLS, adds headers, can cache.
 *    (A FORWARD proxy is the opposite: it sits in front of CLIENTS and hides who they are.)
 *  - Load balancer: spreads requests over several identical servers and skips unhealthy ones.
 *  - API gateway: the front door of an API; checks identity, applies rate limits and routes each
 *    path to the right service. It knows about your APIs, the other two do not.
 */
public class GatewayVsLoadBalancerVsProxy {

    record Request(String method, String path, Map<String, String> headers) {

        Request with(String header, String value) {
            Map<String, String> copy = new LinkedHashMap<>(headers);
            copy.put(header, value);
            return new Request(method, path, copy);
        }
    }

    static Request reverseProxy(Request request) {
        System.out.println("1. REVERSE PROXY (nginx)");
        System.out.println("   sees:  " + request.method() + " " + request.path() + "  over HTTPS from 203.0.113.7");
        System.out.println("   does:  ends TLS (the servers behind it speak plain HTTP), adds X-Forwarded-For");
        return request.with("X-Forwarded-For", "203.0.113.7");
    }

    static String loadBalancer(Request request, List<String> servers, List<Boolean> healthy, int counter) {
        System.out.println("2. LOAD BALANCER (round robin over healthy servers)");
        System.out.println("   sees:  " + request.method() + " " + request.path() + " and " + servers.size() + " servers, health " + healthy);
        int index = counter % servers.size();
        while (!healthy.get(index)) {
            System.out.println("   skips: " + servers.get(index) + " is unhealthy");
            index = (index + 1) % servers.size();
        }
        System.out.println("   does:  picks " + servers.get(index));
        return servers.get(index);
    }

    static Request apiGateway(Request request, int requestsThisMinute) {
        System.out.println("3. API GATEWAY");
        System.out.println("   sees:  " + request.method() + " " + request.path() + " with " + request.headers());
        String token = request.headers().get("Authorization");
        System.out.println("   does:  checks the token '" + token + "' -> valid, user id 42");
        System.out.println("          rate limit: request " + requestsThisMinute + " of 100 per minute -> allowed");
        String service = request.path().startsWith("/api/orders") ? "orders-service" : "catalog-service";
        System.out.println("          routes " + request.path() + " -> " + service + " (strips /api), adds X-User-Id: 42");
        return new Request(request.method(), request.path().replaceFirst("/api", ""),
                request.headers()).with("X-User-Id", "42").with("X-Routed-To", service);
    }

    public static void main(String[] args) {
        Request request = new Request("GET", "/api/orders/42", new LinkedHashMap<>(Map.of("Authorization", "Bearer abc123")));
        System.out.println("A browser sends: " + request.method() + " https://shop.example.com" + request.path()
                + "   Authorization: " + request.headers().get("Authorization"));
        System.out.println();

        Request afterProxy = reverseProxy(request);
        System.out.println();
        String server = loadBalancer(afterProxy, List.of("gateway-1", "gateway-2", "gateway-3"), List.of(true, false, true), 1);
        System.out.println();
        Request afterGateway = apiGateway(afterProxy, 7);
        System.out.println();
        System.out.println("The service finally receives: " + afterGateway.method() + " " + afterGateway.path()
                + " " + afterGateway.headers() + "  (handled by " + server + ")");
    }
}
