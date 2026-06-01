import java.util.*;

public class Mains {

    // Node class representing each Discord member
    static class Node {
        int joinTimestamp;   // key: member join time
        String memberName;
        int height;
        int size;            // subtree size (augmentation)
        Node left, right;

        Node(int timestamp, String name) {
            this.joinTimestamp = timestamp;
            this.memberName = name;
            this.height = 1;
            this.size = 1;
            this.left = null;
            this.right = null;
        }
    }

    // AVL Tree class with rank augmentation
    static class AVLTree {

        Node root;

        // Utility: get height of node
        int height(Node n) {
            return (n == null) ? 0 : n.height;
        }

        // Utility: get size of node
        int size(Node n) {
            return (n == null) ? 0 : n.size;
        }

        // Utility: update height and size after structural change
        void updateNode(Node n) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
            n.size = 1 + size(n.left) + size(n.right);
        }

        // Utility: get balance factor
        int getBalance(Node n) {
            return (n == null) ? 0 : height(n.left) - height(n.right);
        }

        // Right Rotation
        // Only two nodes change structure — size updated in O(1)
        Node rightRotate(Node y) {
            Node x = y.left;
            Node T2 = x.right;

            // Perform rotation
            x.right = y;
            y.left = T2;

            // Update sizes and heights (y first, then x)
            updateNode(y);
            updateNode(x);

            return x; // new root of this subtree
        }

        // Left Rotation
        Node leftRotate(Node x) {
            Node y = x.right;
            Node T2 = y.left;

            // Perform rotation
            y.left = x;
            x.right = T2;

            // Update sizes and heights (x first, then y)
            updateNode(x);
            updateNode(y);

            return y; // new root of this subtree
        }

        // Insert a member into the AVL Tree
        Node insert(Node root, int timestamp, String name) {

            // Step 1: Standard BST insert
            if (root == null) {
                return new Node(timestamp, name);
            }

            if (timestamp < root.joinTimestamp) {
                root.left = insert(root.left, timestamp, name);
            } else if (timestamp > root.joinTimestamp) {
                root.right = insert(root.right, timestamp, name);
            } else {
                // Duplicate timestamp: ignore
                return root;
            }

            // Step 2: Update height and size of this ancestor node
            updateNode(root);

            // Step 3: Get balance factor and rebalance if needed
            int balance = getBalance(root);

            // Left-Left Case
            if (balance > 1 && timestamp < root.left.joinTimestamp) {
                return rightRotate(root);
            }

            // Right-Right Case
            if (balance < -1 && timestamp > root.right.joinTimestamp) {
                return leftRotate(root);
            }

            // Left-Right Case
            if (balance > 1 && timestamp > root.left.joinTimestamp) {
                root.left = leftRotate(root.left);
                return rightRotate(root);
            }

            // Right-Left Case
            if (balance < -1 && timestamp < root.right.joinTimestamp) {
                root.right = rightRotate(root.right);
                return leftRotate(root);
            }

            return root;
        }

        // Find node with minimum key (used in delete)
        Node minValueNode(Node node) {
            Node current = node;
            while (current.left != null) {
                current = current.left;
            }
            return current;
        }

        // Delete a member by join timestamp
        Node delete(Node root, int timestamp) {

            if (root == null) return null;

            if (timestamp < root.joinTimestamp) {
                root.left = delete(root.left, timestamp);
            } else if (timestamp > root.joinTimestamp) {
                root.right = delete(root.right, timestamp);
            } else {
                // Node to delete found
                if (root.left == null || root.right == null) {
                    root = (root.left != null) ? root.left : root.right;
                } else {
                    Node successor = minValueNode(root.right);
                    root.joinTimestamp = successor.joinTimestamp;
                    root.memberName = successor.memberName;
                    root.right = delete(root.right, successor.joinTimestamp);
                }
            }

            if (root == null) return null;

            // Update height and size
            updateNode(root);

            // Rebalance
            int balance = getBalance(root);

            // Left-Left Case
            if (balance > 1 && getBalance(root.left) >= 0) {
                return rightRotate(root);
            }

            // Left-Right Case
            if (balance > 1 && getBalance(root.left) < 0) {
                root.left = leftRotate(root.left);
                return rightRotate(root);
            }

            // Right-Right Case
            if (balance < -1 && getBalance(root.right) <= 0) {
                return leftRotate(root);
            }

            // Right-Left Case
            if (balance < -1 && getBalance(root.right) > 0) {
                root.right = rightRotate(root.right);
                return leftRotate(root);
            }

            return root;
        }

        // K-th Element Query (1-indexed)
        // Core rank query using subtree size augmentation — O(log n)
        Node kthElement(Node root, int k) {
            if (root == null) return null;

            int leftSize = size(root.left);

            if (k == leftSize + 1) {
                return root;                              // current node is the k-th
            } else if (k <= leftSize) {
                return kthElement(root.left, k);          // k-th is in left subtree
            } else {
                return kthElement(root.right, k - leftSize - 1);  // adjust rank, go right
            }
        }

        // Inorder Traversal (displays members sorted by join timestamp)
        void inorder(Node root) {
            if (root != null) {
                inorder(root.left);
                System.out.print("[" + root.joinTimestamp + ": " + root.memberName + "] ");
                inorder(root.right);
            }
        }
    }

    // Main Method
    public static void main(String[] args) {

        AVLTree tree = new AVLTree();

        System.out.println("=====================================");
        System.out.println("  Discord Roster - Rank-Augmented AVL");
        System.out.println("=====================================");

        // Sample Discord members (join timestamps as keys)
        tree.root = tree.insert(tree.root, 1001, "Alice");
        tree.root = tree.insert(tree.root, 1050, "Bob");
        tree.root = tree.insert(tree.root, 980,  "Charlie");
        tree.root = tree.insert(tree.root, 1200, "Diana");
        tree.root = tree.insert(tree.root, 950,  "Eve");
        tree.root = tree.insert(tree.root, 1100, "Frank");
        tree.root = tree.insert(tree.root, 1300, "Grace");

        System.out.print("Members in seniority order: ");
        tree.inorder(tree.root);
        System.out.println();
        System.out.println("Total members: " + tree.size(tree.root));

        // k-th rank queries
        int[] ranks = {1, 3, 5, 7};
        System.out.println("\n--- K-th Seniority Queries ---");
        for (int k : ranks) {
            Node result = tree.kthElement(tree.root, k);
            if (result != null) {
                System.out.println("Rank " + k + " most senior: " + result.memberName
                        + " (joined at timestamp " + result.joinTimestamp + ")");
            }
        }

        // Delete a member and re-query
        System.out.println("\nDeleting member with timestamp 980 (Charlie)...");
        tree.root = tree.delete(tree.root, 980);
        System.out.println("Total members after deletion: " + tree.size(tree.root));

        System.out.println("\n--- K-th Seniority Queries After Deletion ---");
        for (int k : new int[]{1, 2, 3}) {
            Node result = tree.kthElement(tree.root, k);
            if (result != null) {
                System.out.println("Rank " + k + ": " + result.memberName
                        + " (timestamp " + result.joinTimestamp + ")");
            }
        }

        System.out.println("\nAVL augmentation ensures O(log n) rank queries.");
        System.out.println("Without augmentation, k-th query would cost O(n).");
    }
}

Node kthElement(Node root, int k) {
    int leftSize = size(root.left);

    if (k == leftSize + 1) return root;
    if (k <= leftSize)
        return kthElement(root.left, k);

    return kthElement(root.right,
                      k - leftSize - 1);
}
