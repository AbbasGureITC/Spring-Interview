package com.drill.core.c6;

import org.springframework.stereotype.Service;

/**
 * Bug: this class used to take {@link OrderService} as a constructor
 * dependency, while {@code OrderService} also took {@code InventoryService}
 * as one of its own - two beans, each requiring the other to exist before
 * either can be constructed. Spring cannot resolve that: to build
 * {@code OrderService} it must first build {@code InventoryService}, which
 * must first build {@code OrderService}, which is already "in progress" -
 * the container detects this and fails the whole context at startup with
 * {@code BeanCurrentlyInCreationException} (wrapped in two layers of
 * {@code UnsatisfiedDependencyException}), rather than deadlocking silently.
 *
 * <p>Fix: removed the {@code OrderService} dependency from this class
 * entirely, rather than reaching for a heavier workaround
 * ({@code @Lazy}, an event, or extracting shared logic into a third
 * service). That's only valid because the field was never actually used for
 * anything - {@code reserve(...)} had no real need to call back into
 * {@code OrderService}. The dependency was genuinely one-directional
 * ({@link OrderService} &rarr; {@code InventoryService}) the whole time; the
 * reverse direction was dead weight that happened to create a cycle. Had
 * this class genuinely needed something from {@code OrderService}, deleting
 * the field wouldn't have been an option - one of those heavier fixes would
 * have been required instead.
 */
@Service
public class InventoryService {

    public boolean reserve(String sku) {
        return true;
    }
}
