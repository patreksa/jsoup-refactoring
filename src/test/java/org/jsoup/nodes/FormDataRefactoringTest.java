package org.jsoup.nodes;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormDataRefactoringTest {
    private List<Connection.KeyVal> data(String controls) {
        return ((FormElement) Jsoup.parse("<form>" + controls + "</form>").selectFirst("form")).formData();
    }

    @Test void skipsDisabledControls() {
        assertTrue(data("<input name=x disabled>").isEmpty());
    }

    @Test void skipsMissingAndEmptyNames() {
        assertTrue(data("<input><input name=''>").isEmpty());
    }

    @Test void ignoresButtonAndImageInputs() {
        assertTrue(data("<input type=BUTTON name=x><input type=image name=y>").isEmpty());
    }

    @Test void skipsUncheckedChoices() {
        assertTrue(data("<input type=radio name=x><input type=checkbox name=y>").isEmpty());
    }

    @Test void defaultsCheckedBoxToOn() {
        assertEquals("on", data("<input type=checkbox name=x checked>").get(0).value());
    }

    @Test void keepsCheckedRadioValue() {
        assertEquals("red", data("<input type=RADIO name=color value=red checked>").get(0).value());
    }

    @Test void usesFirstOptionWhenNoneSelected() {
        assertEquals("a", data("<select name=x><option value=a>a<option value=b>b</select>").get(0).value());
    }

    @Test void emptySelectContributesNothing() {
        assertTrue(data("<select name=x></select>").isEmpty());
    }

    @Test void preservesRepeatedNamesAndOrder() {
        List<Connection.KeyVal> values = data("<input name=x value=a><select name=x multiple>" +
            "<option selected value=b>b<option>ignored<option selected value=c>c</select>");
        assertEquals(3, values.size());
        assertEquals("x", values.get(1).key());
        assertEquals("a", values.get(0).value());
        assertEquals("b", values.get(1).value());
        assertEquals("c", values.get(2).value());
    }

    @Test void readsOnlyEnabledValueOnce() {
        FormElement form = (FormElement) Jsoup.parse("<form></form>").selectFirst("form");
        CountingInput enabled = new CountingInput();
        CountingInput disabled = new CountingInput();
        disabled.attr("disabled", "");
        form.appendChild(enabled).appendChild(disabled);
        assertEquals("sample", form.formData().get(0).value());
        assertEquals(1, enabled.calls);
        assertEquals(0, disabled.calls);
    }

    private static final class CountingInput extends Element {
        int calls;

        CountingInput() {
            super("input");
            attr("name", "field");
        }

        @Override public String val() {
            calls++;
            return "sample";
        }
    }
}
