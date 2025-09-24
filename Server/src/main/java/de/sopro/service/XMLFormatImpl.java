package de.sopro.service;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import de.sopro.repository.FormRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional

public class XMLFormatImpl implements XMLFormat {

    private final FormRepository formRepository;
    private final XmlMapper xmlMapper; // we get it from @Bean

}
