package com.carddemo.benchmark;

import com.carddemo.TestFixtureLoader;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * JMH benchmarks for REST API latency — measures the database query patterns
 * that back each REST endpoint (CICS program equivalent).
 *
 * Benchmarks correspond to CICS transaction response times:
 *   COACTVWC (Account View)  → Single-row lookup by PK
 *   COCRDLIC (Card List)     → Range scan with LIMIT/OFFSET
 *   COCRDSLC (Card Search)   → LIKE query on card_number
 *   COTRN01C (Tran List)     → Join query with pagination
 *   COSGN00C (Sign-on)       → User lookup + auth
 *
 * Target: p99 latency < 200ms for all read operations
 *         p99 latency < 500ms for write operations
 */
@State(Scope.Benchmark)
@BenchmarkMode({Mode.AverageTime, Mode.SampleTime})
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Fork(value = 1, jvmArgs = {"-Xms512m", "-Xmx1024m"})
@Warmup(iterations = 2, time = 5)
@Measurement(iterations = 3, time = 10)
public class RestApiLatencyBenchmark {

    private PostgreSQLContainer<?> postgres;
    private Connection connection;

    @Setup(Level.Trial)
    public void setUp() throws Exception {
        postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
                .withDatabaseName("carddemo_bench")
                .withUsername("carddemo")
                .withPassword("carddemo")
                .withInitScript("schema.sql");
        postgres.start();

        connection = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());

        // Seed data
        seedAccounts();
        seedCards();
        seedUsers();
    }

    @TearDown(Level.Trial)
    public void tearDown() throws Exception {
        if (connection != null) connection.close();
        if (postgres != null) postgres.stop();
    }

    private void seedAccounts() throws Exception {
        List<Map<String, Object>> accounts = TestFixtureLoader.loadAccounts();
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO accounts (acct_id, active_status, current_balance, credit_limit, " +
                "cash_credit_limit, open_date, expiration_date, reissue_date, curr_cyc_credit, " +
                "curr_cyc_debit, addr_zip, group_id) VALUES (?,?,?,?,?,?::date,?::date,?::date,?,?,?,?) " +
                "ON CONFLICT DO NOTHING")) {
            for (Map<String, Object> acct : accounts) {
                ps.setLong(1, ((Number) acct.get("acctId")).longValue());
                ps.setString(2, (String) acct.get("activeStatus"));
                ps.setBigDecimal(3, new BigDecimal((String) acct.get("currentBalance")));
                ps.setBigDecimal(4, new BigDecimal((String) acct.get("creditLimit")));
                ps.setBigDecimal(5, new BigDecimal((String) acct.get("cashCreditLimit")));
                ps.setString(6, (String) acct.get("openDate"));
                ps.setString(7, (String) acct.get("expirationDate"));
                ps.setString(8, (String) acct.get("reissueDate"));
                ps.setBigDecimal(9, new BigDecimal((String) acct.get("currentCycleCredit")));
                ps.setBigDecimal(10, new BigDecimal((String) acct.get("currentCycleDebit")));
                ps.setString(11, (String) acct.get("addressZip"));
                ps.setString(12, (String) acct.get("groupId"));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void seedCards() throws Exception {
        List<Map<String, Object>> cards = TestFixtureLoader.loadCards();
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO cards (card_number, acct_id, cvv_code, embossed_name, " +
                "expiration_date, active_status) VALUES (?,?,?,?,?::date,?) ON CONFLICT DO NOTHING")) {
            for (Map<String, Object> card : cards) {
                ps.setString(1, (String) card.get("cardNumber"));
                ps.setLong(2, ((Number) card.get("accountId")).longValue());
                ps.setString(3, (String) card.get("cvvCode"));
                ps.setString(4, (String) card.get("embossedName"));
                ps.setString(5, (String) card.get("expirationDate"));
                ps.setString(6, (String) card.get("activeStatus"));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void seedUsers() throws Exception {
        try (Statement st = connection.createStatement()) {
            st.execute("INSERT INTO users (usr_id, usr_fname, usr_lname, usr_pwd, usr_type) VALUES " +
                    "('ADMIN01','Admin','User','$2a$10$hash','A')," +
                    "('USER0001','Regular','User','$2a$10$hash','U') ON CONFLICT DO NOTHING");
        }
    }

    /**
     * COACTVWC: Account view by primary key.
     * CICS: READ DATASET('ACCTDAT') INTO(ACCOUNT-RECORD) RIDFLD(ACCT-ID)
     */
    @Benchmark
    public String accountViewById() throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT acct_id, active_status, current_balance, credit_limit, " +
                "cash_credit_limit, open_date, expiration_date, group_id " +
                "FROM accounts WHERE acct_id = ?")) {
            ps.setLong(1, 1L);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("active_status");
                }
            }
        }
        return null;
    }

    /**
     * COCRDLIC: Card list by account with pagination.
     * CICS: STARTBR DATASET('CARDAIX') RIDFLD(...) + READNEXT loop
     */
    @Benchmark
    public int cardListPaginated() throws SQLException {
        int count = 0;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT card_number, embossed_name, expiration_date, active_status " +
                "FROM cards WHERE acct_id = ? ORDER BY card_number LIMIT 10 OFFSET 0")) {
            ps.setLong(1, 50L);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * COCRDSLC: Card search by partial number.
     * CICS: STARTBR DATASET('CARDDAT') RIDFLD(partial) GTEQ
     */
    @Benchmark
    public int cardSearchByPrefix() throws SQLException {
        int count = 0;
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT card_number, acct_id FROM cards WHERE card_number LIKE ? ORDER BY card_number LIMIT 20")) {
            ps.setString(1, "0500%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * COSGN00C: User authentication lookup.
     * CICS: READ DATASET('USRSEC') INTO(SEC-USER-DATA) RIDFLD(SEC-USR-ID)
     */
    @Benchmark
    public String userAuthLookup() throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT usr_id, usr_pwd, usr_type FROM users WHERE usr_id = ?")) {
            ps.setString(1, "ADMIN01");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("usr_type");
                }
            }
        }
        return null;
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(RestApiLatencyBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}
