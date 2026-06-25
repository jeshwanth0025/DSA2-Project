package main;

import model.*;
import storage.*;
import clinic.*;
import analytics.*;
import algorithms.*;

import java.util.*;

public class PetCareSystem {

    static Scanner sc = new Scanner(System.in);

    // In-memory structures (loaded from DB on start)
    static BST     bst   = new BST();
    static AVLTree avl   = new AVLTree();
    static List<Pet> all = new ArrayList<>();

    // ====== INPUT HELPERS ======
    static int readInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { System.out.print("  Enter a valid number: "); }
        }
    }
    static double readDouble() {
        while (true) {
            try { return Double.parseDouble(sc.nextLine().trim()); }
            catch (Exception e) { System.out.print("  Enter a valid number: "); }
        }
    }

    static Pet enterPet() {
        System.out.print("  Pet ID       : "); int id    = readInt();
        System.out.print("  Pet Name     : "); String nm = sc.nextLine().trim();
        System.out.print("  Species      : "); String sp = sc.nextLine().trim();
        System.out.print("  Breed        : "); String br = sc.nextLine().trim();
        System.out.print("  Age (months) : "); int age   = readInt();
        System.out.print("  Weight (kg)  : "); double wt = readDouble();
        System.out.print("  Owner Name   : "); String own= sc.nextLine().trim();
        System.out.print("  Owner Phone  : "); String ph = sc.nextLine().trim();
        return new Pet(id, nm, sp, br, age, wt, own, ph);
    }

    // Load all pets from DB into memory structures
    static void loadFromDB() {
        all.clear(); bst = new BST(); avl = new AVLTree();
        List<Pet> list = PetDAO.getAll();
        for (Pet p : list) { bst.insert(p); avl.insert(p); all.add(p); }
        System.out.println("  " + all.size() + " pets loaded from database.");
    }

    // ====== PET CRUD - every action saves to DB ======
    static void addPet() {
        System.out.println("\n--- Add Pet ---");
        Pet p = enterPet();
        if (PetDAO.exists(p.id)) { System.out.println("  Pet ID already exists!"); return; }
        if (PetDAO.insert(p)) {
            bst.insert(p); avl.insert(p); all.add(p);
            System.out.println("  Pet added and saved to database.");
        }
    }

    static void searchPet() {
        System.out.println("\n--- Search Pet ---");
        System.out.print("  Enter Pet ID: "); int id = readInt();
        Pet p = PetDAO.search(id);  // search directly from DB
        if (p == null) System.out.println("  Pet not found.");
        else           { System.out.println("  Pet found:"); p.show(); }
    }

    static void deletePet() {
        System.out.println("\n--- Delete Pet ---");
        System.out.print("  Enter Pet ID: "); int id = readInt();
        if (!PetDAO.exists(id)) { System.out.println("  Pet not found."); return; }
        if (PetDAO.delete(id)) {
            bst.delete(id); avl.delete(id); all.removeIf(p -> p.id == id);
            System.out.println("  Pet deleted from database.");
        }
    }

    static void updatePet() {
        System.out.println("\n--- Update Pet ---");
        System.out.print("  Enter Pet ID to update: "); int id = readInt();
        if (!PetDAO.exists(id)) { System.out.println("  Pet not found."); return; }
        System.out.println("  Enter new details:");
        Pet p = enterPet(); p.id = id;
        if (PetDAO.update(p)) {
            bst.delete(id); avl.delete(id); all.removeIf(x -> x.id == id);
            bst.insert(p);  avl.insert(p);  all.add(p);
            System.out.println("  Pet updated in database.");
        }
    }

    static void displayAll() {
        System.out.println("\n--- All Pets (from Database) ---");
        List<Pet> list = PetDAO.getAll();
        if (list.isEmpty()) { System.out.println("  No pets found."); return; }
        list.forEach(Pet::show);
    }

    // ====== BST MENU ======
    static void bstMenu() {
        while (true) {
            System.out.println("\n--- Pet Record Traversal (BST) ---");
            System.out.println("1. View All Pets in Sorted Order (Inorder)");
            System.out.println("2. View Pets Root-First (Preorder)");
            System.out.println("3. View Pets Leaves-First (Postorder)");
            System.out.println("4. Search Pet by ID");
            System.out.println("5. Show Tree Height");
            System.out.println("6. Back");
            System.out.print("Choice: "); int ch = readInt();
            switch (ch) {
                case 1: System.out.println("Sorted by ID:"); bst.inorder(bst.root); break;
                case 2: bst.preorder(bst.root); break;
                case 3: bst.postorder(bst.root); break;
                case 4: System.out.print("Pet ID: "); Pet p=bst.search(readInt());
                        if(p==null)System.out.println("Not found."); else p.show(); break;
                case 5: System.out.println("Tree Height = " + bst.height(bst.root)); break;
                case 6: return;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ====== AVL MENU ======
    static void avlMenu() {
        while (true) {
            System.out.println("\n--- Balanced Pet Record Search (AVL) ---");
            System.out.println("1. View All Pets (Always Balanced Order)");
            System.out.println("2. Search Pet by ID (Guaranteed O log n)");
            System.out.println("3. Compare Height: BST vs AVL");
            System.out.println("4. Back");
            System.out.print("Choice: "); int ch = readInt();
            switch (ch) {
                case 1: avl.inorder(avl.root); break;
                case 2: System.out.print("Pet ID: "); Pet p=avl.search(readInt());
                        if(p==null)System.out.println("Not found."); else p.show(); break;
                case 3:
                    System.out.println("BST Height : " + bst.height(bst.root));
                    System.out.println("AVL Height : " + avl.height());
                    System.out.println("AVL is always balanced - ensures fast search."); break;
                case 4: return;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ====== INVENTORY MENU ======
    static void inventoryMenu() {
        System.out.println("\n--- Medicine Inventory (Range Queries) ---");
        System.out.print("Number of medicines: "); int n = readInt();
        String[] names = new String[n]; int[] stock = new int[n];
        for (int i = 0; i < n; i++) {
            System.out.print("Medicine " + (i+1) + " name  : "); names[i] = sc.nextLine().trim();
            System.out.print("Medicine " + (i+1) + " stock : "); stock[i] = readInt();
        }
        SegmentTree seg = new SegmentTree(stock);
        while (true) {
            System.out.println("\n1. Total stock in range  2. Add stock to range  3. View all  4. Back");
            System.out.print("Choice: "); int ch = readInt();
            if (ch == 4) break;
            switch (ch) {
                case 1:
                    System.out.print("From index (0-"+(n-1)+"): "); int l=readInt();
                    System.out.print("To   index (0-"+(n-1)+"): "); int r=readInt();
                    if(l<0||r>=n||l>r){System.out.println("Invalid range.");break;}
                    System.out.println("Total stock ["+names[l]+" to "+names[r]+"] = "+seg.query(l,r)); break;
                case 2:
                    System.out.print("From index: "); int ul=readInt();
                    System.out.print("To   index: "); int ur=readInt();
                    System.out.print("Add amount: "); int v=readInt();
                    if(ul<0||ur>=n||ul>ur){System.out.println("Invalid range.");break;}
                    seg.update(ul,ur,v); System.out.println("Stock updated."); break;
                case 3:
                    System.out.println("Current Inventory:");
                    for(int i=0;i<n;i++) System.out.println("  "+names[i]+" : "+seg.query(i,i)+" units"); break;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ====== REVENUE MENU ======
    static void revenueMenu() {
        System.out.println("\n--- Daily Revenue Tracking ---");
        System.out.print("Number of days: "); int n = readInt();
        FenwickTree bit = new FenwickTree(n);
        while (true) {
            System.out.println("\n1. Add revenue  2. Revenue in range  3. Total revenue  4. Back");
            System.out.print("Choice: "); int ch = readInt();
            if (ch == 4) break;
            switch (ch) {
                case 1:
                    System.out.print("Day (1 to "+n+"): "); int d=readInt();
                    if(d<1||d>n){System.out.println("Invalid day.");break;}
                    System.out.print("Revenue (Rs): "); long amt=Long.parseLong(sc.nextLine().trim());
                    bit.update(d-1,amt); System.out.println("Revenue recorded."); break;
                case 2:
                    System.out.print("From day: "); int l=readInt();
                    System.out.print("To   day: "); int r=readInt();
                    if(l<1||r>n||l>r){System.out.println("Invalid range.");break;}
                    System.out.println("Revenue day "+l+" to "+r+" = Rs "+bit.range(l-1,r-1)); break;
                case 3:
                    System.out.println("Total revenue = Rs " + bit.prefix(n-1)); break;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ====== GRAPH MENU ======
    static void graphMenu() {
        System.out.println("\n--- Clinic Room Navigation ---");
        System.out.print("Number of rooms: "); int v = readInt();
        String[] names = new String[v];
        for (int i = 0; i < v; i++) { System.out.print("Room "+i+" name: "); names[i]=sc.nextLine().trim(); }
        System.out.println("  (Room numbers: 0 to "+(v-1)+")");
        Graph g = new Graph(v);
        System.out.print("Number of connections: "); int e = readInt();
        for (int i = 0; i < e; i++) {
            System.out.print("From room: "); int u=readInt();
            System.out.print("To   room: "); int t=readInt();
            if(u<0||u>=v||t<0||t>=v){System.out.println("Invalid! Try again.");i--;continue;}
            System.out.print("Distance : "); int w=readInt();
            System.out.print("Directed? 1=Yes 0=No: "); int d=readInt();
            g.addEdge(u,t,w,d==1);
        }
        while (true) {
            System.out.println("\n1. Find path (BFS)  2. Shortest path (Dijkstra)");
            System.out.println("3. Minimum cost wiring (Kruskal)  4. Task order  5. Back");
            System.out.print("Choice: "); int ch = readInt();
            if (ch == 5) break;
            int src=0, dest=0;
            if (ch == 1 || ch == 2) {
                System.out.print("Source room (0-"+(v-1)+"): ");      src=readInt();
                if(src<0||src>=v){System.out.println("Invalid.");continue;}
                System.out.print("Destination room (0-"+(v-1)+"): "); dest=readInt();
                if(dest<0||dest>=v){System.out.println("Invalid.");continue;}
            }
            switch (ch) {
                case 1: g.bfs(src, dest, names);       break;
                case 2: g.dijkstra(src, dest, names);  break;
                case 3: g.kruskalMST(names);           break;
                case 4: g.topoSort(names);             break;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ====== SORTING MENU ======
    static void sortMenu() {
        System.out.println("\n--- Sort Pet Records ---");
        if (all.isEmpty()) { System.out.println("No pets."); return; }
        while (true) {
            System.out.println("\n1. Sort by ID (Merge Sort)");
            System.out.println("2. Sort by Age (Quick Sort)");
            System.out.println("3. Sort by Weight (Quick Sort)");
            System.out.println("4. Back");
            System.out.print("Choice: "); int ch = readInt();
            if (ch == 4) break;
            Pet[] arr = all.toArray(new Pet[0]);
            System.out.println("Before:"); Sorter.print(arr);
            switch (ch) {
                case 1: Sorter.mergeSort(arr, 0, arr.length-1); break;
                case 2: Sorter.quickSortByAge(arr, 0, arr.length-1); break;
                case 3: Sorter.quickSortByWeight(arr, 0, arr.length-1); break;
                default: System.out.println("Invalid."); continue;
            }
            System.out.println("After:"); Sorter.print(arr);
        }
    }

    // ====== APPOINTMENT SCHEDULING ======
    static void appointmentMenu() {
        System.out.println("\n--- Appointment Scheduling (Maximum Non-Overlapping) ---");
        System.out.print("Number of appointments: "); int n = readInt();
        int[][] a = new int[n][3];
        for (int i = 0; i < n; i++) {
            System.out.print("Appointment "+(i+1)+" start: "); a[i][0]=readInt();
            System.out.print("Appointment "+(i+1)+" end  : "); a[i][1]=readInt();
            a[i][2]=i+1;
        }
        Arrays.sort(a, Comparator.comparingInt(x -> x[1]));
        List<int[]> sel = new ArrayList<>(); int last = -1;
        for (int[] ap : a) if (ap[0] >= last) { sel.add(ap); last = ap[1]; }
        System.out.println("Max appointments that can be scheduled: " + sel.size());
        for (int[] ap : sel)
            System.out.println("  Appointment #"+ap[2]+"  Start: "+ap[0]+"  End: "+ap[1]);
    }

    // ====== COIN CHANGE ======
    static void coinMenu() {
        System.out.println("\n--- Clinic Billing - Change Calculation ---");
        System.out.print("Bill amount (Rs): "); int bill = readInt();
        System.out.print("Amount paid (Rs): "); int paid = readInt();
        if (paid < bill) { System.out.println("Paid amount is less than bill."); return; }
        int change = paid - bill;
        int[] denoms = {500,200,100,50,20,10,5,2,1};
        System.out.println("Bill   : Rs " + bill);
        System.out.println("Paid   : Rs " + paid);
        System.out.println("Change : Rs " + change);
        if (change == 0) { System.out.println("No change needed."); return; }
        System.out.println("Change breakdown:");
        int total = 0, rem = change;
        for (int d : denoms) {
            int c = rem/d; rem %= d;
            if (c > 0) { total += c; System.out.println("  "+c+" x Rs "+d+" = Rs "+(c*d)); }
        }
        System.out.println("Total notes/coins: " + total);
    }

    // ====== DP MENU ======
    static void dpMenu() {
        while (true) {
            System.out.println("\n--- Clinical Decision Support (Dynamic Programming) ---");
            System.out.println("1. Treatment Planning within Budget");
            System.out.println("2. Compare Two Medical Histories");
            System.out.println("3. Track Weight Growth Trend");
            System.out.println("4. Optimize Lab Test Sequence");
            System.out.println("5. Find Similar Pet Name");
            System.out.println("6. Back");
            System.out.print("Choice: "); int ch = readInt();
            switch (ch) {
                case 1: {
                    System.out.print("Number of treatments: "); int n=readInt();
                    int[]w=new int[n],v=new int[n];
                    for(int i=0;i<n;i++){
                        System.out.print("Treatment "+(i+1)+" cost : ");w[i]=readInt();
                        System.out.print("Treatment "+(i+1)+" value: ");v[i]=readInt();}
                    System.out.print("Budget: ");int cap=readInt();
                    System.out.println("Max value = "+DP.knapsack(w,v,cap)); break;}
                case 2: {
                    System.out.print("History 1: ");String a=sc.nextLine().trim();
                    System.out.print("History 2: ");String b=sc.nextLine().trim();
                    System.out.println("Common subsequence length = "+DP.lcs(a,b)); break;}
                case 3: {
                    System.out.print("Number of readings: ");int n=readInt();
                    int[]arr=new int[n];
                    for(int i=0;i<n;i++){System.out.print("Weight["+i+"]: ");arr[i]=readInt();}
                    System.out.println("Longest increasing growth = "+DP.lis(arr)); break;}
                case 4: {
                    System.out.print("Number of matrices: ");int n=readInt();
                    int[]d=new int[n+1];
                    for(int i=0;i<=n;i++){System.out.print("Dimension["+i+"]: ");d[i]=readInt();}
                    System.out.println("Minimum operations = "+DP.mcm(d)); break;}
                case 5: {
                    System.out.print("Name typed : ");String a=sc.nextLine().trim();
                    System.out.print("Name in DB : ");String b=sc.nextLine().trim();
                    System.out.println("Similarity score (0=exact) = "+DP.editDist(a,b)); break;}
                case 6: return;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ====== MAIN MENU ======
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   PetCare - Smart Veterinary Clinic Management");
        System.out.println("====================================================");

        // Connect to DB and load existing records
        DBConnection.createTable();
        loadFromDB();

        while (true) {
            System.out.println("\n================= MAIN MENU =================");
            System.out.println(" 1.  Add Pet                (saves to DB)");
            System.out.println(" 2.  Search Pet             (reads from DB)");
            System.out.println(" 3.  Delete Pet             (removes from DB)");
            System.out.println(" 4.  Update Pet             (updates DB)");
            System.out.println(" 5.  Display All Pets       (from DB)");
            System.out.println(" 6.  Pet Record Traversal   (BST)");
            System.out.println(" 7.  Balanced Record Search (AVL)");
            System.out.println(" 8.  Medicine Inventory     (Segment Tree)");
            System.out.println(" 9.  Revenue Tracking       (Fenwick Tree)");
            System.out.println("10.  Room Navigation        (Graph)");
            System.out.println("11.  Sort Pet Records       (Merge/Quick Sort)");
            System.out.println("12.  Appointment Scheduling (Greedy)");
            System.out.println("13.  Billing & Change       (Coin Change)");
            System.out.println("14.  Clinical Decisions     (DP)");
            System.out.println("15.  Exit");
            System.out.println("=============================================");
            System.out.print("Choice: "); int ch = readInt();
            switch (ch) {
                case 1:  addPet();         break;
                case 2:  searchPet();      break;
                case 3:  deletePet();      break;
                case 4:  updatePet();      break;
                case 5:  displayAll();     break;
                case 6:  bstMenu();        break;
                case 7:  avlMenu();        break;
                case 8:  inventoryMenu();  break;
                case 9:  revenueMenu();    break;
                case 10: graphMenu();      break;
                case 11: sortMenu();       break;
                case 12: appointmentMenu();break;
                case 13: coinMenu();       break;
                case 14: dpMenu();         break;
                case 15:
                    DBConnection.close();
                    System.out.println("Goodbye!");
                    return;
                default: System.out.println("Invalid. Enter 1-15.");
            }
        }
    }
}
