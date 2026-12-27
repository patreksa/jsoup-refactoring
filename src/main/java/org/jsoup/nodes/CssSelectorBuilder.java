package org.jsoup.nodes;

import org.jsoup.internal.StringUtil;
import org.jsoup.parser.TokenQueue;
import org.jsoup.select.Elements;
import org.jspecify.annotations.Nullable;

import static org.jsoup.parser.TokenQueue.escapeCssIdentifier;

final class CssSelectorBuilder {
    private CssSelectorBuilder() {}

    static String build(Element element) {
        Document ownerDoc = element.ownerDocument();
        String idSel = uniqueIdSelector(element, ownerDoc);
        if (!idSel.isEmpty()) return idSel;

        // No unique ID, work up the parent stack and find either a unique ID to hang from, or just a GP > Parent > Child chain
        StringBuilder selector = StringUtil.borrowBuilder();
        Element el = element;
        while (el != null && !(el instanceof Document)) {
            idSel = uniqueIdSelector(el, ownerDoc);
            if (!idSel.isEmpty()) {
                selector.insert(0, idSel);
                break; // found a unique ID to use as ancestor; stop
            }
            selector.insert(0, component(el));
            el = el.parent();
        }
        return StringUtil.releaseBuilder(selector);
    }

    private static String uniqueIdSelector(Element el, @Nullable Document ownerDoc) {
        String id = el.id();
        if (!id.isEmpty()) { // check if the ID is unique and matches this
            String idSel = "#" + escapeCssIdentifier(id);
            if (ownerDoc != null) {
                Elements els = ownerDoc.select(idSel);
                if (els.size() == 1 && els.get(0) == el) return idSel;
            } else {
                return idSel;
            }
        }
        return "";
    }

    private static String component(Element el) {
        // Escape tagname, and translate HTML namespace ns:tag to CSS namespace syntax ns|tag
        String tagName = escapeCssIdentifier(el.tagName()).replace("\\:", "|");
        StringBuilder selector = StringUtil.borrowBuilder().append(tagName);
        String classes = el.classNames().stream().map(TokenQueue::escapeCssIdentifier)
                .collect(StringUtil.joining("."));
        if (!classes.isEmpty())
            selector.append('.').append(classes);

        if (el.parent() == null || el.parent() instanceof Document) // don't add Document to selector, as will always have a html node
            return StringUtil.releaseBuilder(selector);

        selector.insert(0, " > ");
        if (el.parent().select(selector.toString()).size() > 1)
            selector.append(String.format(
                ":nth-child(%d)", el.elementSiblingIndex() + 1));

        return StringUtil.releaseBuilder(selector);
    }
}
