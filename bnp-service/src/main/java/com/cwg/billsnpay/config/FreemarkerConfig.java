package com.cwg.billsnpay.config;

import freemarker.template.DefaultObjectWrapperBuilder;
import freemarker.template.TemplateExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.io.File;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 5/16/17 12:57 PM
 * use freemarker for all application templates
 */

@Configuration
public class FreemarkerConfig {


    @Value("${freemarker.config.template.dir}")
    private String templateDirectory;

    @Bean
    @Scope("singleton")
    public freemarker.template.Configuration freemarkerConfiguration()
            throws Exception{

        freemarker.template.Configuration cfg =
                new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_23);
        cfg.setDirectoryForTemplateLoading(new File(templateDirectory));
        cfg.setDefaultEncoding("UTF-8");

        DefaultObjectWrapperBuilder factory = new
                DefaultObjectWrapperBuilder(freemarker.template.Configuration.VERSION_2_3_23);
        factory.setSimpleMapWrapper(true);

        cfg.setObjectWrapper(factory.build());
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);

        return cfg;
    }
}
