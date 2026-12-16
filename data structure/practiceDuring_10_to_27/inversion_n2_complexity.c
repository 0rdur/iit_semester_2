#include <stdio.h>
int main(){
  int arr[10] = {10,9,8,7,6,5,4,3,2,1};
  int size = sizeof(arr)/sizeof(arr[0]);
  int inversion = 0;
  for(int i = 0;i<size;i++){
    for(int j = 0;j<size;j++){
      if(arr[i]>arr[j]) inversion++;
    }
  }
  printf("inversion count is %d\n",inversion);
}
