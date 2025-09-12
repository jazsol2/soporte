package com.tigo.soporte_clientes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

@SpringBootApplication
@EnableDiscoveryClient
public class SoporteClientesApplication {

	public static void main(String[] args) {
		SpringApplication.run(SoporteClientesApplication.class, args);
	}

	// RestTemplate balanceado para llamadas a otros microservicios vía Eureka
	@Bean
	@LoadBalanced
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}

