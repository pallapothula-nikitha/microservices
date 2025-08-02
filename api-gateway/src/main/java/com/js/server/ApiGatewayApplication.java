package com.js.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.servlet.function.ServerRequest;
import reactor.core.publisher.Mono;

@SpringBootApplication
@EnableConfigurationProperties({
	ProductServiceConfig.class,
	OrderServiceConfig.class,
	AccountServiceConfig.class
})
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}
	
	@Bean
	public RouterFunction<ServerResponse> gatewayRoutes(ProductServiceConfig productConfig,
	                                                    OrderServiceConfig orderConfig,
	                                                    AccountServiceConfig accountConfig) {
	    return RouterFunctions.route()
	        .add(GatewayRouterFunctions.route("product-service")
	            .route(GatewayRequestPredicates.path("/product-service/**"), HandlerFunctions.http())
	            .before(BeforeFilterFunctions.rewritePath("/product-service/(?<segment>.*)", "/${segment}"))
	            .before(BeforeFilterFunctions.uri(productConfig.getUri()))
	            .build())
	        .add(GatewayRouterFunctions.route("order-service")
	            .route(GatewayRequestPredicates.path("/order-service/**"), HandlerFunctions.http())
	            .before(BeforeFilterFunctions.rewritePath("/order-service/(?<segment>.*)", "/${segment}"))
	            .before(BeforeFilterFunctions.uri(orderConfig.getUri()))
	            .build())
	        .add(GatewayRouterFunctions.route("account-service")
	            .route(GatewayRequestPredicates.path("/account-service/**"), HandlerFunctions.http())
	            .before(BeforeFilterFunctions.rewritePath("/account-service/(?<segment>.*)", "/${segment}"))
	            .before(BeforeFilterFunctions.uri(accountConfig.getUri()))
	            .build())
	        .build();
	}


}
