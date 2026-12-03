package com.daviddunn.retirementplanner.application.settings;




public class ApplicationSettings {
    private boolean stateLocalIncomeTaxesEnabled = true;

    public boolean isStateLocalIncomeTaxesEnabled() { return stateLocalIncomeTaxesEnabled; }

    @com.fasterxml.jackson.annotation.JsonSetter
    public void setStateLocalIncomeTaxesEnabled(com.fasterxml.jackson.databind.JsonNode value) {
        if (value == null || !value.isBoolean()) throw new IllegalArgumentException("State tax preference must be a boolean.");
        setStateLocalIncomeTaxesEnabled(value.booleanValue());
    }

    public void setStateLocalIncomeTaxesEnabled(boolean value) { stateLocalIncomeTaxesEnabled = value; }

    private com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode defaultFinancialCalculationMode =
            com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC;

    public com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode getDefaultFinancialCalculationMode() {
        return defaultFinancialCalculationMode;
    }

    public void setDefaultFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode mode) {
        defaultFinancialCalculationMode = java.util.Objects.requireNonNull(mode);
    }
    private java.util.Set<AnalyzerIntroduction> suppressedAnalyzerIntroductions = java.util.Set.of();

    public java.util.Set<AnalyzerIntroduction> getSuppressedAnalyzerIntroductions() { return suppressedAnalyzerIntroductions; }
    public void setSuppressedAnalyzerIntroductions(java.util.Set<AnalyzerIntroduction> values) {
        suppressedAnalyzerIntroductions = values == null ? java.util.Set.of() : java.util.Set.copyOf(values);
    }
    public boolean showsIntroduction(AnalyzerIntroduction kind) {
        return !suppressedAnalyzerIntroductions.contains(java.util.Objects.requireNonNull(kind));
    }

    private ApplicationTheme theme = ApplicationTheme.LIGHT;
    private String defaultPlanDirectory;
    private String defaultExportDirectory;

    public ApplicationTheme getTheme() { return theme; }
    public void setTheme(ApplicationTheme theme) { this.theme = java.util.Objects.requireNonNull(theme); }
    public String getDefaultPlanDirectory() { return defaultPlanDirectory; }
    public void setDefaultPlanDirectory(String directory) {
        if (directory != null && directory.length() > 4096) throw new IllegalArgumentException("Directory preference is too long.");
        defaultPlanDirectory = directory == null || directory.isBlank() ? null : directory;
    }
    public String getDefaultExportDirectory() { return defaultExportDirectory; }
    public void setDefaultExportDirectory(String directory) {
        if (directory != null && directory.length() > 4096) throw new IllegalArgumentException("Directory preference is too long.");
        defaultExportDirectory = directory == null || directory.isBlank() ? null : directory;
    }

    public ApplicationSettings copy() {
        var result = new ApplicationSettings();
        result.defaultFinancialCalculationMode = defaultFinancialCalculationMode;
        result.stateLocalIncomeTaxesEnabled = stateLocalIncomeTaxesEnabled;
        result.suppressedAnalyzerIntroductions = suppressedAnalyzerIntroductions;
        result.theme = theme;
        result.defaultPlanDirectory = defaultPlanDirectory;
        result.defaultExportDirectory = defaultExportDirectory;
        result.automaticallyOpenLastPlan = automaticallyOpenLastPlan;
        result.lastOpenedPlan = lastOpenedPlan;
        return result;
    }

    /**
     * Automatically open the last retirement plan when
     * the application starts.
     */
    private boolean automaticallyOpenLastPlan = true;

    /**
     * Full path to the most recently opened or saved
     * retirement plan.
     */
    private String lastOpenedPlan;

    public ApplicationSettings() {
    }

    public boolean isAutomaticallyOpenLastPlan() {
        return automaticallyOpenLastPlan;
    }

    public void setAutomaticallyOpenLastPlan(
            boolean automaticallyOpenLastPlan) {

        this.automaticallyOpenLastPlan =
                automaticallyOpenLastPlan;
    }

    public String getLastOpenedPlan() {
        return lastOpenedPlan;
    }

    public void setLastOpenedPlan(
            String lastOpenedPlan) {

        this.lastOpenedPlan =
                lastOpenedPlan;
    }

    /**
     * Returns true if a last-opened plan has been recorded.
     */
    public boolean hasLastOpenedPlan() {

        return lastOpenedPlan != null
                && !lastOpenedPlan.isBlank();
    }
}
