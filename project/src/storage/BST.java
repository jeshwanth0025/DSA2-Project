package storage;

import model.Pet;

// BST - Binary Search Tree
// Used for: Pet record storage, fast search by ID
// Search/Insert/Delete = O(h), h = tree height
public class BST {

    public static class Node {
        public Pet pet;
        public Node left, right;
        public Node(Pet p) { pet = p; }
    }

    public Node root;

    public void insert(Pet p) { root = ins(root, p); }
    private Node ins(Node n, Pet p) {
        if (n == null) return new Node(p);
        if (p.id < n.pet.id)      n.left  = ins(n.left,  p);
        else if (p.id > n.pet.id) n.right = ins(n.right, p);
        else System.out.println("  Pet ID already exists.");
        return n;
    }

    public Pet search(int id) { return srch(root, id); }
    private Pet srch(Node n, int id) {
        if (n == null) return null;
        if (id == n.pet.id) return n.pet;
        return id < n.pet.id ? srch(n.left, id) : srch(n.right, id);
    }

    public void delete(int id) { root = del(root, id); }
    private Node del(Node n, int id) {
        if (n == null) return null;
        if (id < n.pet.id)      n.left  = del(n.left,  id);
        else if (id > n.pet.id) n.right = del(n.right, id);
        else {
            if (n.left  == null) return n.right;
            if (n.right == null) return n.left;
            Node m = n.right; while (m.left != null) m = m.left;
            n.pet = m.pet; n.right = del(n.right, m.pet.id);
        }
        return n;
    }

    public void inorder(Node n)   { if(n==null)return; inorder(n.left);  n.pet.show(); inorder(n.right);  }
    public void preorder(Node n)  { if(n==null)return; n.pet.show(); preorder(n.left);  preorder(n.right); }
    public void postorder(Node n) { if(n==null)return; postorder(n.left); postorder(n.right); n.pet.show();}
    public int  height(Node n)    { return n==null?0:1+Math.max(height(n.left),height(n.right)); }
    public boolean isEmpty()      { return root == null; }
}
