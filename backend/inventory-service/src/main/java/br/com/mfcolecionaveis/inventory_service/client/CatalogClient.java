package br.com.mfcolecionaveis.inventory_service.client;

import java.util.UUID;

import br.com.mfcolecionaveis.inventory_service.exception.CatalogoIndisponivelException;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import br.com.mfcolecionaveis.inventory_service.client.dto.ProdutoCatalogoResponse;

@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://catalog-service")
                .build();
    }

    public ProdutoCatalogoResponse buscarPorId(UUID id) {
        try {
            return restClient.get()
                    .uri("/produtos/{id}", id)
                    .retrieve()
                    .body(ProdutoCatalogoResponse.class);
        } catch (IllegalStateException | ResourceAccessException e) {
            // Inclui ausência de instância no Eureka e falhas de conexão.
            throw new CatalogoIndisponivelException(
                    "Não foi possível consultar o Catálogo no momento",
                    e
            );
        }
    }
}