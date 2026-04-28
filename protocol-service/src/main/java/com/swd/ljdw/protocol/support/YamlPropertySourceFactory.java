package com.swd.ljdw.protocol.support;

import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.core.io.support.PropertySourceFactory;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.Properties;

/**
 * @author LSY
 * @since 2022/2/18
 */
public class YamlPropertySourceFactory implements PropertySourceFactory {
    @Override
    public PropertySource<?> createPropertySource(@Nullable String name, EncodedResource resource) {
        Assert.notNull(resource,"解析yml文件失败");
        Resource oriResource = resource.getResource();
        Assert.notNull(oriResource,"解析yml文件失败");
        Properties propertiesFromYaml = loadYamlIntoProperties(resource);
        String sourceName = Objects.nonNull(name) ? name : oriResource.getFilename();
        sourceName = Objects.nonNull(sourceName) ? sourceName : oriResource.getDescription();
        return new PropertiesPropertySource(sourceName, propertiesFromYaml);
    }

    private Properties loadYamlIntoProperties(EncodedResource resource) {
        YamlPropertiesFactoryBean factory = new YamlPropertiesFactoryBean();
        factory.setResources(resource.getResource());
        factory.afterPropertiesSet();
        return factory.getObject();
    }
}
