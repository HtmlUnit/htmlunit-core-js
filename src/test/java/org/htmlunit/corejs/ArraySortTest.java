package org.htmlunit.corejs;

import org.htmlunit.corejs.javascript.Context;
import org.htmlunit.corejs.javascript.ContextFactory;
import org.junit.jupiter.api.Test;

/**
 * Tests for sorting arrays and typed arrays with a comparator.
 *
 * <p>Without {@link Context#FEATURE_HTMLUNIT_ARRAY_SORT_COMPERATOR_ACCEPTS_BOOL} (Chrome) arrays are
 * sorted with Java's {@code Arrays.sort()} and typed arrays with the merge sort of V8. With the
 * feature (Firefox) both are sorted with the merge sort of SpiderMonkey: the comparator is called
 * for (earlier, later) and an element only moves if the result is greater than 0. The sequences of
 * comparator calls are the ones of the real browsers.
 *
 * <p>The order of the comparator calls of {@code Arrays.sort()} depends on the JDK; therefore
 * these sequences and the results of comparators that are not consistent are not checked for
 * arrays without the feature.
 *
 * @author Ronald Brill
 */
public class ArraySortTest {

    private static final String OBJECTS =
            "[{k:1,n:'a'},{k:2,n:'b'},{k:1,n:'c'},{k:2,n:'d'},{k:1,n:'e'}]";
    private static final String NAMES = ".map(function(o) { return o.k + o.n; }).join()";
    private static final String STEPS =
            "var steps = [];\n"
            + "function compare(x, y) {\n"
            + "  steps.push(x + '<>' + y);\n"
            + "  return x - y;\n"
            + "}\n";

    /**
     * Comparator result -0 means 'equal'.
     */
    @Test
    public void sortNegativeZero() {
        assertBoth("a,b,c,d,e", "['a','b','c','d','e'].sort(function() { return -0; }).join()");
    }

    /**
     * Comparator result NaN means 'equal'.
     */
    @Test
    public void sortNaN() {
        assertBoth("a,b,c,d,e", "['a','b','c','d','e'].sort(function() { return NaN; }).join()");
    }

    /**
     * Comparator result -0 means 'equal'.
     */
    @Test
    public void toSortedNegativeZero() {
        assertBoth("a,b,c,d,e", "['a','b','c','d','e'].toSorted(function() { return -0; }).join()");
    }

    /**
     * Comparator result NaN means 'equal'.
     */
    @Test
    public void toSortedNaN() {
        assertBoth("a,b,c,d,e", "['a','b','c','d','e'].toSorted(function() { return NaN; }).join()");
    }

    /**
     * Sorting descending by negation returns -0 for equal keys; equal elements keep their order.
     */
    @Test
    public void sortNegativeZeroKeepsTies() {
        assertBoth("2b,2d,1a,1c,1e", OBJECTS + ".sort(function(x, y) { return -(x.k - y.k); })" + NAMES);
    }

    /**
     * Comparing missing keys returns NaN; the elements keep their order.
     */
    @Test
    public void sortNaNMissingKey() {
        assertBoth("a,b,c,d,e",
                "[{n:'a'},{n:'b'},{n:'c'},{n:'d'},{n:'e'}].sort(function(x, y) { return x.v - y.v; })"
                + ".map(function(o) { return o.n; }).join()");
    }

    /**
     * Firefox: a comparator returning a boolean sorts; equal elements keep their order.
     */
    @Test
    public void sortBoolFirefox() {
        assertFirefox("1a,1c,1e,2b,2d", OBJECTS + ".sort(function(x, y) { return x.k > y.k; })" + NAMES);
    }

    /**
     * Firefox: -0 means 'equal' also if the comparator returns booleans otherwise.
     */
    @Test
    public void sortBoolNegativeZeroFirefox() {
        assertFirefox("1a,1c,1e,2b,2d",
                OBJECTS + ".sort(function(x, y) { return x.k > y.k ? true : -0; })" + NAMES);
    }

    /**
     * Firefox: NaN means 'equal' also if the comparator returns booleans otherwise.
     */
    @Test
    public void sortBoolNaNFirefox() {
        assertFirefox("1a,1c,1e,2b,2d", OBJECTS + ".sort(function(x, y) { return x.k > y.k || NaN; })" + NAMES);
    }

    /**
     * Firefox: toSorted() works like sort().
     */
    @Test
    public void toSortedBoolFirefox() {
        assertFirefox("1a,1c,1e,2b,2d", OBJECTS + ".toSorted(function(x, y) { return x.k > y.k; })" + NAMES);
    }

    /**
     * Firefox: more elements than the insertion sort handles at once (merge passes).
     */
    @Test
    public void sortBoolManyFirefox() {
        assertFirefox("0,1,2,3,4,5,6,7,8,9,10,11",
                "[5, 1, 4, 2, 3, 9, 7, 8, 6, 0, 11, 10].sort(function(x, y) { return x > y; }).join()");
    }

    /**
     * Firefox: undefined and holes are moved to the end without calling the comparator.
     */
    @Test
    public void sortBoolUndefinedAndHolesFirefox() {
        assertFirefox("1,2,3,, true false",
                "var a = [3, undefined, 1, , 2];\n"
                + "a.sort(function(x, y) { return x > y; });\n"
                + "a.join() + ' ' + (3 in a) + ' ' + (4 in a)");
    }

    /**
     * Firefox: the result of a comparator that is not consistent (always 1).
     */
    @Test
    public void sortAlwaysOneFirefox() {
        assertFirefox("9,1,2,5,1", "['1', '5', '2', '1', '9'].sort(function() { return 1; }).join()");
    }

    /**
     * Firefox: the sequence of comparator calls.
     */
    @Test
    public void sortStepsFirefox() {
        assertFirefox("1<>5 5<>2 1<>2 5<>1 2<>1 1<>1 5<>9",
                STEPS + "[1, 5, 2, 1, 9].sort(compare);\n"
                + "steps.join(' ')");
    }

    /**
     * Comparator result -0 means 'equal' for typed arrays.
     */
    @Test
    public void typedArraySortNegativeZero() {
        assertBoth("3,1,2,5,4",
                "Array.from(new Float64Array([3, 1, 2, 5, 4]).sort(function() { return -0; })).join()");
    }

    /**
     * Comparator result NaN means 'equal' for typed arrays.
     */
    @Test
    public void typedArraySortNaN() {
        assertBoth("3,1,2,5,4",
                "Array.from(new Int32Array([3, 1, 2, 5, 4]).sort(function() { return NaN; })).join()");
    }

    /**
     * Comparator result -0 means 'equal' for typed arrays.
     */
    @Test
    public void typedArrayToSortedNegativeZero() {
        assertBoth("3,1,2,5,4",
                "Array.from(new Float64Array([3, 1, 2, 5, 4]).toSorted(function() { return -0; })).join()");
    }

    /**
     * Comparator result -0 means 'equal'; +0 and -0 elements keep their order.
     */
    @Test
    public void typedArraySortNegativeZeroKeepsZeros() {
        assertBoth("0,-0,0,-0",
                "Array.from(new Float64Array([0, -0, 0, -0]).sort(function() { return -0; }))"
                + ".map(function(x) { return Object.is(x, -0) ? '-0' : '0'; }).join()");
    }

    /**
     * Without comparator typed arrays are sorted numerically (-0 before +0, NaN at the end).
     */
    @Test
    public void typedArraySortWithoutComparator() {
        assertBoth("-0,0,1,NaN",
                "Array.from(new Float64Array([NaN, 1, 0, -0]).sort())"
                + ".map(function(x) { return Object.is(x, -0) ? '-0' : String(x); }).join()");
    }

    /**
     * All browsers sort typed arrays with a merge sort; a comparator returning a boolean sorts.
     */
    @Test
    public void typedArraySortBool() {
        assertBoth("0,1,2,3,4,5,6,7,8,9",
                "Array.from(new Int32Array([5, 1, 4, 2, 3, 9, 7, 8, 6, 0])"
                + ".sort(function(x, y) { return x > y; })).join()");
    }

    /**
     * All browsers sort typed arrays with a merge sort; a comparator returning a boolean sorts.
     */
    @Test
    public void typedArrayToSortedBool() {
        assertBoth("0,1,2,3,4,5,6,7,8,9",
                "Array.from(new Int32Array([5, 1, 4, 2, 3, 9, 7, 8, 6, 0])"
                + ".toSorted(function(x, y) { return x > y; })).join()");
    }

    /**
     * Chrome: the sequence of comparator calls of the merge sort of V8 for typed arrays.
     */
    @Test
    public void typedArraySortStepsChrome() {
        assertChrome("1<>5 1<>9 2<>1 2<>9 1<>1 5<>1 5<>2 5<>9",
                STEPS + "new Int32Array([1, 5, 2, 1, 9]).sort(compare);\n"
                + "steps.join(' ')");
    }

    /**
     * Firefox: the sequence of comparator calls of the merge sort of SpiderMonkey for typed arrays.
     */
    @Test
    public void typedArraySortStepsFirefox() {
        assertFirefox("1<>5 5<>2 1<>2 5<>1 2<>1 1<>1 5<>9",
                STEPS + "new Int32Array([1, 5, 2, 1, 9]).sort(compare);\n"
                + "steps.join(' ')");
    }

    private static void assertBoth(final String expected, final String script) {
        assertChrome(expected, script);
        assertFirefox(expected, script);
    }

    private static void assertChrome(final String expected, final String script) {
        Utils.assertWithAllModes(contextFactory(false), "Chrome", expected, script);
    }

    private static void assertFirefox(final String expected, final String script) {
        Utils.assertWithAllModes(contextFactory(true), "Firefox", expected, script);
    }

    private static ContextFactory contextFactory(final boolean sortLikeFirefox) {
        return new ContextFactory() {
            @Override
            protected boolean hasFeature(final Context cx, final int featureIndex) {
                if (Context.FEATURE_HTMLUNIT_ARRAY_SORT_COMPERATOR_ACCEPTS_BOOL == featureIndex) {
                    return sortLikeFirefox;
                }
                return super.hasFeature(cx, featureIndex);
            }
        };
    }
}
