package com.eco_tech.eco_tech_e_commerce_site.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**tells springboot where to find the image files*/
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/phones/**")
                .addResourceLocations("classpath:/static/CSS/phone_images/");

        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/CSS/");
    }
}
