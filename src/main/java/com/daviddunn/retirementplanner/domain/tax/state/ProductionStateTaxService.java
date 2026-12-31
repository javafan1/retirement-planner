package com.daviddunn.retirementplanner.domain.tax.state;

import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions.CalculationMethod;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import java.util.Map;
import java.util.Objects;

/** Registry for states that can be priced from an ordinary annual tax request. */
public final class ProductionStateTaxService {
    private final Map<StateTaxJurisdiction, StateIncomeTaxCalculator> calculators;

    public ProductionStateTaxService() {
        this(defaultCalculators());
    }

    private static Map<StateTaxJurisdiction, StateIncomeTaxCalculator> defaultCalculators() {
        var registry = new java.util.EnumMap<StateTaxJurisdiction, StateIncomeTaxCalculator>(StateTaxJurisdiction.class);
        registry.put(StateTaxJurisdiction.MI, new MichiganProductionTaxAdapter());
        registry.put(StateTaxJurisdiction.IL, new IllinoisProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.PA, new PennsylvaniaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.IA, new IowaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.AZ, new ArizonaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.NC, new NorthCarolinaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.KY, new KentuckyProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.GA, new GeorgiaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.VA, new VirginiaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.OK, new OklahomaProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.MS, new MississippiProductionTaxCalculator());
        registry.put(StateTaxJurisdiction.AL, new AlabamaProductionTaxCalculator());
        var zeroTax = new NoGeneralIndividualIncomeTaxCalculator();
        for (var jurisdiction : StateTaxJurisdiction.productionChoices()) {
            if (jurisdiction.usesNoGeneralIndividualIncomeTaxModel()) {
                registry.put(jurisdiction, zeroTax);
            }
        }
        return registry;
    }

    /** Immutable calculator configuration, useful for bounded evaluation and contract tests. */
    public ProductionStateTaxService(Map<StateTaxJurisdiction, StateIncomeTaxCalculator> calculators) {
        if (calculators.containsKey(StateTaxJurisdiction.AR)) {
            throw new IllegalArgumentException("Arkansas requires the annual projection and funding proof.");
        }
        if (calculators.keySet().stream().anyMatch(state -> !state.productionAdmitted())) {
            throw new IllegalArgumentException("Unsupported production state tax jurisdiction.");
        }
        this.calculators = Map.copyOf(calculators);
    }

    public void requireRetirement(StateTaxJurisdiction residence,
            com.daviddunn.retirementplanner.domain.projection.DetailedRetirementProfile profile) {
        var adapter = calculators.get(residence);
        if (adapter == null || !adapter.retirementCoverage().supports(profile)) {
            var reason = switch (profile) {
                case ORDINARY_SEP -> "SEP IRA receipt classification";
                case IRA_SUCCESSION, DIRECT_IRA, DIRECT_IRA_DEATH_YEAR, SCHEDULED_ORIGINAL_ROTH_IRA ->
                        "successor IRA qualification";
                case EXPANDED_SUCCESSION -> "mixed retirement and employer plan qualification";
            };
            throw new UnsupportedOperationException(residence.displayName() + " detailed calculation requires verified "
                    + reason + " that is unavailable for this portfolio.");
        }
    }

    public ProductionStateTaxResult calculate(StateTaxCalculationRequest request) {
        Objects.requireNonNull(request);
        if (request.assumptions().calculationMethod() != CalculationMethod.SIMPLIFIED_STATE_ESTIMATE) {
            throw new IllegalArgumentException("Unsupported production state tax calculation method.");
        }
        var calculator = calculators.get(request.assumptions().jurisdiction());
        if (calculator == null) {
            throw new IllegalArgumentException("Unsupported production state tax jurisdiction.");
        }
        var result = Objects.requireNonNull(calculator.calculate(request));
        if (result.jurisdiction() != request.assumptions().jurisdiction()
                || result.calculationMethod() != request.assumptions().calculationMethod()) {
            throw new IllegalStateException("State calculator returned inconsistent routing metadata.");
        }
        return result;
    }
}
