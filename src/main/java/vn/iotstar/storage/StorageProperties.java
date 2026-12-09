package vn.iotstar.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("storage")
public record StorageProperties(Path location) {}
