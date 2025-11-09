package com.linhkien_pc.linhkien_pc_backend.common.util;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperUtil {

    /**
     * Cấu hình ModelMapper Bean.
     * Spring sẽ tự động inject Bean này khi bạn @Autowired ModelMapper
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        
        // Cấu hình chiến lược khớp: STRICT
        // Yêu cầu tên trường giữa Entity và DTO phải khớp 100%
        // (Tránh ModelMapper tự động khớp sai trường)
        modelMapper.getConfiguration()
                   .setMatchingStrategy(MatchingStrategies.STRICT);
                   
        return modelMapper;
    }
}