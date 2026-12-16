#include <stdio.h>

int main(){
  int arr[] = {3,2,1};
  int size = sizeof(arr)/sizeof(arr[0]);
  int min ;
  int temp;
  int idx;
  for(int i = 0;i<size;i++){
    min = arr[i];
    idx = i;
    for(int j = i;j<size;j++){
      if(arr[j]<min) {
        min = arr[j];
        idx = j;
      }
    }
    temp = arr[i];
    arr[i] = min;
    arr[idx] = temp;
  }

for(int i = 0; i<size; i++) printf("%d",arr[i]);
}
