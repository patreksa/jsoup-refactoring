package org.jsoup.integration;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.FormElement;
import org.jsoup.nodes.Node;
import org.jsoup.parser.Parser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RefactoringIntegrationTest {
    @Test void preparesPostFromParsedFormAndKeepsSessionSeparate() {
        Document doc = Jsoup.parse("<form action='../save' method='post'>" +
            "<input name=city value='Омск'><input disabled name=ignore></form>", "https://example.test/shop/edit/");
        Connection session = Jsoup.newSession().header("X-Session", "lab");
        doc.connection(session);
        Connection request = doc.expectForm("form").submit();
        assertEquals(Connection.Method.POST, request.request().method());
        assertEquals("https://example.test/shop/save", request.request().url().toExternalForm());
        assertEquals("lab", request.request().header("X-Session"));
        assertEquals("Омск", request.data("city").value());
        assertNull(request.data("ignore"));
        assertTrue(session.request().data().isEmpty());
    }

    @Test void updatesRequestAfterEditingControlsAndKeepsOldRequestIntact() {
        Document doc = Jsoup.parse("<form id=f><input name=choice value=old></form>" +
            "<input form=f name=choice value=external>", "https://example.test/form");
        FormElement form = doc.expectForm("#f");
        form.addElement(doc.expectFirst("input[form=f]"));
        Connection first = form.submit();
        form.expectFirst("input").remove();
        form.append("<select name=choice multiple><option selected value=a><option selected value=b></select>");
        Connection second = form.submit();
        assertEquals(java.util.Arrays.asList("old", "external"), values(first));
        assertEquals(java.util.Arrays.asList("a", "b", "external"), values(second));
        assertEquals(Connection.Method.GET, second.request().method());
    }

    @Test void parsesFragmentInTableAndFindsInsertedCellsBySelector() {
        Parser parser = Parser.htmlParser().setTrackPosition(true);
        Document doc = parser.parseInput("<table><tbody></tbody></table>", "https://example.test/");
        Element body = doc.expectFirst("tbody");
        List<Node> rows = parser.parseFragmentInput("<tr><td>one<td>two</tr>", body, doc.baseUri());
        body.appendChildren(rows);
        Element cell = doc.expectFirst("tr:has(> td) > td:nth-child(2)");
        assertEquals("two", cell.text());
        assertTrue(cell.sourceRange().isTracked());
        assertEquals("one", cell.previousElementSibling().text());
    }

    @Test void parsesAttributesAndRoundTripsFormThroughHtml() {
        Parser parser = Parser.htmlParser();
        Document doc = parser.parseInput("<form><input></form>", "https://example.test/");
        Element input = doc.expectFirst("input");
        input.attributes().addAll(parser.parseAttributes("type=checkbox name=agree checked value='a&amp;b'"));
        assertEquals("a&b", doc.expectForm("form").formData().get(0).value());
        String html = doc.outerHtml();
        assertTrue(html.contains("a&amp;b"));
        Document restored = parser.parseInput(html, doc.baseUri());
        Connection request = restored.expectForm("form").submit();
        assertEquals("a&b", request.data("agree").value());
        assertEquals(1, request.request().data().size());
    }

    private static List<String> values(Connection request) {
        List<String> values = new ArrayList<>();
        for (Connection.KeyVal pair : request.request().data()) {
            assertEquals("choice", pair.key());
            values.add(pair.value());
        }
        return values;
    }
}
