package org.jsoup.nodes;

import org.jsoup.internal.QuietAppendable;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document.OutputSettings.Syntax;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

import static org.jsoup.internal.Normalizer.asciiLowerCase;
import static org.jsoup.nodes.Document.OutputSettings.Syntax.xml;

final class AttributeSerializer {
    private AttributeSerializer() {}

    static void write(Attributes attributes, final QuietAppendable accum, final Document.OutputSettings out) {
        final int sz = attributes.size;
        final Syntax syntax = out.syntax();
        @Nullable Set<String> usedKeys = null; // avoid allocation for normal serialization
        for (int i = 0; i < sz; i++) {
            String key = attributes.keys[i];
            assert key != null;
            if (Attributes.isInternalKey(key))
                continue;
            String validated = Attribute.getValidKey(key, syntax);
            if (!validated.equals(key)) {
                if (usedKeys == null)
                    usedKeys = collectSourceKeys(attributes, syntax); // valid source names win regardless of attribute order
                // preserve repaired attributes without outputting duplicate names
                while (!usedKeys.add(comparisonKey(validated, syntax)))
                    validated = StringUtil.concat('_', validated);
            }
            Attribute.htmlNoValidate(validated, (String) attributes.vals[i], accum.append(' '), out);
        }
    }

    /** Collects source keys so repaired names can be made unique without changing valid names. */
    private static Set<String> collectSourceKeys(Attributes attributes, Syntax syntax) {
        Set<String> sourceKeys = new HashSet<>(attributes.size);
        for (int i = 0; i < attributes.size; i++) {
            String key = attributes.keys[i];
            assert key != null;
            if (!Attributes.isInternalKey(key))
                sourceKeys.add(comparisonKey(key, syntax));
        }
        return sourceKeys;
    }

    /** Normalizes a key for the output syntax's case sensitivity. */
    private static String comparisonKey(String key, Syntax syntax) {
        return syntax == xml ? key : asciiLowerCase(key);
    }
}
