package software.ulpgc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FibonacciTest {

    @Test
    public void firstTermsAreCorrect() {
        assertArrayEquals(new long[]{0, 1, 1, 2, 3, 5, 8, 13, 21, 34}, Fibonacci.terms(10));
    }

    @Test
    public void oneTermIsZero() {
        assertArrayEquals(new long[]{0}, Fibonacci.terms(1));
    }

    @Test
    public void maxTermsDoesNotOverflow() {
        long[] terms = Fibonacci.terms(Fibonacci.MAX_TERMS);
        assertEquals(4660046610375530309L, terms[Fibonacci.MAX_TERMS - 1]);
    }

    @Test
    public void zeroTermsFails() {
        assertThrows(IllegalArgumentException.class, () -> Fibonacci.terms(0));
    }

    @Test
    public void tooManyTermsFails() {
        assertThrows(IllegalArgumentException.class, () -> Fibonacci.terms(Fibonacci.MAX_TERMS + 1));
    }
}
