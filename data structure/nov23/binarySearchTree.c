#include<stdio.h>
#include<stdlib.h>

typedef struct node{
int data;
struct node *left;
struct node *right;
}node;

node *createnode(int data);
void addNode(node **root,int data); 
void search(node *root,int data);
void freeTree(node *root);
void deleteAnode(node **root,int data);
int main(){
node *root = createnode(15);
addNode(&root,15);
addNode(&root,20);
addNode(&root,23);
addNode(&root,10);
addNode(&root,8);
addNode(&root,7);
addNode(&root,11);

search(root,12);
search(root,20);
deleteAnode(&root,20);
search(root,20);
search(root,7);
search(root,8);
search(root,11);
search(root,15);

freeTree(root);
}
void freeTree(node *root){
  if(root == NULL) return;
  freeTree(root->right);
  freeTree(root->left);
  free(root);
}


node *createnode(int data){
  node *newnode = (node*)malloc(sizeof(node));
  newnode->data = data;
  newnode->right = NULL;
  newnode->left = NULL;

  return newnode;
}

void addNode(node **root,int data){

  node *temp = *root;
  if(data>(*root)->data){

    if((*root)->right == NULL){
      (*root)->right = createnode(data);
      return;
    }
    else{
      temp = (*root)->right;
      addNode(&temp,data);
      return;
    } 
  }
  else if(data<(*root)->data || data == (*root)->data){
    if((*root)->left == NULL){
      (*root)->left = createnode(data);
      return;
    }
    else{
      temp = (*root)->left;
      addNode(&temp,data);
      return;
    } 
  }
}

void search(node *root, int data){
  node *temp = root;
  if(temp->data == data){
    printf("FOUND %d\n",data);
    return;
  }//base conditippm


  if(data > root->data){
    if(root->right == NULL){
      printf("NOT FOUND\n");
      return;
    }
    else{
        temp = root->right;
        search(temp,data);
        return;
      }
  }

  if(data<root->data){
    if(root->left == NULL){
      printf("NOT FOUND\n");
      return;
    }
    else{
        temp = root->left;
        search(temp,data);
        return;
      }
    }
}

void deleteAnode(node **root,int data){
  node *current = *root;
  
  if(current->data < data){
    deleteAnode(&current->right,data);
    return;
   }
  else if(current->data > data){
    deleteAnode(&current->left,data);
    return;
  }

  node *delete = current;

  if(current->right == NULL && current->left == NULL){
    free(*root);
    *root = NULL;
    return;
  }

  else if(current->left == NULL && current->right != NULL ){
    *root = (*root)->right;
    free(current);
    return;
  }
  else if(current->right == NULL && current->left != NULL){
    *root = (*root)->left;
    free(current);
    return;
  }

  
  else{
    current = delete->right;
    while(current->left != NULL){
      current = current->left;
    }
    delete->data = current->data;
    deleteAnode(&delete->right,current->data);
    return;
  }
}


