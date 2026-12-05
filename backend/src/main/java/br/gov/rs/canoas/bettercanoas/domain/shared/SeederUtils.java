package br.gov.rs.canoas.bettercanoas.domain.shared;

import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class SeederUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private SeederUtils() {
    }

    public static JsonNode readJsonTree(String classpathLocation) throws IOException {
        ClassPathResource resource = new ClassPathResource(classpathLocation);
        try (InputStream is = resource.getInputStream()) {
            return OBJECT_MAPPER.readTree(is);
        }
    }

    public static <K, T> Map<K, T> indexBy(Iterable<T> items, Function<T, K> keyExtractor) {
        Map<K, T> map = new HashMap<>();
        for (T item : items) {
            map.put(keyExtractor.apply(item), item);
        }
        return map;
    }
}
