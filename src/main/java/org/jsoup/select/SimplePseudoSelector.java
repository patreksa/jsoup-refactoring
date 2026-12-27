package org.jsoup.select;

import org.jspecify.annotations.Nullable;

/** Pseudo-classes that do not consume arguments or depend on the parser's context. */
final class SimplePseudoSelector {
    private SimplePseudoSelector() {}

    static @Nullable Evaluator forName(String pseudo) {
        switch (pseudo) {
            case "first-child":
                return new Evaluator.IsFirstChild();
            case "last-child":
                return new Evaluator.IsLastChild();
            case "first-of-type":
                return new Evaluator.IsFirstOfType();
            case "last-of-type":
                return new Evaluator.IsLastOfType();
            case "only-child":
                return new Evaluator.IsOnlyChild();
            case "only-of-type":
                return new Evaluator.IsOnlyOfType();
            case "empty":
                return new Evaluator.IsEmpty();
            case "blank":
                return new NodeEvaluator.BlankValue();
            case "scope":
                return new Evaluator.IsScope();
            case "root":
                return new Evaluator.IsRoot();
            default: return null;
        }
    }
}
