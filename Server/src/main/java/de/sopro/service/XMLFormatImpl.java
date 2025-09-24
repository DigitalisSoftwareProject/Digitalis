package de.sopro.service;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import de.sopro.repository.FormRepository;
//import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

//Experiment:
import de.sopro.model.Form;

@Service
@RequiredArgsConstructor
@Transactional

public class XMLFormatImpl implements XMLFormat {

    private final FormRepository formRepository;
    private final XmlMapper xmlMapper; // we get it from @Bean in XmlConfig

    @Override
    @Transactional(readOnly = true)
    // Export
    public String createXml(Long formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new IllegalArgumentException("Form not found: " + formId));

        // Evtl unnötig
        if (form.getAttributes() != null)
            form.getAttributes().size(); // PROBLEM GETTER Fehlt

        // delivers XML-String
        try {
            return xmlMapper.writeValueAsString(form);
        } catch (Exception e) {
            throw new IllegalStateException("XML export failed", e);
        }
    }

    @Override
    // Import
    public Form saveForm(String xml) {
        // XML->Java
        try {
            Form form = xmlMapper.readValue(xml, Form.class);
            // relationships needs to be implemented/restored
            if (form.getAttributes() != null) {
                form.getAttributes().forEach(a -> a.setForm(form));
            }
            // saves the import-form
            return formRepository.save(form);
        } catch (Exception e) {
            throw new IllegalArgumentException("XML import failed", e);
        }
    }
}
