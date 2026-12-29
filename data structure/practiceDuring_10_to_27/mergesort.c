#include <stdio.h>
void merge(int a[], int low, int mid, int high) {
    int temp[high - low + 1];
    int i = low, j = mid + 1, k = 0;
    while (i <= mid && j <= high) {
        if (a[i] <= a[j]) temp[k++] = a[i++];
        else temp[k++] = a[j++];
    }
    while (i <= mid)  temp[k++] = a[i++];
    while (j <= high) temp[k++] = a[j++];
    for (k = 0; k <= high - low; k++) a[low + k] = temp[k];
}

void mergeSort(int a[], int low, int high) {
    if (low < high) {
        int mid = (low + high) / 2;
        mergeSort(a, low, mid);
        mergeSort(a, mid + 1, high);
        merge(a, low, mid, high);
    }
}

int main(){
  int a[10] = {10,9,8,5,6,7,2,1,3,4};
  mergeSort(a,0,10);

  for(int i = 0;i<10; i++){
    printf("%d ",merged[i]);
  }

}
