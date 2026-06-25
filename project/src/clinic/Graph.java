package clinic;

import java.util.*;

// Graph - Clinic Room Navigation System
// Two best algorithms used:
//   1. Dijkstra     - Shortest path between rooms (weighted)
//   2. BFS          - Level-by-level room traversal (unweighted)
// Also includes: Kruskal MST (minimum wiring), Topological Sort (task order)
public class Graph {

    public int V;
    public List<int[]>[] adj;
    public List<int[]> edgeList = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public Graph(int v) {
        V = v; adj = new List[v];
        for (int i = 0; i < v; i++) adj[i] = new ArrayList<>();
    }

    public void addEdge(int u, int v, int w, boolean directed) {
        if (u < 0 || u >= V || v < 0 || v >= V) {
            System.out.println("  Invalid room. Use 0 to " + (V-1)); return;
        }
        adj[u].add(new int[]{v, w});
        edgeList.add(new int[]{u, v, w});
        if (!directed) adj[v].add(new int[]{u, w});
    }

    // ---- BFS: Room-by-room traversal, find path ----
    public void bfs(int src, int dest, String[] names) {
        boolean[] vis = new boolean[V]; int[] par = new int[V];
        Arrays.fill(par, -1);
        Queue<Integer> q = new LinkedList<>();
        vis[src] = true; q.add(src);
        System.out.print("  BFS traversal : ");
        while (!q.isEmpty()) {
            int u = q.poll(); System.out.print(names[u] + " -> ");
            for (int[] e : adj[u]) if (!vis[e[0]]) { vis[e[0]]=true; par[e[0]]=u; q.add(e[0]); }
        }
        System.out.println("END");
        printPath(src, dest, par, names);
    }

    // ---- Dijkstra: Shortest weighted path between rooms ----
    public void dijkstra(int src, int dest, String[] names) {
        int[] dist = new int[V]; int[] par = new int[V];
        Arrays.fill(dist, Integer.MAX_VALUE); Arrays.fill(par, -1);
        dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{src, 0});
        while (!pq.isEmpty()) {
            int[] c = pq.poll(); int u = c[0], d = c[1];
            if (d > dist[u]) continue;
            for (int[] e : adj[u]) if (dist[u]+e[1] < dist[e[0]]) {
                dist[e[0]] = dist[u]+e[1]; par[e[0]] = u; pq.add(new int[]{e[0], dist[e[0]]});
            }
        }
        System.out.println("  Shortest distances from " + names[src] + ":");
        for (int i = 0; i < V; i++)
            System.out.println("    to " + names[i] + " = " + (dist[i]==Integer.MAX_VALUE?"unreachable":dist[i]));
        System.out.println();
        if (dist[dest] == Integer.MAX_VALUE) System.out.println("  No path to " + names[dest]);
        else { printPath(src, dest, par, names); System.out.println("  Shortest distance = " + dist[dest]); }
    }

    // ---- Kruskal MST: Minimum cost to connect all rooms ----
    int[] ufPar, ufRnk;
    void initUF() { ufPar=new int[V]; ufRnk=new int[V]; for(int i=0;i<V;i++)ufPar[i]=i; }
    int find(int x) { if(ufPar[x]!=x)ufPar[x]=find(ufPar[x]); return ufPar[x]; }
    void union(int a,int b) {
        int ra=find(a),rb=find(b); if(ra==rb)return;
        if(ufRnk[ra]<ufRnk[rb]){int t=ra;ra=rb;rb=t;}
        ufPar[rb]=ra; if(ufRnk[ra]==ufRnk[rb])ufRnk[ra]++;
    }
    public void kruskalMST(String[] names) {
        List<int[]> e = new ArrayList<>(edgeList);
        e.sort(Comparator.comparingInt(a -> a[2]));
        initUF(); int total = 0;
        System.out.println("  Minimum Spanning Tree (min cost to connect all rooms):");
        for (int[] ed : e) if (find(ed[0]) != find(ed[1])) {
            union(ed[0], ed[1]); total += ed[2];
            System.out.println("    " + names[ed[0]] + " -- " + names[ed[1]] + "  cost=" + ed[2]);
        }
        System.out.println("  Total minimum cost = " + total);
    }

    // ---- Topological Sort: Order treatment/task steps ----
    public void topoSort(String[] names) {
        boolean[] vis = new boolean[V]; Deque<Integer> stk = new ArrayDeque<>();
        for (int i = 0; i < V; i++) if (!vis[i]) topoH(i, vis, stk);
        System.out.print("  Task Order: ");
        while (!stk.isEmpty()) System.out.print(names[stk.pop()] + " -> ");
        System.out.println("END");
    }
    void topoH(int u, boolean[] vis, Deque<Integer> stk) {
        vis[u] = true;
        for (int[] e : adj[u]) if (!vis[e[0]]) topoH(e[0], vis, stk);
        stk.push(u);
    }

    private void printPath(int s, int d, int[] par, String[] names) {
        if (s == d) { System.out.println("  Same room."); return; }
        if (par[d] == -1) { System.out.println("  No path from " + names[s] + " to " + names[d]); return; }
        List<String> path = new ArrayList<>();
        for (int c = d; c != -1; c = par[c]) path.add(names[c]);
        Collections.reverse(path);
        System.out.println("  Path: " + String.join(" -> ", path));
    }
}
