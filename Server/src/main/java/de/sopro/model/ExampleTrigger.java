package de.sopro.model;

public class ExampleTrigger {
    private Conditiontype vergleichsart;
    private String vergleichswert;
    private Action aktion;

    public ExampleTrigger(Conditiontype vergleichsart, String vergleichswert, Action aktion) {
        this.vergleichsart = vergleichsart;
        this.vergleichswert = vergleichswert;
        this.aktion = aktion;
    }

    public Conditiontype getVergleichsart() {
        return vergleichsart;
    }

    public String getVergleichswert() {
        return vergleichswert;
    }

    public Action getAktion() {
        return aktion;
    }
}
