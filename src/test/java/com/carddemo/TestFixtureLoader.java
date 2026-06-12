package com.carddemo;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Loads parsed COBOL fixture data (from app/data/ASCII/ → JSON) for test assertions.
 * Each fixture corresponds to a VSAM KSDS file in the original mainframe system.
 */
public final class TestFixtureLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestFixtureLoader() {}

    public static List<Map<String, Object>> loadFixture(String fixtureName) {
        String path = "fixtures/" + fixtureName + ".json";
        try (InputStream is = TestFixtureLoader.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new IllegalArgumentException("Fixture not found: " + path);
            }
            return MAPPER.readValue(is, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to load fixture: " + path, e);
        }
    }

    public static List<Map<String, Object>> loadAccounts() {
        return loadFixture("accounts");
    }

    public static List<Map<String, Object>> loadCards() {
        return loadFixture("cards");
    }

    public static List<Map<String, Object>> loadCardXrefs() {
        return loadFixture("card_xrefs");
    }

    public static List<Map<String, Object>> loadCustomers() {
        return loadFixture("customers");
    }

    public static List<Map<String, Object>> loadDailyTransactions() {
        return loadFixture("daily_transactions");
    }

    public static List<Map<String, Object>> loadTransactionTypes() {
        return loadFixture("transaction_types");
    }

    public static List<Map<String, Object>> loadTransactionCategories() {
        return loadFixture("transaction_categories");
    }

    public static List<Map<String, Object>> loadDisclosureGroups() {
        return loadFixture("disclosure_groups");
    }

    public static List<Map<String, Object>> loadTransactionCategoryBalances() {
        return loadFixture("transaction_category_balances");
    }
}
