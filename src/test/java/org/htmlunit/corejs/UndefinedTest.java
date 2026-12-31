package org.htmlunit.corejs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.htmlunit.corejs.javascript.NativeConsole;
import org.htmlunit.corejs.javascript.TopLevel;
import org.htmlunit.corejs.javascript.Undefined;
import org.junit.jupiter.api.Test;

/**
 * Tests for the string representation of {@link Undefined}.
 *
 * @author Ronald Brill
 */
public class UndefinedTest {

    /**
     * Java code using the value.
     */
    @Test
    public void undefinedToString() {
        assertEquals("undefined", Undefined.instance.toString());
        assertEquals("undefined", String.valueOf(Undefined.instance));
    }

    /**
     * The result of a script.
     */
    @Test
    public void scriptResult() {
        Utils.runWithAllModes(cx -> {
            final TopLevel scope = cx.initStandardObjects();
            final Object result = cx.evaluateString(scope, "(function() { })()", "test.js", 1, null);
            assertEquals("undefined", result.toString());
            return null;
        });
    }

    /**
     * The console.
     */
    @Test
    public void console() {
        assertConsole("undefined", "undefined");
        assertConsole("a undefined", "'a', undefined");
        assertConsole("undefined undefined", "undefined, void 0");
        assertConsole("a: undefined; undefined; NaN", "'a: %s; %o; %d', undefined, undefined, undefined");
        assertConsole("null", "null");
    }

    private static void assertConsole(final String expected, final String args) {
        final List<String> messages = new ArrayList<>();
        Utils.runWithAllModes(cx -> {
            final TopLevel scope = cx.initStandardObjects();
            NativeConsole.init(scope, false, (ctx, printScope, level, printArgs, stack) ->
                    messages.add(NativeConsole.format(ctx, printScope, printArgs)));
            cx.evaluateString(scope, "console.log(" + args + ")", "test.js", 1, null);
            return null;
        });
        assertEquals(Arrays.asList(expected), messages);
    }
}
