#include <stdio.h>
#include <stdlib.h>

typedef struct node {
    int data;
    struct node *left;
    struct node *right;
} node;

node *createnode(int data);
node *addNode(node *root, int data);
void search(node *root, int data);
void freeTree(node *root);

int main(void) {
    node *root = NULL;
    int vals[] = {15, 15, 20, 23, 10, 8, 7, 11};
    for (int i = 0; i < 8; i++)
        root = addNode(root, vals[i]);

    search(root, 12);   // NOT FOUND
    search(root, 15);   // found 15

    freeTree(root);
    return 0;
}

node *createnode(int data) {
    node *n = malloc(sizeof(node));
    if (n == NULL) {
        perror("malloc");
        exit(1);
    }
    n->data = data;
    n->left = NULL;
    n->right = NULL;
    return n;
}

// returns the (possibly new) root of this subtree
node *addNode(node *root, int data) {
    if (root == NULL)
        return createnode(data);
    if (data > root->data)
        root->right = addNode(root->right, data);
    else                       // <= goes left, as in your version
        root->left = addNode(root->left, data);
    return root;
}

void search(node *root, int data) {
    if (root == NULL) {
        printf("NOT FOUND\n");
        return;
    }
    if (data == root->data) {
        printf("found %d\n", data);
        return;
    }
    if (data > root->data)
        search(root->right, data);
    else
        search(root->left, data);
}

void freeTree(node *root) {
    if (root == NULL) return;
    freeTree(root->left);
    freeTree(root->right);
    free(root);
}
