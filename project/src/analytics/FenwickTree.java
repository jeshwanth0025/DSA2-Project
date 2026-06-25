package analytics;

// Fenwick Tree (Binary Indexed Tree)
// Used for: Daily Clinic Revenue Tracking - fast prefix sums
// Update = O(log n), Prefix Sum = O(log n)
public class FenwickTree {

    private long[] bit;
    private int n;

    public FenwickTree(int n) { this.n = n; bit = new long[n+1]; }

    // Add val to day i (0-based)
    public void update(int i, long val) { for (i++; i <= n; i += i&(-i)) bit[i] += val; }

    // Sum from day 0 to day i (0-based)
    public long prefix(int i) { long s = 0; for (i++; i > 0; i -= i&(-i)) s += bit[i]; return s; }

    // Sum from day l to day r (0-based)
    public long range(int l, int r) { return prefix(r) - (l > 0 ? prefix(l-1) : 0); }
}
