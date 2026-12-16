#include<stdio.h>

int main(){
  int arr[] = {3,2,1};
  int size = sizeof(arr)/sizeof(arr[0]);
  int temp;
  for(int i = 1; i<size;i++){
    temp = arr[i];
    for(int j = i-1;j>=0;j--){
      if(arr[j]>temp){arr[j+1] = arr[j];
      }
      arr[j] = temp;
    }
  }

for(int i = 0; i<size; i++) printf("%d",arr[i]);
}
