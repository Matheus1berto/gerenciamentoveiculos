package br.com.tinnova.veiculosapi.domain.repository;

import br.com.tinnova.veiculosapi.domain.entity.Veiculo;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class VeiculoSpecification {

    private VeiculoSpecification() {
    }

    public static Specification<Veiculo> hasMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("marca")), "%" + marca.toLowerCase() + "%");
    }

    public static Specification<Veiculo> hasAno(Integer ano) {
        if (ano == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("ano"), ano);
    }

    public static Specification<Veiculo> hasCor(String cor) {
        if (cor == null || cor.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("cor")), "%" + cor.toLowerCase() + "%");
    }

    public static Specification<Veiculo> hasPrecoUsdBetween(BigDecimal minUsd, BigDecimal maxUsd) {
        if (minUsd == null && maxUsd == null) {
            return null;
        }
        if (minUsd != null && maxUsd == null) {
            return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("precoUsd"), minUsd);
        }
        if (minUsd == null) {
            return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("precoUsd"), maxUsd);
        }
        return (root, query, cb) -> cb.between(root.get("precoUsd"), minUsd, maxUsd);
    }

    public static Specification<Veiculo> combineFilters(String marca, Integer ano, String cor, BigDecimal minUsd, BigDecimal maxUsd) {
        return Specification.where(hasMarca(marca))
                .and(hasAno(ano))
                .and(hasCor(cor))
                .and(hasPrecoUsdBetween(minUsd, maxUsd));
    }
}
