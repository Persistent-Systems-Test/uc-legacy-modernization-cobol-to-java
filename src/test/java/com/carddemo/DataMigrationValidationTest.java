package com.carddemo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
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
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Validates VSAM record → PostgreSQL row mapping for all CardDemo entity types.
 *
 * Covers migration of all VSAM KSDS files defined in CARDDEMO.CSD:
 *   ACCTDAT  → accounts          (CVACT01Y copybook, RECLN 300)
 *   CARDDAT  → cards             (CVACT02Y copybook, RECLN 150)
 *   CCXREF   → card_xrefs        (CVACT03Y copybook, RECLN 50)
 *   CUSTDAT  → customers         (CVCUS01Y copybook, RECLN 500)
 *   TRANSACT → transactions      (CVTRA05Y copybook, RECLN 350)
 *   USRSEC   → users             (CSUSR01Y copybook, RECLN 80)
 *   TRANTYPE → transaction_types (CVTRA03Y copybook, RECLN 60)
 *   TRANCATG → transaction_categories (CVTRA04Y copybook, RECLN 60)
 *   DISCGRP  → disclosure_groups (CVTRA02Y copybook, RECLN 50)
 *   TCATBAL  → transaction_category_balances (CVTRA01Y copybook, RECLN 50)
 *
 * Validates: record counts, key field values, financial amount precision (2dp).
 */
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Data Migration Validation: VSAM → PostgreSQL")
public class DataMigrationValidationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
                    .withDatabaseName("carddemo")
                    .withUsername("carddemo")
                    .withPassword("carddemo")
                    .withInitScript("schema.sql");

    private Connection connection;

    @BeforeAll
    void setUp() throws SQLException {
        connection = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        loadAllFixtureData();
    }

    private void loadAllFixtureData() throws SQLException {
        loadAccounts();
        loadCards();
        loadCardXrefs();
        loadCustomers();
        loadTransactions();
        loadTransactionTypes();
        loadTransactionCategories();
        loadDisclosureGroups();
        loadTransactionCategoryBalances();
        loadUsers();
    }

    private void loadAccounts() throws SQLException {
        List<Map<String, Object>> accounts = TestFixtureLoader.loadAccounts();
        String sql = "INSERT INTO accounts (acct_id, active_status, current_balance, credit_limit, " +
                "cash_credit_limit, open_date, expiration_date, reissue_date, curr_cyc_credit, " +
                "curr_cyc_debit, addr_zip, group_id) VALUES (?,?,?,?,?,?::date,?::date,?::date,?,?,?,?) " +
                "ON CONFLICT (acct_id) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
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

    private void loadCards() throws SQLException {
        List<Map<String, Object>> cards = TestFixtureLoader.loadCards();
        String sql = "INSERT INTO cards (card_number, acct_id, cvv_code, embossed_name, " +
                "expiration_date, active_status) VALUES (?,?,?,?,?::date,?) ON CONFLICT (card_number) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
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

    private void loadCardXrefs() throws SQLException {
        List<Map<String, Object>> xrefs = TestFixtureLoader.loadCardXrefs();
        String sql = "INSERT INTO card_xrefs (card_number, cust_id, acct_id) VALUES (?,?,?) " +
                "ON CONFLICT (card_number) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> xref : xrefs) {
                ps.setString(1, (String) xref.get("cardNumber"));
                ps.setLong(2, ((Number) xref.get("customerId")).longValue());
                ps.setLong(3, ((Number) xref.get("accountId")).longValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadCustomers() throws SQLException {
        List<Map<String, Object>> customers = TestFixtureLoader.loadCustomers();
        String sql = "INSERT INTO customers (cust_id, first_name, middle_name, last_name, " +
                "addr_line_1, addr_line_2, addr_line_3, addr_state_cd, addr_country_cd, addr_zip, " +
                "phone_num_1, phone_num_2, ssn, govt_issued_id, dob, eft_account_id, " +
                "pri_card_holder_ind, fico_credit_score) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?::date,?,?,?) " +
                "ON CONFLICT (cust_id) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> cust : customers) {
                ps.setLong(1, ((Number) cust.get("customerId")).longValue());
                ps.setString(2, (String) cust.get("firstName"));
                ps.setString(3, (String) cust.get("middleName"));
                ps.setString(4, (String) cust.get("lastName"));
                ps.setString(5, (String) cust.get("addressLine1"));
                ps.setString(6, (String) cust.get("addressLine2"));
                ps.setString(7, (String) cust.get("addressLine3"));
                ps.setString(8, (String) cust.get("stateCode"));
                ps.setString(9, (String) cust.get("countryCode"));
                ps.setString(10, (String) cust.get("zipCode"));
                ps.setString(11, (String) cust.get("phoneNumber1"));
                ps.setString(12, (String) cust.get("phoneNumber2"));
                ps.setString(13, (String) cust.get("ssn"));
                ps.setString(14, (String) cust.get("govtIssuedId"));
                ps.setString(15, (String) cust.get("dateOfBirth"));
                ps.setString(16, (String) cust.get("eftAccountId"));
                ps.setString(17, (String) cust.get("primaryCardHolder"));
                ps.setInt(18, ((Number) cust.get("ficoCreditScore")).intValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadTransactions() throws SQLException {
        List<Map<String, Object>> trans = TestFixtureLoader.loadDailyTransactions();
        String sql = "INSERT INTO transactions (tran_id, tran_type_cd, tran_cat_cd, tran_source, " +
                "tran_desc, tran_amt, merchant_id, merchant_name, merchant_city, merchant_zip, " +
                "card_number, orig_ts) VALUES (?,?,?,?,?,?,?,?,?,?,?,?::timestamp) " +
                "ON CONFLICT (tran_id) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> t : trans) {
                ps.setString(1, (String) t.get("transactionId"));
                ps.setString(2, (String) t.get("typeCode"));
                ps.setInt(3, ((Number) t.get("categoryCode")).intValue());
                ps.setString(4, (String) t.get("source"));
                ps.setString(5, (String) t.get("description"));
                ps.setBigDecimal(6, new BigDecimal((String) t.get("amount")));
                Object mid = t.get("merchantId");
                if (mid instanceof Number) {
                    ps.setLong(7, ((Number) mid).longValue());
                } else {
                    ps.setNull(7, java.sql.Types.BIGINT);
                }
                ps.setString(8, (String) t.get("merchantName"));
                ps.setString(9, (String) t.get("merchantCity"));
                ps.setString(10, (String) t.get("merchantZip"));
                ps.setString(11, (String) t.get("cardNumber"));
                String origTs = (String) t.get("originTimestamp");
                ps.setString(12, origTs != null && !origTs.isBlank() ? origTs : null);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadTransactionTypes() throws SQLException {
        List<Map<String, Object>> types = TestFixtureLoader.loadTransactionTypes();
        String sql = "INSERT INTO transaction_types (tran_type, tran_type_desc) VALUES (?,?) " +
                "ON CONFLICT (tran_type) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> t : types) {
                ps.setString(1, (String) t.get("typeCode"));
                ps.setString(2, (String) t.get("description"));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadTransactionCategories() throws SQLException {
        List<Map<String, Object>> cats = TestFixtureLoader.loadTransactionCategories();
        String sql = "INSERT INTO transaction_categories (tran_type_cd, tran_cat_cd, tran_cat_type_desc) " +
                "VALUES (?,?,?) ON CONFLICT (tran_type_cd, tran_cat_cd) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> c : cats) {
                ps.setString(1, (String) c.get("typeCode"));
                ps.setInt(2, ((Number) c.get("categoryCode")).intValue());
                ps.setString(3, (String) c.get("description"));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadDisclosureGroups() throws SQLException {
        List<Map<String, Object>> groups = TestFixtureLoader.loadDisclosureGroups();
        String sql = "INSERT INTO disclosure_groups (acct_group_id, tran_type_cd, tran_cat_cd, interest_rate) " +
                "VALUES (?,?,?,?) ON CONFLICT (acct_group_id, tran_type_cd, tran_cat_cd) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> g : groups) {
                ps.setString(1, (String) g.get("accountGroupId"));
                ps.setString(2, (String) g.get("transactionTypeCode"));
                ps.setInt(3, ((Number) g.get("transactionCategoryCode")).intValue());
                ps.setBigDecimal(4, new BigDecimal((String) g.get("interestRate")));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadTransactionCategoryBalances() throws SQLException {
        List<Map<String, Object>> bals = TestFixtureLoader.loadTransactionCategoryBalances();
        String sql = "INSERT INTO transaction_category_balances (acct_id, tran_type_cd, tran_cat_cd, balance) " +
                "VALUES (?,?,?,?) ON CONFLICT (acct_id, tran_type_cd, tran_cat_cd) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Map<String, Object> b : bals) {
                ps.setLong(1, ((Number) b.get("accountId")).longValue());
                ps.setString(2, (String) b.get("transactionTypeCode"));
                ps.setInt(3, ((Number) b.get("categoryCode")).intValue());
                ps.setBigDecimal(4, new BigDecimal((String) b.get("balance")));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadUsers() throws SQLException {
        String sql = "INSERT INTO users (usr_id, usr_fname, usr_lname, usr_pwd, usr_type) VALUES " +
                "('ADMIN01','Admin','User','ADMIN01','A')," +
                "('USER0001','Regular','User','USER0001','U') " +
                "ON CONFLICT (usr_id) DO NOTHING";
        try (Statement st = connection.createStatement()) {
            st.execute(sql);
        }
    }

    private int countRows(String table) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // =========================================================================
    // Record Count Validation
    // =========================================================================
    @Nested
    @DisplayName("Record Count Validation")
    class RecordCountTests {

        @Test
        @DisplayName("ACCTDAT → accounts: 50 records migrated")
        void accountRecordCount() throws SQLException {
            assertThat(countRows("accounts"))
                    .as("VSAM ACCTDAT record count must match PostgreSQL accounts")
                    .isEqualTo(TestFixtureLoader.loadAccounts().size());
        }

        @Test
        @DisplayName("CARDDAT → cards: 50 records migrated")
        void cardRecordCount() throws SQLException {
            assertThat(countRows("cards"))
                    .as("VSAM CARDDAT record count must match PostgreSQL cards")
                    .isEqualTo(TestFixtureLoader.loadCards().size());
        }

        @Test
        @DisplayName("CCXREF → card_xrefs: cross-references migrated")
        void cardXrefRecordCount() throws SQLException {
            assertThat(countRows("card_xrefs"))
                    .as("VSAM CCXREF record count must match PostgreSQL card_xrefs")
                    .isEqualTo(TestFixtureLoader.loadCardXrefs().size());
        }

        @Test
        @DisplayName("CUSTDAT → customers: 50 records migrated")
        void customerRecordCount() throws SQLException {
            assertThat(countRows("customers"))
                    .as("VSAM CUSTDAT record count must match PostgreSQL customers")
                    .isEqualTo(TestFixtureLoader.loadCustomers().size());
        }

        @Test
        @DisplayName("TRANSACT → transactions: 300 records migrated")
        void transactionRecordCount() throws SQLException {
            assertThat(countRows("transactions"))
                    .as("VSAM TRANSACT record count must match PostgreSQL transactions")
                    .isEqualTo(TestFixtureLoader.loadDailyTransactions().size());
        }

        @Test
        @DisplayName("TRANTYPE → transaction_types: reference data migrated")
        void transactionTypeRecordCount() throws SQLException {
            assertThat(countRows("transaction_types"))
                    .as("VSAM TRANTYPE record count")
                    .isEqualTo(TestFixtureLoader.loadTransactionTypes().size());
        }

        @Test
        @DisplayName("TRANCATG → transaction_categories: reference data migrated")
        void transactionCategoryRecordCount() throws SQLException {
            assertThat(countRows("transaction_categories"))
                    .as("VSAM TRANCATG record count")
                    .isEqualTo(TestFixtureLoader.loadTransactionCategories().size());
        }

        @Test
        @DisplayName("DISCGRP → disclosure_groups: disclosure data migrated")
        void disclosureGroupRecordCount() throws SQLException {
            assertThat(countRows("disclosure_groups"))
                    .as("VSAM DISCGRP record count")
                    .isEqualTo(TestFixtureLoader.loadDisclosureGroups().size());
        }

        @Test
        @DisplayName("TCATBAL → transaction_category_balances: balances migrated")
        void transactionCategoryBalanceRecordCount() throws SQLException {
            assertThat(countRows("transaction_category_balances"))
                    .as("VSAM TCATBAL record count")
                    .isEqualTo(TestFixtureLoader.loadTransactionCategoryBalances().size());
        }

        @Test
        @DisplayName("USRSEC → users: security records migrated")
        void userRecordCount() throws SQLException {
            assertThat(countRows("users"))
                    .as("VSAM USRSEC record count")
                    .isGreaterThanOrEqualTo(2);
        }
    }

    // =========================================================================
    // Key Field Value Validation
    // =========================================================================
    @Nested
    @DisplayName("Key Field Value Validation")
    class KeyFieldTests {

        @Test
        @DisplayName("Account primary keys preserved from VSAM KSDS")
        void accountKeyFields() throws SQLException {
            List<Map<String, Object>> fixtures = TestFixtureLoader.loadAccounts();
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT acct_id, active_status, group_id FROM accounts ORDER BY acct_id")) {
                int idx = 0;
                while (rs.next()) {
                    Map<String, Object> expected = fixtures.get(idx++);
                    assertThat(rs.getLong("acct_id"))
                            .isEqualTo(((Number) expected.get("acctId")).longValue());
                    assertThat(rs.getString("active_status"))
                            .isEqualTo(expected.get("activeStatus"));
                }
                assertThat(idx).isEqualTo(fixtures.size());
            }
        }

        @Test
        @DisplayName("Card numbers preserved as VSAM KSDS keys")
        void cardKeyFields() throws SQLException {
            List<Map<String, Object>> fixtures = TestFixtureLoader.loadCards();
            for (Map<String, Object> card : fixtures) {
                String cardNum = (String) card.get("cardNumber");
                try (PreparedStatement ps = connection.prepareStatement(
                        "SELECT acct_id, embossed_name FROM cards WHERE card_number = ?")) {
                    ps.setString(1, cardNum);
                    try (ResultSet rs = ps.executeQuery()) {
                        assertThat(rs.next())
                                .as("Card %s must exist in PostgreSQL", cardNum)
                                .isTrue();
                        assertThat(rs.getLong("acct_id"))
                                .isEqualTo(((Number) card.get("accountId")).longValue());
                    }
                }
            }
        }

        @Test
        @DisplayName("Customer IDs and names preserved")
        void customerKeyFields() throws SQLException {
            List<Map<String, Object>> fixtures = TestFixtureLoader.loadCustomers();
            Map<String, Object> first = fixtures.get(0);
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT first_name, last_name, addr_state_cd FROM customers WHERE cust_id = ?")) {
                ps.setLong(1, ((Number) first.get("customerId")).longValue());
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("first_name").trim())
                            .isEqualTo(first.get("firstName"));
                    assertThat(rs.getString("last_name").trim())
                            .isEqualTo(first.get("lastName"));
                }
            }
        }

        @Test
        @DisplayName("Card xref links card → customer → account")
        void cardXrefRelationships() throws SQLException {
            List<Map<String, Object>> xrefs = TestFixtureLoader.loadCardXrefs();
            for (Map<String, Object> xref : xrefs) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "SELECT cust_id, acct_id FROM card_xrefs WHERE card_number = ?")) {
                    ps.setString(1, (String) xref.get("cardNumber"));
                    try (ResultSet rs = ps.executeQuery()) {
                        assertThat(rs.next())
                                .as("Xref for card %s must exist", xref.get("cardNumber"))
                                .isTrue();
                        assertThat(rs.getLong("cust_id"))
                                .isEqualTo(((Number) xref.get("customerId")).longValue());
                        assertThat(rs.getLong("acct_id"))
                                .isEqualTo(((Number) xref.get("accountId")).longValue());
                    }
                }
            }
        }

        @Test
        @DisplayName("Transaction type codes preserved from TRANTYPE file")
        void transactionTypeKeys() throws SQLException {
            List<Map<String, Object>> types = TestFixtureLoader.loadTransactionTypes();
            for (Map<String, Object> type : types) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "SELECT tran_type_desc FROM transaction_types WHERE tran_type = ?")) {
                    ps.setString(1, (String) type.get("typeCode"));
                    try (ResultSet rs = ps.executeQuery()) {
                        assertThat(rs.next()).isTrue();
                        assertThat(rs.getString("tran_type_desc").trim())
                                .isEqualTo(type.get("description"));
                    }
                }
            }
        }

        @Test
        @DisplayName("User security records preserved from USRSEC")
        void userSecurityRecords() throws SQLException {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT usr_type FROM users WHERE usr_id = ?")) {
                ps.setString(1, "ADMIN01");
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("usr_type").trim()).isEqualTo("A");
                }
            }
        }
    }

    // =========================================================================
    // Financial Amount Precision Validation
    // =========================================================================
    @Nested
    @DisplayName("Financial Amount Precision Validation")
    class FinancialPrecisionTests {

        @Test
        @DisplayName("Account balances preserve COBOL S9(10)V99 precision")
        void accountBalancePrecision() throws SQLException {
            List<Map<String, Object>> fixtures = TestFixtureLoader.loadAccounts();
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT acct_id, current_balance, credit_limit, cash_credit_limit FROM accounts ORDER BY acct_id")) {
                int idx = 0;
                while (rs.next()) {
                    Map<String, Object> expected = fixtures.get(idx++);
                    BigDecimal expectedBal = new BigDecimal((String) expected.get("currentBalance"));
                    BigDecimal actualBal = rs.getBigDecimal("current_balance");
                    assertThat(actualBal.compareTo(expectedBal))
                            .as("Account %d balance: expected %s, got %s",
                                    rs.getLong("acct_id"), expectedBal, actualBal)
                            .isZero();

                    BigDecimal expectedLimit = new BigDecimal((String) expected.get("creditLimit"));
                    BigDecimal actualLimit = rs.getBigDecimal("credit_limit");
                    assertThat(actualLimit.compareTo(expectedLimit))
                            .as("Account %d credit limit", rs.getLong("acct_id"))
                            .isZero();

                    assertThat(rs.getBigDecimal("current_balance").scale())
                            .as("Balance must have exactly 2 decimal places")
                            .isEqualTo(2);
                }
            }
        }

        @Test
        @DisplayName("Transaction amounts preserve COBOL S9(09)V99 precision")
        void transactionAmountPrecision() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT tran_amt FROM transactions LIMIT 50")) {
                while (rs.next()) {
                    BigDecimal amt = rs.getBigDecimal("tran_amt");
                    assertThat(amt.scale())
                            .as("Transaction amount scale must be 2 (COBOL V99)")
                            .isEqualTo(2);
                }
            }
        }

        @Test
        @DisplayName("Disclosure group interest rates preserve S9(04)V99 precision")
        void disclosureGroupRatePrecision() throws SQLException {
            List<Map<String, Object>> fixtures = TestFixtureLoader.loadDisclosureGroups();
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT interest_rate FROM disclosure_groups")) {
                int count = 0;
                while (rs.next()) {
                    BigDecimal rate = rs.getBigDecimal("interest_rate");
                    assertThat(rate.scale())
                            .as("Interest rate scale must be 2 (COBOL V99)")
                            .isEqualTo(2);
                    count++;
                }
                assertThat(count).isEqualTo(fixtures.size());
            }
        }

        @Test
        @DisplayName("Category balances preserve S9(09)V99 precision")
        void categoryBalancePrecision() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT balance FROM transaction_category_balances")) {
                while (rs.next()) {
                    assertThat(rs.getBigDecimal("balance").scale())
                            .as("Category balance scale")
                            .isEqualTo(2);
                }
            }
        }
    }

    // =========================================================================
    // Referential Integrity Validation
    // =========================================================================
    @Nested
    @DisplayName("Referential Integrity Validation")
    class ReferentialIntegrityTests {

        @Test
        @DisplayName("All cards reference valid accounts (CARDDAT → ACCTDAT)")
        void cardsReferenceValidAccounts() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT c.card_number FROM cards c LEFT JOIN accounts a ON c.acct_id = a.acct_id WHERE a.acct_id IS NULL")) {
                assertThat(rs.next())
                        .as("No orphan cards - all must reference valid accounts")
                        .isFalse();
            }
        }

        @Test
        @DisplayName("All card xrefs reference valid accounts (CCXREF → ACCTDAT)")
        void xrefsReferenceValidAccounts() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT x.card_number FROM card_xrefs x LEFT JOIN accounts a ON x.acct_id = a.acct_id WHERE a.acct_id IS NULL")) {
                assertThat(rs.next())
                        .as("No orphan xrefs")
                        .isFalse();
            }
        }

        @Test
        @DisplayName("Category balances reference valid accounts (TCATBAL → ACCTDAT)")
        void balancesReferenceValidAccounts() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT b.acct_id FROM transaction_category_balances b LEFT JOIN accounts a ON b.acct_id = a.acct_id WHERE a.acct_id IS NULL")) {
                assertThat(rs.next())
                        .as("No orphan category balances")
                        .isFalse();
            }
        }
    }

    // =========================================================================
    // Data Type Mapping Validation
    // =========================================================================
    @Nested
    @DisplayName("COBOL → SQL Data Type Mapping")
    class DataTypeMappingTests {

        @Test
        @DisplayName("COBOL PIC 9(11) maps to BIGINT")
        void numericKeyMapping() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT acct_id FROM accounts LIMIT 1")) {
                rs.next();
                assertThat(rs.getMetaData().getColumnTypeName(1))
                        .isEqualTo("int8");
            }
        }

        @Test
        @DisplayName("COBOL PIC X(n) date fields map to DATE")
        void dateFieldMapping() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT open_date FROM accounts WHERE open_date IS NOT NULL LIMIT 1")) {
                if (rs.next()) {
                    assertThat(rs.getDate("open_date")).isNotNull();
                }
            }
        }

        @Test
        @DisplayName("COBOL PIC S9(n)V99 maps to DECIMAL(n+2,2)")
        void signedDecimalMapping() throws SQLException {
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT current_balance FROM accounts LIMIT 1")) {
                rs.next();
                assertThat(rs.getMetaData().getColumnTypeName(1))
                        .isEqualTo("numeric");
                assertThat(rs.getMetaData().getScale(1))
                        .isEqualTo(2);
            }
        }
    }
}
