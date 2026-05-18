// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/user/UserAdminDao.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Requêtes paginées et filtrées sur les utilisateurs
// ============================================================
package com.foodprice.repository.user;

import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UserAdminDao {

    @PersistenceContext
    private EntityManager entityManager;

    public Page<User> findFiltered(String role, Boolean active, String search, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = cb.createQuery(User.class);
        Root<User> root = query.from(User.class);
        Predicate predicate = buildPredicate(cb, root, role, active, search);
        query.where(predicate);
        query.orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<User> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        List<User> content = typedQuery.getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<User> countRoot = countQuery.from(User.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(buildPredicate(cb, countRoot, role, active, search));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    private Predicate buildPredicate(
            CriteriaBuilder cb,
            Root<User> root,
            String role,
            Boolean active,
            String search
    ) {
        List<Predicate> predicates = new ArrayList<>();
        if (role != null && !role.isBlank()) {
            predicates.add(cb.equal(root.get("role"), UserRole.valueOf(role.toUpperCase())));
        }
        if (active != null) {
            predicates.add(cb.equal(root.get("active"), active));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("email")), pattern),
                    cb.like(cb.lower(root.get("fullName")), pattern),
                    cb.like(cb.lower(root.get("phone")), pattern)
            ));
        }
        if (predicates.isEmpty()) {
            return cb.conjunction();
        }
        return cb.and(predicates.toArray(Predicate[]::new));
    }
}
