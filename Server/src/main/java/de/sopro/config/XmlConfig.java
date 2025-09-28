package de.sopro.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

//@Configuration // Spring-Konfiguration
public class XmlConfig {


    /*
     * @Bean reports to the container: Please manage this INSTANCE as a Singleton
     * and give it to me when I need an Xml Mapper. Usefull for foreign classes and
     * replaceable in tests :)
     */

     /* 
    @Bean
    
    public XmlMapper xmlMapper() {
        return new XmlMapper(); // Jackson-XML Mapper :)
    }
    */   
}

