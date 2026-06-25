package algorithms;

import java.util.Arrays;

// Dynamic Programming Algorithms
// Used for: Clinical decision support in pet healthcare
public class DP {

    // Treatment planning within budget - 0/1 Knapsack O(n*W)
    public static int knapsack(int[] w, int[] v, int C) {
        int n = w.length; int[][] dp = new int[n+1][C+1];
        for (int i=1;i<=n;i++) for (int c=0;c<=C;c++) {
            dp[i][c] = dp[i-1][c];
            if (w[i-1]<=c) dp[i][c] = Math.max(dp[i][c], dp[i-1][c-w[i-1]]+v[i-1]);
        }
        return dp[n][C];
    }

    // Compare medical histories - LCS O(m*n)
    public static int lcs(String a, String b) {
        int m=a.length(), n=b.length(); int[][] dp=new int[m+1][n+1];
        for (int i=1;i<=m;i++) for (int j=1;j<=n;j++)
            dp[i][j] = a.charAt(i-1)==b.charAt(j-1) ? dp[i-1][j-1]+1 : Math.max(dp[i-1][j],dp[i][j-1]);
        return dp[m][n];
    }

    // Weight growth trend - LIS O(n^2)
    public static int lis(int[] arr) {
        int n=arr.length; int[] dp=new int[n]; Arrays.fill(dp,1);
        for (int i=1;i<n;i++) for (int j=0;j<i;j++)
            if (arr[j]<arr[i]) dp[i]=Math.max(dp[i],dp[j]+1);
        int mx=0; for (int v:dp) mx=Math.max(mx,v); return mx;
    }

    // Lab test sequence optimization - Matrix Chain Multiplication O(n^3)
    public static long mcm(int[] d) {
        int n=d.length-1; long[][] dp=new long[n][n];
        for (int len=2;len<=n;len++) for (int i=0;i<=n-len;i++) {
            int j=i+len-1; dp[i][j]=Long.MAX_VALUE;
            for (int k=i;k<j;k++) {
                long c=dp[i][k]+dp[k+1][j]+(long)d[i]*d[k+1]*d[j+1];
                dp[i][j]=Math.min(dp[i][j],c);
            }
        }
        return dp[0][n-1];
    }

    // Find similar pet name - Edit Distance O(m*n)
    public static int editDist(String a, String b) {
        int m=a.length(), n=b.length(); int[][] dp=new int[m+1][n+1];
        for (int i=0;i<=m;i++) dp[i][0]=i;
        for (int j=0;j<=n;j++) dp[0][j]=j;
        for (int i=1;i<=m;i++) for (int j=1;j<=n;j++)
            dp[i][j] = a.charAt(i-1)==b.charAt(j-1) ? dp[i-1][j-1]
                : 1+Math.min(dp[i-1][j-1], Math.min(dp[i-1][j], dp[i][j-1]));
        return dp[m][n];
    }
}
