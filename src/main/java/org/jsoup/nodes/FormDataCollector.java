package org.jsoup.nodes;

import org.jsoup.Connection;
import org.jsoup.helper.HttpConnection;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/** Collects successful form controls in document order without collapsing repeated names. */
final class FormDataCollector {
    private final List<Connection.KeyVal> data = new ArrayList<>();

    static List<Connection.KeyVal> collect(Elements controls) {
        FormDataCollector collector = new FormDataCollector();
        for (Element control : controls)
            collector.addControl(control);
        return collector.data;
    }

    private void addControl(Element control) {
        if (!control.tag().isFormSubmittable() || control.hasAttr("disabled")) return;
        String name = control.attr("name");
        if (name.isEmpty()) return;
        String type = control.attr("type");
        if (type.equalsIgnoreCase("button") || type.equalsIgnoreCase("image")) return;

        if (control.nameIs("select")) {
            addOptions(name, control);
        } else if ("checkbox".equalsIgnoreCase(type) || "radio".equalsIgnoreCase(type)) {
            if (control.hasAttr("checked")) {
                String value = control.val();
                add(name, value.isEmpty() ? "on" : value);
            }
        } else {
            add(name, control.val());
        }
    }

    private void addOptions(String name, Element select) {
        Elements options = select.select("option[selected]");
        if (options.isEmpty()) {
            Element first = select.selectFirst("option");
            if (first != null) add(name, first.val());
        } else {
            for (Element option : options)
                add(name, option.val());
        }
    }

    private void add(String name, String value) {
        data.add(HttpConnection.KeyVal.create(name, value));
    }
}
