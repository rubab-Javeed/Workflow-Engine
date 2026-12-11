package ds;

import java.util.*;
import models.Employee;

/**
 * Self-balancing AVL Tree ordered by (activeWorkload, employeeId)
 * to locate and update least-burdened resources in O(log n).
 */
public class WorkloadAVLTree {

    private static class AVLNode {
        Employee emp;
        AVLNode left;
        AVLNode right;
        int height;

        AVLNode(Employee emp) {
            this.emp = emp;
            this.height = 1;
        }
    }

    private AVLNode root;

    private int compare(Employee a, Employee b) {
        if (a.getActiveWorkload() != b.getActiveWorkload()) {
            return Integer.compare(a.getActiveWorkload(), b.getActiveWorkload());
        }
        return Integer.compare(a.getId(), b.getId());
    }

    private int height(AVLNode n) {
        return n == null ? 0 : n.height;
    }

    private int balanceFactor(AVLNode n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode t2 = x.right;
        x.right = y;
        y.left = t2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode t2 = y.left;
        y.left = x;
        x.right = t2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    private AVLNode rebalance(AVLNode node) {
        node.height = Math.max(height(node.left), height(node.right)) + 1;
        int bf = balanceFactor(node);

        if (bf > 1 && balanceFactor(node.left) >= 0) {
            return rotateRight(node);
        }
        if (bf > 1 && balanceFactor(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (bf < -1 && balanceFactor(node.right) <= 0) {
            return rotateLeft(node);
        }
        if (bf < -1 && balanceFactor(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    public void insert(Employee emp) {
        root = insertRec(root, emp);
    }

    private AVLNode insertRec(AVLNode node, Employee emp) {
        if (node == null) return new AVLNode(emp);
        int cmp = compare(emp, node.emp);
        if (cmp < 0) node.left = insertRec(node.left, emp);
        else if (cmp > 0) node.right = insertRec(node.right, emp);
        else node.emp = emp;
        return rebalance(node);
    }

    public void deleteById(int empId) {
        root = deleteByIdRec(root, empId);
    }

    private AVLNode deleteByIdRec(AVLNode node, int empId) {
        if (node == null) return null;
        if (node.emp.getId() != empId) {
            node.left = deleteByIdRec(node.left, empId);
            node.right = deleteByIdRec(node.right, empId);
            return rebalance(node);
        }
        if (node.left == null) return node.right;
        if (node.right == null) return node.left;

        AVLNode successor = minValueNode(node.right);
        node.emp = successor.emp;
        node.right = deleteByIdRec(node.right, successor.emp.getId());
        return rebalance(node);
    }

    private AVLNode minValueNode(AVLNode node) {
        AVLNode curr = node;
        while (curr.left != null) curr = curr.left;
        return curr;
    }

    public void refreshWorkload(Employee emp, int newWorkload) {
        deleteById(emp.getId());
        emp.setActiveWorkload(newWorkload);
        insert(emp);
    }

    public Employee findLeastLoadedFrom(List<Employee> candidates) {
        if (candidates == null || candidates.isEmpty()) return null;
        Set<Integer> allowedIds = new HashSet<>();
        for (Employee e : candidates) allowedIds.add(e.getId());

        List<Employee> ordered = inOrderList();
        for (Employee e : ordered) {
            if (allowedIds.contains(e.getId())) {
                return e;
            }
        }
        return candidates.get(0);
    }

    public List<Employee> inOrderList() {
        List<Employee> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(AVLNode node, List<Employee> result) {
        if (node == null) return;
        inOrderRec(node.left, result);
        result.add(node.emp);
        inOrderRec(node.right, result);
    }
}