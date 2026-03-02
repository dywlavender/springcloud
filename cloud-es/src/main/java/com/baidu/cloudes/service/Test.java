package com.baidu.cloudes.service;

import java.lang.invoke.VarHandle;
import java.util.*;

public class Test {

    public  int maxEvents(int[][] events){
        int max = 0;
        for (int i = 0; i < events.length; i++) {
            max = Math.max(max,events[i][1]);
        }

        List< Integer>[] list = new ArrayList[max+1];
        for(int[] event:events){
            list[event[0]].add(event[1]);
        }
        int ans = 0;
        PriorityQueue<Integer> integers = new PriorityQueue<>();
        for(int i=0;i<max;i++){
            while (!integers.isEmpty() && integers.peek()<i){
                integers.poll();
            }

            for(int j=0;j<list[i].size();j++){
                integers.offer(list[i].get(j));
            }
            if (!integers.isEmpty()){
                ans++;
                integers.poll();
            }
        }
        return ans;
    }

    public int longestConsecutive(int[] nums) {
        Map<Integer,Integer> map = new HashMap<>();
        int ans = 1;
        for(int i=0;i<nums.length;i++){
            if(map.containsKey(nums[i]-1)){
                map.put(nums[i],map.get(nums[i]-1)+1);
                ans = Math.max(map.get(nums[i]-1)+1,ans);
            }else{
                map.put(nums[i],1);
            }

        }
        return ans;
    }

    public List<List<String>> groupAnagramss(String[] strs) {
        Map<String,List<String>> sMap  = new HashMap<>();
        for(String str : strs){
            char[] c = str.toCharArray();
            Arrays.sort(c);
            String s = new String(c);
            List<String> list = sMap.getOrDefault(s,new ArrayList<>());
            list.add(str);
        }
        return new ArrayList<>(sMap.values());
    }
    public List<List<String>> groupAnagrams(String[] strs) {
        Map<String,List<String>> map = new HashMap<>();
        for(String str:strs){
            char[] array = str.toCharArray();
            Arrays.sort(array);
            String s = new String(array);
            List<String> list = map.getOrDefault(s,new ArrayList<String>());
            list.add(s);
            map.put(s,list);
        }
        return new ArrayList<>(map.values());

    }

    public int[] twoSum(int[] nums, int target) {
        Map<Integer,Integer> set = new HashMap<>();
        for(int num:nums){
            set.put(num,set.getOrDefault(num,0)+1);
        }
        int x =0,y=0;

        for(Map.Entry<Integer,Integer> entry:set.entrySet()){
            if(set.containsKey(target-entry.getKey())){
                if(entry.getKey()==target-entry.getKey() && entry.getValue()>1){
                    x = entry.getKey();
                    y = entry.getKey();
                }else {
                    x = entry.getKey();
                    y = target-entry.getKey();
                }
            }
        }
        int[] ans = new int[2];
        for(int i =0;i<nums.length;i++){
            if (nums[i]==x ){
                ans[0] = i;
                continue;
            }
            if (nums[i]==y){
                ans[1] =i;
            }
        }
        for(int i=0;i<nums.length;i++){
            if(set.containsKey(nums[i])){
                return new int[]{i,set.get(target-nums[i])};
            }
            set.put(target-nums[i],i);
        }
        return ans;

    }


    public boolean canPartition(int[] nums) {
        Arrays.sort(nums);
        int mid = Arrays.stream(nums).sum()/2;
        int s = 0;
        for(int i=0;i<nums.length;i++){
            s = s+nums[i];
            if(s==mid) return true;
        }
        return false;
    }

    public int lengthOfLIS(int[] nums) {
        int[] ans = new int[nums.length+1];
        Arrays.fill(ans,1);
        for(int i=1;i<nums.length;i++){
            for(int j =0;j<i;j++){
                if(nums[j]<nums[i]){
                    ans[i] = Math.max(ans[i],ans[j]+1);
                }
            }
        }
        Arrays.sort(ans);
        return ans[nums.length];
    }


    public boolean wordBreak(String s, List<String> wordDict) {
        int[] ans = new int[s.length()+1];
        ans[0] = 1;
        for (int i=0;i<s.length()+1;i++){
            for(int j=0;j<i;j++){
                if(ans[j]>0 && wordDict.contains(s.substring(j,i))){
                    ans[i] = 1;
                }
            }
        }

        return ans[s.length()+1]==1;
    }
    public List<List<Integer>> generate(int numRows) {
        List<Integer> first = new ArrayList<>();
        first.add(1);
        List<List<Integer>> res = new ArrayList<>();
        res.add(first);
        for (int i = 1; i < numRows; i++) {
            List<Integer> pre = res.get(i - 1);
            List<Integer> cur = new ArrayList<>();
            for (int j = 0; j < i+1; j++) {
               if (j==0 || j==i){
                   cur.add(1);
               }else{
                   cur.add(pre.get(j-1)+pre.get(j));
               }
            }
            res.add(cur);
        }
        return res;
    }
    public static void main(String[] args) {
//        List<List<Integer>> generate = new Test().generate(5);
//        System.out.println( generate);

        ArrayList<Integer> integers = new ArrayList<>();
        integers.add(1);
        integers.add(3);
        integers.add(5);
        integers.add(2);
        integers.sort(new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return o1-o2;
            }
        });
        System.out.println(integers);
    }
}
