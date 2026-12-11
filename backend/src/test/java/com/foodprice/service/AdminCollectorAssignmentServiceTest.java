// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/AdminCollectorAssignmentServiceTest.java
// Étape   : P1 – Admin assignations CRUD
// Rôle    : Tests create / update / soft-delete / list PageResponse
// ============================================================
package com.foodprice.service;

import com.foodprice.common.PageResponse;
import com.foodprice.dto.admin.AdminAssignmentCreateRequest;
import com.foodprice.dto.admin.AdminAssignmentResponse;
import com.foodprice.dto.admin.AdminAssignmentUpdateRequest;
import com.foodprice.dto.market.CityDto;
import com.foodprice.dto.market.MarketResponse;
import com.foodprice.entity.City;
import com.foodprice.entity.CollectorAssignment;
import com.foodprice.entity.Market;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.MarketType;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.BusinessException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.MarketMapper;
import com.foodprice.repository.CollectorAssignmentRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminCollectorAssignmentServiceTest {

    @Mock
    private CollectorAssignmentRepository assignmentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MarketRepository marketRepository;
    @Mock
    private MarketMapper marketMapper;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AdminCollectorAssignmentService service;

    private User collector;
    private Market market;
    private MarketResponse marketResponse;

    @BeforeEach
    void setUp() {
        collector = collector(8L);
        market = market(3L);
        marketResponse = new MarketResponse(
                3L,
                "Bandim",
                new CityDto(1L, "Bissau", "Sector Autónomo", "GW"),
                "Centre",
                null,
                null,
                MarketType.DAILY,
                Map.of(),
                true,
                0L,
                Instant.parse("2026-01-01T00:00:00Z")
        );
    }

    @Test
    void should_return_PageResponse_when_listing_assignments() {
        Pageable pageable = PageRequest.of(0, 20);
        CollectorAssignment assignment = assignment(50L, collector, market, true);
        when(assignmentRepository.findFilteredForAdmin(isNull(), isNull(), eq(true), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(assignment), pageable, 1));
        when(marketMapper.toResponse(market)).thenReturn(marketResponse);

        PageResponse<AdminAssignmentResponse> page = service.list(null, null, true, pageable);

        assertThat(page.content()).hasSize(1);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.content().getFirst().collectorId()).isEqualTo(8L);
        assertThat(page.content().getFirst().active()).isTrue();
    }

    @Test
    void should_create_assignment_when_collector_and_market_are_valid() {
        AdminAssignmentCreateRequest request = new AdminAssignmentCreateRequest(
                8L, 3L, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 12, 31)
        );
        when(userRepository.findById(8L)).thenReturn(Optional.of(collector));
        when(marketRepository.findByIdWithCity(3L)).thenReturn(Optional.of(market));
        when(userRepository.getReferenceById(99L)).thenReturn(admin(99L));
        when(assignmentRepository.save(any(CollectorAssignment.class))).thenAnswer(inv -> {
            CollectorAssignment saved = inv.getArgument(0);
            saved.setId(70L);
            saved.setCreatedAt(Instant.parse("2026-03-10T12:00:00Z"));
            return saved;
        });
        when(assignmentRepository.findDetailedById(70L)).thenAnswer(inv -> {
            CollectorAssignment detailed = assignment(70L, collector, market, true);
            detailed.setStartDate(request.startDate());
            detailed.setEndDate(request.endDate());
            return Optional.of(detailed);
        });
        when(marketMapper.toResponse(market)).thenReturn(marketResponse);

        AdminAssignmentResponse response = service.create(request, 99L, "127.0.0.1");

        assertThat(response.id()).isEqualTo(70L);
        assertThat(response.collectorEmail()).isEqualTo("collector@foodprice.local");
        assertThat(response.market().id()).isEqualTo(3L);
        assertThat(response.active()).isTrue();
        verify(auditLogService).log(
                eq(99L),
                eq("ASSIGNMENT_CREATE"),
                eq("collector_assignments"),
                eq(70L),
                anyString(),
                eq("127.0.0.1")
        );
    }

    @Test
    void should_soft_delete_assignment_when_active_set_to_false() {
        CollectorAssignment existing = assignment(70L, collector, market, true);
        when(assignmentRepository.findDetailedById(70L)).thenReturn(Optional.of(existing));
        when(assignmentRepository.save(any(CollectorAssignment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(marketMapper.toResponse(market)).thenReturn(marketResponse);

        AdminAssignmentUpdateRequest request = new AdminAssignmentUpdateRequest(null, null, null, false);
        AdminAssignmentResponse response = service.update(70L, request, 99L, "10.0.0.2");

        assertThat(response.active()).isFalse();
        assertThat(existing.getActive()).isFalse();
        verify(auditLogService).log(
                eq(99L),
                eq("ASSIGNMENT_DELETE"),
                eq("collector_assignments"),
                eq(70L),
                anyString(),
                eq("10.0.0.2")
        );
    }

    @Test
    void should_update_dates_when_request_changes_window() {
        CollectorAssignment existing = assignment(70L, collector, market, true);
        when(assignmentRepository.findDetailedById(70L)).thenReturn(Optional.of(existing));
        when(assignmentRepository.save(any(CollectorAssignment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(marketMapper.toResponse(market)).thenReturn(marketResponse);

        AdminAssignmentUpdateRequest request = new AdminAssignmentUpdateRequest(
                null,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 6, 30),
                null
        );
        AdminAssignmentResponse response = service.update(70L, request, 99L, "10.0.0.3");

        assertThat(response.startDate()).isEqualTo(LocalDate.of(2026, 4, 1));
        assertThat(response.endDate()).isEqualTo(LocalDate.of(2026, 6, 30));
        verify(auditLogService).log(
                eq(99L),
                eq("ASSIGNMENT_UPDATE"),
                eq("collector_assignments"),
                eq(70L),
                anyString(),
                eq("10.0.0.3")
        );
    }

    @Test
    void should_reject_create_when_user_role_is_not_eligible() {
        User plainUser = collector(8L);
        plainUser.setRole(UserRole.USER);
        when(userRepository.findById(8L)).thenReturn(Optional.of(plainUser));

        AdminAssignmentCreateRequest request = new AdminAssignmentCreateRequest(
                8L, 3L, LocalDate.of(2026, 3, 1), null
        );

        assertThatThrownBy(() -> service.create(request, 99L, "127.0.0.1"))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo("INVALID_COLLECTOR_ROLE");
    }

    @Test
    void should_throw_not_found_when_assignment_missing() {
        when(assignmentRepository.findDetailedById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(
                404L,
                new AdminAssignmentUpdateRequest(null, null, null, false),
                99L,
                "127.0.0.1"
        ))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting(ex -> ((ResourceNotFoundException) ex).getCode())
                .isEqualTo("ASSIGNMENT_NOT_FOUND");
    }

    private static User collector(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("collector@foodprice.local");
        user.setFullName("Collector One");
        user.setRole(UserRole.COLLECTOR);
        user.setActive(true);
        return user;
    }

    private static User admin(Long id) {
        User user = new User();
        user.setId(id);
        user.setRole(UserRole.ADMIN);
        user.setActive(true);
        return user;
    }

    private static Market market(Long id) {
        City city = new City();
        city.setId(1L);
        city.setName("Bissau");

        Market market = new Market();
        market.setId(id);
        market.setName("Bandim");
        market.setCity(city);
        market.setMarketType(MarketType.DAILY);
        market.setActive(true);
        return market;
    }

    private static CollectorAssignment assignment(Long id, User collector, Market market, boolean active) {
        CollectorAssignment assignment = new CollectorAssignment();
        assignment.setId(id);
        assignment.setCollector(collector);
        assignment.setMarket(market);
        assignment.setStartDate(LocalDate.of(2026, 1, 1));
        assignment.setEndDate(LocalDate.of(2026, 12, 31));
        assignment.setActive(active);
        assignment.setCreatedAt(Instant.parse("2026-01-15T08:00:00Z"));
        return assignment;
    }
}
