#include <stdio.h>
int orignalArray[] = {5,4,4,3,3,2,2,1};
int main(){
  int size = sizeof(orignalArray)/sizeof(orignalArray[0]);
  int max = orignalArray[0];

  //finds maximum in array
  for(int i = 0; i<size ; i++){
    if(max<orignalArray[i]) max = orignalArray[i];
  }
  //creates cumulative array
   int cumArray[max+1];
  for(int i = 0;  i< max+1 ; i++) cumArray[i]=0;
  for(int i = 0;  i< size ; i++) cumArray[orignalArray[i]]++;
  for(int i = 1;  i< max+1 ; i++) cumArray[i] = cumArray[i]+cumArray[i-1];
  //makes sorted array
  int output[size];
  for(int i = size-1;  i>=0 ; i--) {
    output[cumArray[orignalArray[i]]-1] = orignalArray[i];
    cumArray[orignalArray[i]]--;
  }

  //prints the result
  for(int i = 0;  i< 8 ; i++) printf("%d",output[i]);

}





