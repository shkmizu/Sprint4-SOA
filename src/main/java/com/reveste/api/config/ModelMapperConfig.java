package com.reveste.api.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do ModelMapper para conversão entre entidades e DTOs.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas pela configuração do ModelMapper
 * - Dependency Inversion: Fornece abstração para mapeamento de objetos
 */
@Configuration
public class ModelMapperConfig {

    /**
     * Bean do ModelMapper configurado
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        
        // Configurações do ModelMapper
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);
        
        return mapper;
    }
}

