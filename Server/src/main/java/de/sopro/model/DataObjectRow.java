package de.sopro.model;

import java.util.List;

public class DataObjectRow {
    private Long id;                // ObjectID für Buttons
    private List<String> values;    // Spaltenwerte

    public DataObjectRow(Long id, List<String> values) {
        this.id = id;
        this.values = values;
    }

    public Long getId() {
        return id;
    }

    public List<String> getValues() {
        return values;
    }
}
