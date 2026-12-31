package org.htmlunit.corejs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.ScriptableObject;
import org.htmlunit.corejs.javascript.TopLevel;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@code this} object of functions, getters, and setters.
 */
public class ThisObjectTest {

    /** The global object. */
    public static class GlobalObject extends ScriptableObject {
        private String text_ = "global";

        @Override
        public String getClassName() {
            return "GlobalObject";
        }

        public String getText() {
            return text_;
        }

        public void setText(final String text) {
            text_ = text;
        }
    }

    private static void assertScript(final String expected, final String script) {
        try (Context cx = Context.enter()) {
            cx.setLanguageVersion(Context.VERSION_ES6);
            cx.setInterpretedMode(true);
            final GlobalObject global = new GlobalObject();
            final TopLevel scope = cx.initStandardObjects(new TopLevel(global));
            try {
                global.defineProperty(scope, "text", null, GlobalObject.class.getMethod("getText"),
                        GlobalObject.class.getMethod("setText", String.class), ScriptableObject.EMPTY);
            }
            catch (final NoSuchMethodException e) {
                throw new IllegalStateException(e);
            }
            assertEquals(expected, Context.toString(cx.evaluateString(scope, script, "test", 1, null)));
        }
    }

    @Test
    public void strictFunction() {
        assertScript("number string object undefined undefined",
                "var f = function() { 'use strict'; return typeof this; };\n"
                + "[f.call(5), f.apply('a'), f.call(null), f.call(undefined), f.call()].join(' ')");
    }

    @Test
    public void sloppyFunction() {
        assertScript("object true true",
                "var g = this; var f = function() { return this; };\n"
                + "[typeof f.call(5), f.call(null) === g, f.call() === g].join(' ')");
    }

    @Test
    public void builtInFunction() {
        assertScript("[object Null] [object Undefined]",
                "Object.prototype.toString.call(null) + ' ' + Object.prototype.toString.call(undefined)");
    }

    @Test
    public void directEval() {
        assertScript("number,object,undefined",
                "var f = function() { 'use strict'; return eval('typeof this'); };\n"
                + "[f.call(5), f.call(null), f.call(undefined)].join()");
    }

    @Test
    public void getterSetterWithoutThis() {
        assertScript("global global x y",
                "var desc = Object.getOwnPropertyDescriptor(this, 'text');\n"
                + "var get = desc.get; var set = desc.set;\n"
                + "var res = get() + ' ' + get.call(null);\n"
                + "set('x'); res += ' ' + text;\n"
                + "set.call(null, 'y'); res += ' ' + text;\n"
                + "res");
    }

    @Test
    public void getterSetterWrongThis() {
        assertScript("TypeError TypeError TypeError TypeError TypeError",
                "var desc = Object.getOwnPropertyDescriptor(this, 'text');\n"
                + "var g = this; var res = [];\n"
                + "[() => desc.get.call({}), () => desc.get.call(5), () => desc.set.call({}, 'x'),\n"
                + " () => desc.set.call(5, 'x'), () => Object.create(g).text].forEach(f => {\n"
                + "  try { f(); res.push('no error'); } catch(e) { res.push(e.name); }\n"
                + "});\n"
                + "res.join(' ')");
    }
}
