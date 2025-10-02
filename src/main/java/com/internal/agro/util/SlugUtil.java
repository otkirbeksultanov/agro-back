package com.internal.agro.util;

import com.github.slugify.Slugify;
import com.internal.agro.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SlugUtil {

    private final ProductRepository productRepository;
    private final Slugify slugify = new Slugify();

    public String toUniqueSlug(String input) {
        String baseSlug = slugify.slugify(input);
        String slug = baseSlug;
        int counter = 1;

        while (productRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }
}

