package de.sopro.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;




@Configuration // Spring-Konfiguration
public class XmlConfig {


    /*
     * @Bean reports to the container: Please manage this INSTANCE as a Singleton
     * and give it to me when I need an Xml Mapper. Usefull for foreign classes and
     * replaceable in tests :)
     */


    @Bean
    @Qualifier("xmlMapper")
    public XmlMapper xmlMapper() {
        return new XmlMapper(); // Jackson-XML Mapper :)
    }

    @Bean   
    @Qualifier("jsonMapper")
    public ObjectMapper jsonMapper() {
        return new ObjectMapper();
    }

    /**
     * Explizit JSON-Converter definieren
     * Stellt sicher, dass JSON die Standardserialisierung bleibt
     */
    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter() {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(jsonMapper());
        return converter;
    }

}

