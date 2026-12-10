package software.ulpgc;

public class Fibonacci {

    public static final int MAX_TERMS = 92;

    public static long[] terms(int n) {
        if (n < 1 || n > MAX_TERMS) {
            throw new IllegalArgumentException("n must be between 1 and " + MAX_TERMS);
        }
        long[] result = new long[n];
        long a = 0;
        long b = 1;
        for (int i = 0; i < n; i++) {
            result[i] = a;
            long next = a + b;
            a = b;
            b = next;
        }
        return result;
    }
}
