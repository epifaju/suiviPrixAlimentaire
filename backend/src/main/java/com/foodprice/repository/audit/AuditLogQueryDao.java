// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/audit/AuditLogQueryDao.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Requêtes paginées sur audit_logs
// ============================================================
package com.foodprice.repository.audit;

import com.foodprice.entity.AuditLog;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AuditLogQueryDao {

    @PersistenceContext
    private EntityManager entityManager;

    public Page<AuditLog> findFiltered(
            String action,
            Long userId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<AuditLog> query = cb.createQuery(AuditLog.class);
        Root<AuditLog> root = query.from(AuditLog.class);
        root.fetch("user", JoinType.LEFT);
        Predicate predicate = buildPredicate(cb, root, action, userId, from, to);
        query.where(predicate);
        query.orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<AuditLog> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        List<AuditLog> content = typedQuery.getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<AuditLog> countRoot = countQuery.from(AuditLog.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(buildPredicate(cb, countRoot, action, userId, from, to));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    private Predicate buildPredicate(
            CriteriaBuilder cb,
            Root<AuditLog> root,
            String action,
            Long userId,
            LocalDate from,
            LocalDate to
    ) {
        List<Predicate> predicates = new ArrayList<>();
        if (action != null && !action.isBlank()) {
            predicates.add(cb.equal(root.get("action"), action.trim()));
        }
        if (userId != null) {
            predicates.add(cb.equal(root.get("user").get("id"), userId));
        }
        if (from != null) {
            Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromInstant));
        }
        if (to != null) {
            Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            predicates.add(cb.lessThan(root.get("createdAt"), toInstant));
        }
        if (predicates.isEmpty()) {
            return cb.conjunction();
        }
        return cb.and(predicates.toArray(Predicate[]::new));
    }
}
