package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import java.util.ArrayList;
import java.util.LinkedHashSet;

/** Access the existing package-private ledger without exposing it to production callers. */
public record CompatibilityLedger(String observation, String rowsDigest) {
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
