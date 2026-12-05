#include <stdio.h>
void merge(int *a1,int *a2,int size1,int size2,int *merged,int start);
void mergeSort(int start,int end,int* merged);
int main(){
  int merged[10] = {10,9,8,5,6,7,2,1,3,4};
  mergeSort(0,10,merged);

  for(int i = 0;i<10; i++){
    printf("%d ",merged[i]);
  }

}

void merge(int *a1,int *a2,int size1,int size2,int *merged,int start){
  int i = 0;
  int j = 0;
  int k = start;
  
  while(i<size1 && j<size2){
         if(a1[i]<=a2[j])
      merged[k++] = a1[i++];
      else
      merged[k++] = a2[j++];
    }
    
    while (i < size1) merged[k++] = a1[i++];
    while (j < size2) merged[k++] = a2[j++];

}

void mergeSort(int start,int end,int* merged){
if(end-start <= 1) return;
int mid = start + (end-start)/2;
  
  mergeSort(start,mid,merged);
  mergeSort(mid,end,merged);

   
  int size1 = mid - start;
  int size2 = end - mid;
  int a1[size1],a2[size2];

    for (int i = 0; i < size1; i++) a1[i] = merged[start + i];
    for (int j = 0; j < size2; j++) a2[j] = merged[mid + j];
  //while(i< mid) a1[i++] = merged[k++];
  //while (j < end) merged[k++] = a2[j++];
   merge(a1, a2, size1, size2, merged,start);

}
