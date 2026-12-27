package org.jsoup.parser;

import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ParserLockRefactoringTest {
    private final CountingBuilder builder = new CountingBuilder();
    private final Parser parser = new Parser(builder);

    @Test void parsesStringOnce() {
        assertEquals("hello", parser.parseInput("<p>hello", "").text());
        assertEquals(1, builder.documents);
    }

    @Test void passesReaderAndBaseUri() {
        assertEquals("https://example.test/", parser.parseInput(new StringReader(""), "https://example.test/").baseUri());
        assertEquals(1, builder.documents);
    }

    @Test void returnsEmptyDocumentBody() {
        assertTrue(parser.parseInput("", "").body().children().isEmpty());
    }

    @Test void parsesAttributesOnce() {
        assertEquals("x", parser.parseAttributes("id=x").get("id"));
        assertEquals(1, builder.attributes);
        assertEquals(0, builder.documents);
    }

    @Test void preservesBooleanAttribute() {
        assertTrue(parser.parseAttributes("checked").hasKey("checked"));
    }

    @Test void parsesFragmentInContext() {
        List<Node> nodes = parser.parseFragmentInput("<td>cell", new Element("tr"), "");
        assertEquals("td", nodes.get(0).nodeName());
        assertEquals(1, builder.fragments);
    }

    @Test void parsesEmptyFragmentFromReader() {
        assertTrue(parser.parseFragmentInput(new StringReader(""), new Element("div"), "").isEmpty());
        assertEquals(1, builder.fragments);
    }

    @Test void reusesParserForIndependentDocuments() {
        assertEquals("first", parser.parseInput("first", "").text());
        assertEquals("second", parser.parseInput("second", "").text());
        assertEquals(2, builder.documents);
    }

    @Test void unlocksAfterFailureForAnotherThread() throws Exception {
        builder.fail = true;
        assertThrows(IllegalStateException.class, () -> parser.parseInput("", ""));
        builder.fail = false;
        FutureTask<String> next = new FutureTask<>(() -> parser.parseInput("ok", "").text());
        Thread thread = new Thread(next);
        thread.setDaemon(true);
        thread.start();
        assertEquals("ok", next.get(5, TimeUnit.SECONDS));
        assertEquals(2, builder.documents);
    }

    private static final class CountingBuilder extends HtmlTreeBuilder {
        int documents, fragments, attributes;
        boolean fail;

        @Override Document parse(Reader input, String baseUri, Parser parser) {
            documents++;
            if (fail) throw new IllegalStateException("test failure");
            return super.parse(input, baseUri, parser);
        }

        @Override Attributes parseAttributes(Reader input, Parser parser) {
            attributes++;
            return super.parseAttributes(input, parser);
        }

        @Override List<Node> parseFragment(Reader input, Element context, String baseUri, Parser parser) {
            fragments++;
            return super.parseFragment(input, context, baseUri, parser);
        }
    }
}
