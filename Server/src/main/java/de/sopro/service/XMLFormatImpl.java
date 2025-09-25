package de.sopro.service;
 /* 
import org.springframework.beans.factory.annotation.Autowired;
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
   
    @Autowired
    FormRepository formRepository;

    @Autowired
    XmlMapper xmlMapper; // we get it from @Bean in XmlConfig

    @Override
    @Transactional(readOnly = true)
    // Form exported from DB
    public String createXML(Long formId) {
        /* 
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new IllegalArgumentException("Form not found: " + formId));

        
         * Evtl unnötig da eigtl kein lazyloading
         * if (form.getAttributes() != null)
         * form.getAttributes().size(); // PROBLEM GETTER Fehlt
         

        // Form converted to XML-String
        try {
            return xmlMapper.writeValueAsString(form);
        } catch (Exception e) {
            throw new IllegalStateException("XML export failed", e);
        }
            
    }

    @Override
    // Import
   
    public Form saveForm(String xml) {
        // XML converted to JavaObject
        
        try {
            Form form = xmlMapper.readValue(xml, Form.class);
            // relationships needs to be implemented/restored (bidirectional)
            if (form.getAttributes() != null) {
                form.getAttributes().forEach(a -> a.setForm(form));
            }
            // saves the import-form in DB
            return formRepository.save(form);
        } catch (Exception e) {
            throw new IllegalArgumentException("XML import failed", e);
        }
    }

}
            */

