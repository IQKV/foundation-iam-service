package com.iqkv.foundation.iamservice.infrastructure.config;

import java.util.UUID;
import javax.sql.DataSource;

import com.iqkv.foundation.mybatis.util.UuidTypeHandler;
import com.iqkv.foundation.tenancy.MyBatisSchemaInterceptor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

/**
 * MyBatis configuration: registers the schema interceptor and configures mapper locations.
 *
 */
@Configuration
@MapperScan(
    basePackages = {
        "com.iqkv.foundation.iamservice.announcement",
        "com.iqkv.foundation.iamservice.authentication",
        "com.iqkv.foundation.iamservice.ban",
        "com.iqkv.foundation.iamservice.denylist",
        "com.iqkv.foundation.iamservice.email",
        "com.iqkv.foundation.iamservice.invitation",
        "com.iqkv.foundation.iamservice.locale",
        "com.iqkv.foundation.iamservice.lockout",
        "com.iqkv.foundation.iamservice.magiclink",
        "com.iqkv.foundation.iamservice.membership",
        "com.iqkv.foundation.iamservice.notification",
        "com.iqkv.foundation.iamservice.oauth2",
        "com.iqkv.foundation.iamservice.passwordreset",
        "com.iqkv.foundation.iamservice.platformauthority",
        "com.iqkv.foundation.iamservice.platformnote",
        "com.iqkv.foundation.iamservice.team",
        "com.iqkv.foundation.iamservice.tenant",
        "com.iqkv.foundation.iamservice.user"
    },
    annotationClass = Mapper.class
)
public class MyBatisConfig {

  @Bean
  public SqlSessionFactory sqlSessionFactory(final DataSource dataSource) throws Exception {
    final SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
    factory.setDataSource(dataSource);
    factory.setMapperLocations(
        new PathMatchingResourcePatternResolver()
            .getResources("classpath:mappers/**/*.xml")
    );

    final org.apache.ibatis.session.Configuration config =
        new org.apache.ibatis.session.Configuration();
    config.setMapUnderscoreToCamelCase(true);
    config.addInterceptor(new MyBatisSchemaInterceptor());
    config.getTypeHandlerRegistry().register(UUID.class, UuidTypeHandler.class);
    factory.setConfiguration(config);

    return factory.getObject();
  }
}
