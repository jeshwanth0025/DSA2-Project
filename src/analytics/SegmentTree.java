package analytics;

// Segment Tree with Lazy Propagation
// Used for: Medicine Inventory - range stock queries and bulk updates
// Range Query = O(log n), Range Update = O(log n)
public class SegmentTree {

    private int[] tree, lazy;
    private int n;

    public SegmentTree(int[] arr) {
        n = arr.length; tree = new int[4*n]; lazy = new int[4*n];
        build(arr, 0, 0, n-1);
    }

    private void build(int[] a, int nd, int s, int e) {
        if (s == e) { tree[nd] = a[s]; return; }
        int m = (s+e)/2;
        build(a, 2*nd+1, s, m); build(a, 2*nd+2, m+1, e);
        tree[nd] = tree[2*nd+1] + tree[2*nd+2];
    }

    private void push(int nd, int s, int e) {
        if (lazy[nd] != 0) {
            tree[nd] += (e-s+1)*lazy[nd];
            if (s != e) { lazy[2*nd+1] += lazy[nd]; lazy[2*nd+2] += lazy[nd]; }
            lazy[nd] = 0;
        }
    }

    // Add val to all elements in range [l..r]
    public void update(int l, int r, int val) { upd(0, 0, n-1, l, r, val); }
    private void upd(int nd, int s, int e, int l, int r, int v) {
        push(nd, s, e); if (r < s || e < l) return;
        if (l <= s && e <= r) { lazy[nd] += v; push(nd, s, e); return; }
        int m = (s+e)/2;
        upd(2*nd+1, s, m, l, r, v); upd(2*nd+2, m+1, e, l, r, v);
        tree[nd] = tree[2*nd+1] + tree[2*nd+2];
    }

    // Sum of elements in range [l..r]
    public int query(int l, int r) { return qry(0, 0, n-1, l, r); }
    private int qry(int nd, int s, int e, int l, int r) {
        push(nd, s, e); if (r < s || e < l) return 0;
        if (l <= s && e <= r) return tree[nd];
        int m = (s+e)/2;
        return qry(2*nd+1, s, m, l, r) + qry(2*nd+2, m+1, e, l, r);
    }

    public int size() { return n; }
}
