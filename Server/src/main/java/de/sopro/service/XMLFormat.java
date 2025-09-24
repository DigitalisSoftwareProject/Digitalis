package de.sopro.service;

import de.sopro.model.Form;

public interface XMLFormat {
    String createXML(Long formId);// EXPORT: DB to XML

    Form saveForm(String xml);// IMPORT: XML to DB

    // Pause
}
