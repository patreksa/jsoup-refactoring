package org.jsoup.parser;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jspecify.annotations.Nullable;

import java.util.List;

final class NoscriptState {
    final Element boundary;
    final @Nullable FormElement savedFormElement;

    /**
     Captures parser state isolated by the active noscript island.
    */
    NoscriptState(Element boundary, @Nullable FormElement formElement) {
        this.boundary = boundary;
        this.savedFormElement = formElement;
    }

    boolean inScope(List<Element> stack, String name) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            Element el = stack.get(pos);
            if (el == boundary)
                return false;
            if (el.nameIs(name))
                return true;
        }
        return false;
    }

    /** Finds the active noscript boundary on the stack by identity. */
    int boundaryIndex(List<Element> stack) {
        for (int pos = stack.size() - 1; pos >= 0; pos--) {
            if (stack.get(pos) == boundary)
                return pos;
        }
        return -1;
    }
}
