package storage;

import model.Pet;

// AVL Tree - Self-Balancing BST
// Used for: Guaranteed fast search even with many records
// All operations = O(log n) always
// Rotations: LL (Right), RR (Left), LR (Left-Right), RL (Right-Left)
public class AVLTree {

    public static class Node {
        public Pet pet;
        public Node left, right;
        public int h;
        public Node(Pet p) { pet = p; h = 1; }
    }

    public Node root;

    private int h(Node n)    { return n == null ? 0 : n.h; }
    private int bf(Node n)   { return n == null ? 0 : h(n.left) - h(n.right); }
    private void uh(Node n)  { n.h = 1 + Math.max(h(n.left), h(n.right)); }

    private Node rr(Node y) { Node x=y.left,T=x.right; x.right=y; y.left=T;  uh(y); uh(x); return x; } // LL case
    private Node lr(Node x) { Node y=x.right,T=y.left; y.left=x;  x.right=T; uh(x); uh(y); return y; } // RR case

    public void insert(Pet p) { root = ins(root, p); }
    private Node ins(Node n, Pet p) {
        if (n == null) return new Node(p);
        if (p.id < n.pet.id)      n.left  = ins(n.left,  p);
        else if (p.id > n.pet.id) n.right = ins(n.right, p);
        else return n;
        uh(n); int b = bf(n);
        if (b >  1 && p.id < n.left.pet.id)               return rr(n);
        if (b < -1 && p.id > n.right.pet.id)              return lr(n);
        if (b >  1 && p.id > n.left.pet.id)  { n.left  = lr(n.left);  return rr(n); }
        if (b < -1 && p.id < n.right.pet.id) { n.right = rr(n.right); return lr(n); }
        return n;
    }

    public void delete(int id) { root = del(root, id); }
    private Node del(Node n, int id) {
        if (n == null) return null;
        if (id < n.pet.id)      n.left  = del(n.left,  id);
        else if (id > n.pet.id) n.right = del(n.right, id);
        else {
            if (n.left == null || n.right == null) return n.left != null ? n.left : n.right;
            Node m = n.right; while (m.left != null) m = m.left;
            n.pet = m.pet; n.right = del(n.right, m.pet.id);
        }
        uh(n); int b = bf(n);
        if (b >  1 && bf(n.left)  >= 0) return rr(n);
        if (b >  1 && bf(n.left)  <  0) { n.left  = lr(n.left);  return rr(n); }
        if (b < -1 && bf(n.right) <= 0) return lr(n);
        if (b < -1 && bf(n.right) >  0) { n.right = rr(n.right); return lr(n); }
        return n;
    }

    public Pet search(int id) {
        Node c = root;
        while (c != null) { if (id == c.pet.id) return c.pet; c = id < c.pet.id ? c.left : c.right; }
        return null;
    }

    public void inorder(Node n) { if(n==null)return; inorder(n.left); n.pet.show(); inorder(n.right); }
    public int  height()        { return h(root); }
}
