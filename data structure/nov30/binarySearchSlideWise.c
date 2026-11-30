#include<stdio.h>

int recurse(int start,int end,int arr[],int target);
int main(){
	int arr[100];

	for (int i = 1; i<=100;i++){
		arr[i-1] = i;
	}
  int size =sizeof(arr)/sizeof(arr[0]) ;
	int idx = recurse(0,size -1,arr,40);


  if(idx==-1)
		printf("not found\n");
  else 
	  printf(" %d\n",idx);

}

int recurse(int start,int end,int arr[],int target){
             	int mid = (end - start)/2 + start;

  if(start>end) return -1;

		if(target == arr[mid]) return mid;

    else if(arr[mid] > target) {
		      return recurse(start,mid-1,arr,target);}
		else{
		      return recurse(mid+1,end,arr,target);}
}
