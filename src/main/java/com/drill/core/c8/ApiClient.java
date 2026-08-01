package com.drill.core.c8;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Bug (original): the auth key used to be set on this class from the
 * outside, after construction, by a separate bean ({@code ApiClientConfigurer},
 * see that file - kept commented out, not deleted, as a reference). That bean
 * called {@code apiClient.setApiKey(...)} from its own {@code @PostConstruct}.
 * The problem is structural, not a timing coincidence: Spring cannot even
 * construct {@code ApiClientConfigurer} (its constructor requires a fully-built
 * {@code ApiClient}) until <em>this</em> class is completely finished being
 * built - which includes this class's own {@code @PostConstruct} having
 * already run. So the external setter call was guaranteed, every single run,
 * to arrive after {@code buildAuthHeader()} had already computed
 * {@code authHeader} using a still-unset {@code apiKey} - producing
 * {@code "Bearer null"}. Lesson: a {@code @PostConstruct} method can only
 * safely assume Spring's own declared injections for <em>this</em> bean are
 * ready - never that some other bean will have configured it first, since
 * there's no way to guarantee that ordering.
 *
 * <p>Fix: inject the key directly via {@code @Value} on this class's own
 * constructor parameter (same pattern as the C1 and C3 drills), so the value
 * arrives as part of this bean's own construction rather than being
 * delivered afterward by a second bean's side effect. Once that's true,
 * {@code ApiClientConfigurer} has no remaining job to do at all - it wasn't
 * fixed, it was removed, since its entire purpose was compensating for a
 * design that didn't inject the value directly.
 *
 * <p>Two mistakes made and corrected while fixing this, worth remembering:
 * <ul>
 *   <li>First fix attempt called {@code buildAuthHeader()} manually inside
 *   the constructor <em>before</em> assigning {@code this.apiKey = apiKey},
 *   accidentally recreating the exact same "read before write" bug at a
 *   smaller scale - the constructor <em>parameter</em> had the right value,
 *   but the method read the (still-null) <em>field</em>.</li>
 *   <li>Once the field/method order was fixed, {@code buildAuthHeader()} was
 *   still being called <em>both</em> manually in the constructor <em>and</em>
 *   automatically via {@code @PostConstruct} - running twice, harmless only
 *   because the computation is idempotent. {@code @PostConstruct} is a hook
 *   Spring invokes on its own, once, unconditionally - it is never something
 *   you also call yourself. Settled on keeping {@code @PostConstruct} as the
 *   single place this runs, with nothing calling it manually.</li>
 * </ul>
 *
 * <p><b>Not a DRY problem.</b> It's tempting to summarize this as "two
 * mechanisms were configuring the same value, so remove the duplication" -
 * but that's the wrong diagnosis. The bug was never about repeated code; it
 * was about <em>when</em> code ran relative to {@code @PostConstruct}. Even
 * if {@code ApiClientConfigurer} had been the <em>only</em> place
 * {@code apiKey} was ever set (zero duplication anywhere), the bug would
 * have happened exactly the same way, because a completely separate bean's
 * setter call can never arrive before this bean's own {@code @PostConstruct}
 * - that's a timing/ordering guarantee, unrelated to how many places set the
 * value. Removing {@code ApiClientConfigurer} was a <em>consequence</em> of
 * fixing the real problem (no second mechanism was needed anymore once the
 * value arrived directly), not the reason the fix was necessary.
 *
 * <p><b>Normal lifecycle, no interfering bean</b> (⇓ = next step, same bean):
 * <pre>
 * resolve constructor args (e.g. @Value against the Environment)
 *   ⇓
 * invoke constructor (fields assigned from those resolved args)
 *   ⇓
 * apply any additional field/setter injection, if declared
 *   ⇓
 * run @PostConstruct (derives computed fields from what's now populated)
 *   ⇓
 * bean is "complete" and handed out to anything that depends on it
 * </pre>
 * "Complete" here only ever means <em>these steps have run</em> - it says
 * nothing about whether the values involved were the intended/correct ones.
 *
 * <p><b>What actually happened in the original (buggy) two-bean version</b>
 * (⇓ = next step, same bean; ⇘ = a second bean enters the picture):
 * <pre>
 * ApiClient has no constructor args (nothing to resolve)
 *   ⇓
 * invoke ApiClient's no-arg constructor (apiKey stays Java-default: null)
 *   ⇓
 * no field/setter injection is declared, so nothing else runs here
 *   ⇓
 * run ApiClient's @PostConstruct: authHeader = "Bearer " + null   [FROZEN - never revisited]
 *   ⇓
 * ApiClient is now "complete" (per the definition above) - but wrong
 *   ⇘
 *     ApiClientConfigurer's constructor only resolvable now (needs a complete ApiClient)
 *       ⇓
 *     invoke ApiClientConfigurer's constructor
 *       ⇓
 *     run ApiClientConfigurer's @PostConstruct: apiClient.setApiKey("secret-key-123")
 *       [apiKey field is NOW correct - but authHeader was already frozen, wrong, four steps above]
 * </pre>
 *
 * <p><b>The fixed version - same rules, now working in its favor</b>
 * (⇓ throughout - nothing ever branches off to a second bean):
 * <pre>
 * ApiClient's constructor needs @Value("${api.key}") resolved first
 *   ⇓
 * Environment lookup resolves api.key to a real value
 *   ⇓
 * invoke ApiClient's constructor with that resolved value (this.apiKey set correctly)
 *   ⇓
 * run ApiClient's @PostConstruct: authHeader = "Bearer " + apiKey   [correct, because apiKey was already right]
 *   ⇓
 * ApiClient is "complete" - and, this time, actually correct
 *   ⇓
 * (ApiClientConfigurer no longer exists - there's no ⇘ left to take)
 * </pre>
 * Same deterministic-ordering rule both times - constructor args must be
 * fully resolved before the constructor can run, and {@code @PostConstruct}
 * can't run before that. The only thing that changed is <em>where</em> the
 * value entered the picture: as part of this bean's own construction,
 * instead of as a separate bean's side effect afterward.
 */
@Component
public class ApiClient {

    private final String apiKey;
    private String authHeader;

    public ApiClient(@Value("${api.key}") String apiKey) {
        this.apiKey = apiKey;
    }

    public String authHeader() {
        return authHeader;
    }

    @PostConstruct
    void buildAuthHeader() {
        authHeader = "Bearer " + apiKey;
    }

}
