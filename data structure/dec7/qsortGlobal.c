#include<stdio.h>

int a[] = {10,9,8,7,6,5,4,3,2,1}
;
void swap(int x, int y) {
    int temp = a[x];
    a[x]= a[y];
    a[y] = temp;
}

int setNewpivot(int low, int high) {
    int pivot = a[high];
    int i = low - 1;
    for (int j = low; j < high; j++) {
        if (a[j] < pivot) {
            i++;
            swap(i, j);
        }
    }
    swap(i+1,high);
    return i + 1;
}

void quickSort(int low, int high) {
    if (low < high) {
        int p = setNewpivot(low, high);
        quickSort(low, p - 1);
        quickSort(p + 1, high);
    }
}

int main(){

	quickSort(0,sizeof(a)/sizeof(a[0]) - 1);
	for(int i = 0; i<sizeof(a)/sizeof(a[0]);i++) printf("%d",a[i]);
	}
