#include<stdio.h>

void swap(int *x, int *y) {
    int temp = *x;
    *x = *y;
    *y = temp;
}

int setNewpivot(int a[], int low, int high) {
    int pivot = a[high];
    int i = low - 1;
    for (int j = low; j < high; j++) {
        if (a[j] < pivot) {
            i++;
            swap(&a[i], &a[j]);
        }
    }
    swap(&a[i + 1], &a[high]);
    return i + 1;
}

void quickSort(int a[], int low, int high) {
    if (low < high) {
        int p = setNewpivot(a, low, high);
        quickSort(a, low, p - 1);
        quickSort(a, p + 1, high);
    }
}

int main(){
	int a[] = {10,9,8,7,6,5,4,3,2,1};

	quickSort(a,0,sizeof(a)/sizeof(a[0]) - 1);
	for(int i = 0; i<sizeof(a)/sizeof(a[0]);i++) printf("%d",a[i]);
	}
