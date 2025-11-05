package com.sky.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.sky.interceptor.JwtTokenAdminInterceptor;
import com.sky.interceptor.JwtTokenUserInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Web MVC配置类
 * 配置Spring MVC相关组件，包括拦截器、跨域、静态资源、消息转换器等
 * 配置Knife4j接口文档生成
 * 
 * @author sky
 * @since 2024-01-01
 */
@Configuration
@Slf4j
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;
    
    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    /**
     * 注册自定义拦截器
     * 注册JWT令牌校验拦截器，分别拦截管理端和用户端的请求
     * 
     * @param registry 拦截器注册表
     */
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");
                
        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .excludePathPatterns("/user/user/login")
                .excludePathPatterns("/user/shop/status")
                .excludePathPatterns("/user/category/list")
                .excludePathPatterns("/user/dish/list")
                .excludePathPatterns("/user/setmeal/list");
                // 购物车、地址簿、订单接口都需要JWT验证（必须登录）
    }

    /**
     * 配置跨域请求
     * 允许所有来源的跨域请求，支持GET、POST、PUT、DELETE、OPTIONS等方法
     * 
     * @param registry CORS注册表
     */
    @Override
    protected void addCorsMappings(CorsRegistry registry) {
        log.info("配置跨域请求...");
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 配置HiddenHttpMethodFilter支持PUT、DELETE等请求方法
     * 前端可以通过POST请求 + _method参数来模拟PUT、DELETE请求
     * 
     * @return HiddenHttpMethodFilter 过滤器实例
     */
    @Bean
    public HiddenHttpMethodFilter hiddenHttpMethodFilter() {
        log.info("配置 HiddenHttpMethodFilter...");
        return new HiddenHttpMethodFilter();
    }

    /**
     * 通过Knife4j生成接口文档
     * 配置Swagger接口文档，扫描com.sky.controller包下的所有Controller
     * 
     * @return Docket Swagger配置对象
     */
    @Bean
    public Docket docket() {
        ApiInfo apiInfo = new ApiInfoBuilder()
                .title("苍穹外卖项目接口文档")
                .version("2.0")
                .description("苍穹外卖项目接口文档")
                .build();
        Docket docket = new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller"))
                .paths(PathSelectors.any())
                .build();
        return docket;
    }

    /**
     * 设置静态资源映射
     * 配置Knife4j文档资源和本地文件上传目录的静态资源访问路径
     * 
     * @param registry 资源处理器注册表
     */
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        // 配置本地文件上传目录的静态资源映射
        registry.addResourceHandler("/upload/**").addResourceLocations("file:d:/gym/realwaimai/upload/");
        log.info("配置本地文件上传目录的静态资源映射...");
    }

    /**
     * 扩展Spring MVC框架的消息转换器
     * 配置Jackson消息转换器，统一处理LocalDateTime的序列化和反序列化格式
     * 日期时间格式：yyyy-MM-dd HH:mm:ss
     * 
     * @param converters 消息转换器列表
     */
    @Override
    protected void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        log.info("扩展消息转换器...");
        //创建一个消息转换器
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        
        //创建 ObjectMapper 对象
        ObjectMapper objectMapper = new ObjectMapper();
        
        //配置 JavaTimeModule 来处理 Java 8 日期时间类型
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        //配置 LocalDateTime 的序列化格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
        
        //注册模块
        objectMapper.registerModule(javaTimeModule);
        
        //设置消息转换器的 ObjectMapper
        converter.setObjectMapper(objectMapper);
        
        //将消息转换器添加到列表的第一位（优先级最高）
        converters.add(0, converter);
    }
}
