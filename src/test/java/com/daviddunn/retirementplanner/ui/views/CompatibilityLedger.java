package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;

/** Access the existing package-private ledger without exposing it to production callers. */
public record CompatibilityLedger(String observation, String rowsDigest) {
    public static void verifySuccession(CompleteProjectionSnapshot snapshot) {
        verifySuccession(snapshot, -1);
    }

    /** A separately identified empty destination has no succession event or receipt. */
    public static void verifySuccession(CompleteProjectionSnapshot snapshot, int inertRothOccurrence) {
        var ledger = new AccountProjectionLedger(snapshot);
        var plan = snapshot.restoreInputs();
        var death = plan.getPlanningAssumptions().getDeathScenarioAssumptions();
        var deceased = death.getDeathScenario() == com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES
                ? "PRIMARY" : "SPOUSE";
        var survivor = deceased.equals("PRIMARY") ? "SPOUSE" : "PRIMARY";
        var accounts = plan.getAccountPortfolio().getAccounts();
        if (inertRothOccurrence >= 0) {
            var inert = assertInstanceOf(com.daviddunn.retirementplanner.domain.financial.RothIRA.class,
                    accounts.get(inertRothOccurrence));
            assertTrue(inert.isModeledDestination());
            assertEquals(deceased, inert.getOwnership().name());
            assertEquals(0, inert.getCurrentBalance().signum());
        }
        for (int i = 0; i < ledger.years().size(); i++) {
            var rows = ledger.rows(i);
            assertEquals(accounts.size(), rows.size());
            for (var row : rows) {
                var account = accounts.get(row.occurrence());
                assertEquals(account.getOwnership(), row.originalOwner());
                assertEquals(account.getName(), row.name());
                assertNotNull(row.opening());
                assertNotNull(row.closing());
                var in = row.recordedIn() == null ? java.math.BigDecimal.ZERO : row.recordedIn();
                var out = row.recordedOut() == null ? java.math.BigDecimal.ZERO : row.recordedOut();
                assertEquals(0, row.opening().add(in).subtract(out).compareTo(row.closing()), row::toString);
                if (!row.originalOwner().name().equals(deceased)) continue;
                if (row.occurrence() == inertRothOccurrence) {
                    assertEquals(0, row.opening().signum());
                    assertEquals(0, row.closing().signum());
                    assertTrue(row.activity().isEmpty());
                    if (row.year() >= death.getDeathYear()) {
                        assertEquals("Unavailable", row.effectiveOwner());
                        assertEquals("Unavailable", row.status());
                    }
                } else if (row.year() > death.getDeathYear()) {
                    assertTrue(row.effectiveOwner().startsWith(survivor), row::toString);
                } else if (row.year() == death.getDeathYear()) {
                    assertTrue(row.status().equals("Restricted") || row.status().equals("Death-year RMD"), row::toString);
                    if (row.status().equals("Restricted")) assertEquals(0, out.signum());
                }
            }
        }
    }

    public static CompatibilityLedger capture(CompleteProjectionSnapshot snapshot) {
        var ledger = new AccountProjectionLedger(snapshot);
        var labels = new LinkedHashSet<String>();
        var rows = new ArrayList<AccountProjectionLedger.Row>();
        for (int i = 0; i < snapshot.annual().years().size(); i++) {
            for (var row : ledger.rows(i)) {
                rows.add(row);
                labels.add(row.status());
                row.activity().forEach(activity -> labels.add(activity.description()));
            }
        }
        return new CompatibilityLedger(rows.size() + " rows " + String.join("; ", labels),
                CompleteProjectionSnapshot.digest(rows.toString()));
    }
}
