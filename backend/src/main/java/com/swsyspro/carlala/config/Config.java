package com.swsyspro.carlala.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/***
 * Diese Klasse ist zustaendig fuer Konfiguration im Spring Container.
 */

@Configuration
public class Config
{
    /**
     * Einbinden in den Spring-Kontext des Modellmapper.
     * Konvertieren und Abgleichen von verschiedenen Objekten.
     * @return Intanz von {@link ModelMapper}
     */
    @Bean
    public ModelMapper modelMapper(){
        return new ModelMapper();
    }
}
