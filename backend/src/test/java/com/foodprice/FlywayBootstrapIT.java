// ============================================================
// Fichier : backend/src/test/java/com/foodprice/FlywayBootstrapIT.java
// Étape   : P5 – Smoke schéma Flyway (bootstrap from-scratch)
// Rôle    : Vérifie scripts/flyway-bootstrap.sh → Gate A + Gate B via Testcontainers
// Voir    : docs/FLYWAY.md — complément du job CI flyway-gate (pas de copie V1–V17)
// ============================================================
package com.foodprice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke dédié au contrat bootstrap (V1–V17 + hotfix V16 hors classpath).
 * <p>
 * Désactivé si {@code bash} ou {@code psql} absents ({@link #bootstrapToolsAvailable()}) —
 * le job CI {@code flyway-gate} reste la preuve from-scratch obligatoire. Le job
 * {@code backend} n’installe pas {@code psql}, donc ce IT ne double pas le bootstrap
 * sous {@code ./mvnw test} en CI.
 */
@Testcontainers(disabledWithoutDocker = true)
@EnabledIf("bootstrapToolsAvailable")
class FlywayBootstrapIT {

    private static final int EXPECTED_MAX_VERSION = 17;
    private static final long BOOTSTRAP_TIMEOUT_MINUTES = 10;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("foodprice")
            .withUsername("foodprice")
            .withPassword("foodprice_dev");

    /**
     * Évalué avant le démarrage Testcontainers quand la classe est désactivée.
     * Utilisé par {@link EnabledIf}.
     */
    static boolean bootstrapToolsAvailable() {
        return resolveBash().isPresent()
                && commandSucceeds("psql", "--version")
                && Files.isRegularFile(resolveRepoRoot().resolve("scripts").resolve("flyway-bootstrap.sh"));
    }

    @Test
    void bootstrap_from_scratch_passes_gate_a_and_gate_b() throws Exception {
        Path repoRoot = resolveRepoRoot();
        Path bootstrapScript = repoRoot.resolve("scripts").resolve("flyway-bootstrap.sh");
        Path hotfixSql = repoRoot.resolve("scripts").resolve("flyway-v16-hotfix.sql");
        assertThat(bootstrapScript).isRegularFile();
        assertThat(hotfixSql).isRegularFile();

        String bash = resolveBash().orElseThrow();
        ProcessBuilder pb = new ProcessBuilder(
                bash,
                bootstrapScript.toAbsolutePath().toString()
        );
        pb.directory(repoRoot.toFile());
        pb.redirectErrorStream(true);

        var env = pb.environment();
        env.put("DB_HOST", postgres.getHost());
        env.put("DB_PORT", String.valueOf(postgres.getFirstMappedPort()));
        env.put("DB_NAME", postgres.getDatabaseName());
        env.put("DB_USER", postgres.getUsername());
        env.put("DB_PASS", postgres.getPassword());
        env.put("PGPASSWORD", postgres.getPassword());
        env.put("FLYWAY_URL", postgres.getJdbcUrl());
        env.put("FLYWAY_USER", postgres.getUsername());
        env.put("FLYWAY_PASSWORD", postgres.getPassword());
        env.put("WAIT_SECONDS", "60");
        env.put("EXPECTED_MAX_VERSION", String.valueOf(EXPECTED_MAX_VERSION));
        env.put("HOTFIX_SQL", hotfixSql.toAbsolutePath().toString());
        // Si Flyway CLI est sur le PATH ; sinon le script bascule sur mvnw + classpath:db/migration
        env.put("FLYWAY_LOCATIONS",
                "filesystem:" + repoRoot.resolve("backend")
                        .resolve("src/main/resources/db/migration")
                        .toAbsolutePath()
                        .toString()
                        .replace('\\', '/'));

        Process process = pb.start();
        String output;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            output = reader.lines().collect(Collectors.joining("\n"));
        }
        boolean finished = process.waitFor(BOOTSTRAP_TIMEOUT_MINUTES, TimeUnit.MINUTES);
        if (!finished) {
            process.destroyForcibly();
            throw new AssertionError("flyway-bootstrap.sh timeout après "
                    + BOOTSTRAP_TIMEOUT_MINUTES + " min\n" + output);
        }
        assertThat(process.exitValue())
                .as("flyway-bootstrap.sh exit code\n%s", output)
                .isZero();

        try (Connection connection = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             Statement statement = connection.createStatement()) {

            assertGateA(statement);
            assertGateB(statement);
        }
    }

    private static void assertGateA(Statement statement) throws Exception {
        String sql = """
                WITH expected AS (
                  SELECT generate_series(1, %d)::text AS version
                ),
                applied AS (
                  SELECT version, bool_or(success) AS ok
                  FROM flyway_schema_history
                  WHERE version ~ '^[0-9]+$'
                    AND version::int BETWEEN 1 AND %d
                  GROUP BY version
                )
                SELECT
                  COUNT(*) FILTER (WHERE a.ok IS TRUE) AS ok_count,
                  COUNT(*) FILTER (WHERE a.ok IS DISTINCT FROM TRUE) AS missing_or_failed
                FROM expected e
                LEFT JOIN applied a ON a.version = e.version
                """.formatted(EXPECTED_MAX_VERSION, EXPECTED_MAX_VERSION);

        try (ResultSet rs = statement.executeQuery(sql)) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt("ok_count"))
                    .as("Gate A: versions success=true")
                    .isEqualTo(EXPECTED_MAX_VERSION);
            assertThat(rs.getInt("missing_or_failed"))
                    .as("Gate A: versions manquantes ou failed")
                    .isZero();
        }
    }

    private static void assertGateB(Statement statement) throws Exception {
        String sql = """
                SELECT
                  EXISTS (
                    SELECT 1 FROM information_schema.columns
                    WHERE table_name = 'price_entries' AND column_name = 'source'
                  ) AS price_entries_source,
                  EXISTS (
                    SELECT 1 FROM information_schema.tables
                    WHERE table_name = 'stock_shortage_reports'
                  ) AS stock_shortage_reports,
                  EXISTS (
                    SELECT 1 FROM information_schema.tables
                    WHERE table_name = 'partner_api_clients'
                  ) AS partner_api_clients
                """;

        try (ResultSet rs = statement.executeQuery(sql)) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getBoolean("price_entries_source"))
                    .as("Gate B: price_entries.source")
                    .isTrue();
            assertThat(rs.getBoolean("stock_shortage_reports"))
                    .as("Gate B: stock_shortage_reports")
                    .isTrue();
            assertThat(rs.getBoolean("partner_api_clients"))
                    .as("Gate B: partner_api_clients")
                    .isTrue();
        }
    }

    private static Path resolveRepoRoot() {
        Path cwd = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        Path probe = cwd;
        for (int i = 0; i < 6 && probe != null; i++) {
            if (Files.isRegularFile(probe.resolve("scripts").resolve("flyway-bootstrap.sh"))
                    && Files.isDirectory(probe.resolve("backend"))) {
                return probe;
            }
            probe = probe.getParent();
        }
        return cwd;
    }

    /**
     * Préfère {@code BASH_PATH}, puis Git Bash Windows, puis {@code bash} sur le PATH
     * (évite le stub WSL {@code System32\\bash.exe} cassé).
     */
    private static Optional<String> resolveBash() {
        String fromEnv = System.getenv("BASH_PATH");
        if (fromEnv != null && !fromEnv.isBlank() && commandSucceeds(fromEnv, "-c", "true")) {
            return Optional.of(fromEnv);
        }
        String[] candidates = {
                "C:\\Program Files\\Git\\bin\\bash.exe",
                "C:\\Program Files\\Git\\usr\\bin\\bash.exe",
                "bash"
        };
        for (String candidate : candidates) {
            if (candidate.contains("\\") && !Files.isRegularFile(Path.of(candidate))) {
                continue;
            }
            if (commandSucceeds(candidate, "-c", "true")) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private static boolean commandSucceeds(String... command) {
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception ex) {
            return false;
        }
    }
}
