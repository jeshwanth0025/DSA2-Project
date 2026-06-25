package algorithms;

import model.Pet;

// Sorting Algorithms for Pet Records
// Two best algorithms used:
//   1. Merge Sort  - Stable, O(n log n) always — best for sorting by ID
//   2. Quick Sort  - Fast in practice, O(n log n) avg — best for sorting by age/weight
public class Sorter {

    // Merge Sort - stable, divide and conquer, O(n log n)
    public static void mergeSort(Pet[] a, int l, int r) {
        if (l >= r) return;
        int m = (l+r)/2;
        mergeSort(a, l, m); mergeSort(a, m+1, r);
        Pet[] tmp = new Pet[r-l+1];
        int i = l, j = m+1, k = 0;
        while (i <= m && j <= r) tmp[k++] = (a[i].id <= a[j].id) ? a[i++] : a[j++];
        while (i <= m) tmp[k++] = a[i++];
        while (j <= r) tmp[k++] = a[j++];
        System.arraycopy(tmp, 0, a, l, tmp.length);
    }

    // Quick Sort by age - fast in practice, O(n log n) avg
    public static void quickSortByAge(Pet[] a, int l, int r) {
        if (l >= r) return;
        int pivot = a[r].age, i = l-1;
        for (int j = l; j < r; j++) if (a[j].age <= pivot) { i++; Pet t=a[i]; a[i]=a[j]; a[j]=t; }
        Pet t = a[i+1]; a[i+1] = a[r]; a[r] = t;
        int p = i+1;
        quickSortByAge(a, l, p-1); quickSortByAge(a, p+1, r);
    }

    // Quick Sort by weight
    public static void quickSortByWeight(Pet[] a, int l, int r) {
        if (l >= r) return;
        double pivot = a[r].weight; int i = l-1;
        for (int j = l; j < r; j++) if (a[j].weight <= pivot) { i++; Pet t=a[i]; a[i]=a[j]; a[j]=t; }
        Pet t = a[i+1]; a[i+1] = a[r]; a[r] = t;
        int p = i+1;
        quickSortByWeight(a, l, p-1); quickSortByWeight(a, p+1, r);
    }

    public static void print(Pet[] a) { for (Pet p : a) p.show(); }
}
