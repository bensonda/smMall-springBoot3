package com.sm.s;

import com.sm.domain.po.Address;
import org.openjdk.jol.info.ClassLayout;

import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.StampedLock;
import java.util.stream.IntStream;


class Test {
    public static Object lock1 = new Object();
    public static Object lock2 = new Object();
    public static void main(String[] args) {
        productQueries(15, new int[][]{{0,1},{0,2},{0,3},{1,2},{1,3},{2,3}});
        System.out.println(ClassLayout.parseInstance(lock1).toPrintable());
        synchronized (lock1){
            System.out.println(ClassLayout.parseInstance(lock1).toPrintable());
        }
    }


      public class ListNode {
      int val;
      ListNode next;
      ListNode() {}
      ListNode(int val) { this.val = val; }
      ListNode(int val, ListNode next) { this.val = val; this.next = next; }
  }
    class Node {
        public int val;
        public List<Node> neighbors;

        public Node() {
            val = 0;
            neighbors = new ArrayList<Node>();
        }

        public Node(int _val) {
            val = _val;
            neighbors = new ArrayList<Node>();
        }

        public Node(int _val, ArrayList<Node> _neighbors) {
            val = _val;
            neighbors = _neighbors;
        }
    }
 public static class TreeNode {
     int val;
     TreeNode left;
     TreeNode right;

     TreeNode() {
     }

     TreeNode(int val) {
         this.val = val;
     }

     TreeNode(int val, TreeNode left, TreeNode right) {
         this.val = val;
         this.left = left;
         this.right = right;
     }
 }
    public int countTrapezoids(int[][] points) {
        HashMap<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < points.length; i++) {
            map.merge(points[i][1], 1, Integer::sum);
        }
        long zuh = 0;
        long res = 0;
        for (Integer count : map.values()) {
            long tmp = (((long) count * (count - 1)) / 2) % 1000000007;
            res += (zuh * tmp) % 1000000007;
            zuh = (tmp + zuh) % 1000000007;
        }
        return (int) (res % 1000000007);
    }

    public static int[] productQueries(int n, int[][] queries) {
        int x = 1;
        ArrayList<Integer> list = new ArrayList<>();
        for(int i = 0;i<32;i++){
            if((n & x) == 1){
                list.add(x);
            }
            x<<=1;
        }
        int[] ans = new int[queries.length];
        int i = 0;
        for(int[] query : queries){
            int res = 1;
            for(int j = query[0]; j<= query[1];j++){
                res = (int)((long)(res * list.get(j))) % 1_000_000_007;
            }
            ans[i++] = res;
        }
        return ans;
    }


}












