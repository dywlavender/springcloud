package com.example.cloudjob4serviceproductmanagement.product.controller;

public class Test {

    public boolean isPalindrome(ListNode head) {
        ListNode p1 = head,p2 = head.next;
        while(p2 != null && p2.next != null){
            p1 = p1.next;
            p2 = p2.next.next;
        }

        ListNode temp = p1.next == null ? p1:p1.next;

        p1.next = null;
        ListNode s = re(temp);
        while(s != null && head != null){
            if(s.val != head.val) return false;
            s = s.next;
            head = head.next;
        }
        if( s != null || head != null) return false;
        return true;
    }
    public ListNode re(ListNode head){
        if(head == null || head.next == null) return head;
        ListNode pr =  re(head.next);
        head.next.next = head;
        head.next = null;
        return pr;
    }

    public static void main(String[] args) {
        Test s = new Test();
        ListNode listNode = new ListNode(1);
        boolean palindrome = s.isPalindrome(listNode);
        System.out.println(palindrome);

    }
}
class ListNode {
    int val;
    ListNode next;
    ListNode(int x) {
        val = x;
        next = null;
    }
}
