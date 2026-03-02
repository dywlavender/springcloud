package com.baidu.cloudsecurity.leetcode;

import com.baidu.cloudsecurity.entity.Payment;

import java.util.*;


public class Solution118 {
    public static List<List<Integer>> generate(int numRows) {
        List<List<Integer>> ans = new ArrayList<List<Integer>>();
        List<Integer> subAns1 = new ArrayList<Integer>();
        subAns1.add(1);
        ans.add(subAns1);
        for(int i=1 ;i<numRows;i++){
            List<Integer> before = ans.get(i-1);
            List<Integer> subAns = new ArrayList<Integer>();
            for(int j =0;j<i+1;j++){
                int temp = (j-1>=0 ? before.get(j-1):0) + (j<i ? before.get(j):0);
                subAns.add(temp);
            }
            ans.add(subAns);
        }
        return ans;
    }
    public static int rob(int[] nums) {
        int[] ans = new int[nums.length];
        ans[0] = nums[0];
        for(int i = 1;i<nums.length;i++){
            ans[i] = i-2>=0?Math.max(ans[i-2]+nums[i],ans[i-1]):Math.max(nums[i],ans[i-1]);
        }
        return ans[nums.length-1];
    }


    public static int coinChange(int[] coins, int amount) {
        int[] ans = new int[amount+1];
        Arrays.fill(ans,amount+1);
        ans[0] = 0;
        for(int i=1;i<=amount;i++){
            for(int coin : coins){
                if( i - coin >=0 ) ans[i] = Math.min(ans[i],ans[i-coin]+1);
            }
        }
        return ans[amount]==amount+1?-1:ans[amount];
    }

    public static boolean wordBreak(String s, List<String> wordDict) {
        Set<String> set = new HashSet(wordDict);
        boolean[] dp = new boolean[s.length()+1];
        dp[0] = true;
        for(int i =1;i<s.length()+1;i++){
            for(String word:wordDict){
                if(i-word.length() >= 0 && dp[i-word.length()] && word.equals(s.substring(i-word.length(),i))) {

                    dp[i] =true;
                    break;
                }
            }
        }
        return dp[s.length()];
    }
    public static int numSquares(int n) {
        int[] ans = new int[n+1];
        Arrays.fill(ans,Integer.MAX_VALUE);
        ans[0] = 0;
        for(int i = 1;i<=n;i++){
            for(int j=1;j*j<=i;j++){
                ans[i] = Math.min(ans[i],ans[i-j*j]+1);
            }

        }
        return ans[n];
    }

    public int lengthOfLIS(int[] nums) {
//        nums = [10,9,2,5,3,7,101,18]
        int[] ans = new int[nums.length];
        Arrays.fill(ans,1);
        for(int i=1;i<nums.length;i++){
            for (int j =0;j<i;j++){
                if (nums[i]>nums[j]){
                    ans[i] = Math.max(ans[j]+1,ans[i]);
                }
            }
        }
        return Arrays.stream(ans).max().getAsInt();

    }

    public int maxProduct(int[] nums) {
        long[] ans = new long[nums.length];
        long[] min = new long[nums.length];
        for(int i =1;i<nums.length;i++){
            ans[i] = nums[i];
            min[i] = nums[i];
            ans[i] = Math.max(Math.max(nums[i],ans[i-1] * nums[i]),min[i-1]*nums[i]);
            min[i] = Math.min(Math.min(nums[i],ans[i-1] * nums[i]),min[i-1]*nums[i]);
        }
        return  (int)Arrays.stream(ans).max().getAsLong();

    }

    public boolean canPartition(int[] nums) {
        int[] array = Arrays.stream(nums).sorted().toArray();
        if (Arrays.stream(array).sum() %2 != 0) return false;
        int avg = Arrays.stream(array).sum() /2;
        int max = Arrays.stream(array).max().getAsInt();
        if (max> avg) return false;
        int sum = 0;
        int j = array.length-1;
        for(int i=0;i<array.length;i++){
            sum += array[i];
            while (sum + array[j] > avg && j>i){
                j--;
            }
            if(sum == avg || sum + array[j] == avg){
                return true;
            }
            sum += array[j];
        }
        return false;
    }

    public double findMedianSortedArrays(int[] nums1, int[] nums2) {
        int k = (nums1.length  + nums2.length) ;
        int val1 = (k+1)/2;
        int val2 = (k+2) / 2;

        int x = findKth(nums1,0,nums2,0,val1);
        int y = findKth(nums1,0,nums2,0,val2);
        return 1.0 * (x + y) /2 ;
    }
    public int findKth(int[] nums1,int a,int[] nums2,int b,int k){

        if(a>=nums1.length) return nums2[b+k-1];
        if(b>=nums2.length) return nums1[a+k-1];
        if(k==1) return Math.min(nums1[a],nums2[b]);

        int half = k /2 ;
        int v1 = a + half  > nums1.length ? nums1[nums1.length-1] : nums1[a+half-1];
        int c1 = a + half  > nums1.length ? nums1.length -a : half ;

        int v2 = b + half  >= nums2.length ? nums2[nums2.length-1] : nums2[b+half-1];
        int c2 = b + half  >= nums2.length ? nums2.length -b: half ;


        if(v2> v1){
            return findKth(nums1,a+c1,nums2,b,k-c1);
        }
        return findKth(nums1,a,nums2,b+c2,k-c2);

    }


    public int lengthOfLongestSubstring(String s) {
        Map<Character,Integer> count= new HashMap<Character,Integer>();
        int y = 0;
        int ans = 0;
        for(int x=0;x<s.length();x++){
            char c = s.charAt(x);
            count.merge(c,1,Integer::sum);
            while (count.get(c)>1){
                count.merge(s.charAt(y), -1,Integer::sum);
                y++;            }
            ans =Math.max(ans,x-y+1);
        }
        return  ans;
    }
    public static void main(String[] args) {
//        List<List<Integer>> ans = generate(5);
//        int rob = rob(new int[]{1, 2, 3, 1});
//        int coinChange = coinChange(new int[]{2, 5, 10, 1}, 27);
//        boolean wordBreak = wordBreak("leetcode", Arrays.asList("leet", "code"));
//        int i = numSquares(12);
//        int i = new Solution118().lengthOfLIS(new int[]{10,9,2,5,3,7,101,18});
        Solution118 solution118 = new Solution118();
//        boolean b = solution118.canPartition(new int[]{2,2,3,5});
        int i = solution118.lengthOfLongestSubstring("abcabcbb");
    }




}
