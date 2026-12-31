package org.htmlunit.corejs;

import org.junit.jupiter.api.Test;

/**
 * Tests for the spread syntax in object literals.
 *
 * <p>The interpreter stores numbers in a separate stack; the spread of a number (a literal or the
 * result of a calculation) has to use the number and not the marker object of the interpreter.
 *
 * @author Ronald Brill
 */
public class ObjectSpreadTest {

    /**
     * A number has no own properties.
     */
    @Test
    public void number() {
        assertKeys("", "{...127}");
        assertKeys("", "{...0}");
        assertKeys("", "{...-1}");
        assertKeys("", "{...1.5}");
        assertKeys("", "{...NaN}");
    }

    /**
     * The result of a calculation.
     */
    @Test
    public void calculatedNumber() {
        assertKeys("", "{...x * 3}");
        assertKeys("", "{...x - 2}");
        assertKeys("", "{...x++}");
        assertKeys("", "{...(x > 1 ? 1 : o)}");
    }

    /**
     * The usual pattern for optional properties.
     */
    @Test
    public void numberAndObject() {
        assertKeys("", "{...(0 && o)}");
        assertKeys("", "{...([].length && o)}");
        assertKeys("", "{...((x - 2) && o)}");
        assertKeys("p", "{...(x && o)}");
        assertKeys("p", "{...(0 || o)}");
    }

    /**
     * The other properties are not affected.
     */
    @Test
    public void numberBetweenOtherProperties() {
        assertKeys("a,b", "{a: 1, ...1.5, b: 2}");
        assertKeys("a,p,b", "{a: 1, ...7, ...o, ...8, b: 2}");
        Utils.assertWithAllModes("{\"a\":1,\"p\":4,\"b\":2.5}",
                "var o = {p: 4}; JSON.stringify({a: 1, ...7, ...o, ...8, b: 2.5})");
    }

    /**
     * The other primitive values.
     */
    @Test
    public void otherPrimitives() {
        assertKeys("", "{...true, ...null, ...undefined, ...10n, ...Symbol('s')}");
        assertKeys("0,1", "{...'ab'}");
    }

    private static void assertKeys(final String expected, final String literal) {
        Utils.assertWithAllModes(literal, expected,
                "var x = 2; var o = {p: 4}; var res = " + literal + "; Object.keys(res).join()");
    }
}
