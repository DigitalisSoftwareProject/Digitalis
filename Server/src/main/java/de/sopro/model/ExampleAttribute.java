package de.sopro.model;

public class ExampleAttribute {
    private String name;
    private String dataType;
    private Boolean required;

    public ExampleAttribute(String name, String dataType, Boolean required){
        this.name = name;
        this.dataType = dataType;
        this.required = required;
    }

    public String getName() {
        return name;
    }

    public String getDataType() {
        return dataType;
    }

    public Boolean getRequired() {
        return required;
    }
}
