package com.baidu.cloudsecurity.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayDeque;
import java.util.HashMap;

@Controller
public class LoginController {

    @GetMapping("/")
    public String index(){

        return "index";
    }



    public static int[] dailyTemperatures(int[] T) {
        ArrayDeque<Integer> arrayDeque = new ArrayDeque<>();
        int[] ans = new int[T.length];
        for(int i=T.length-1;i>0;i--){
            while(!arrayDeque.isEmpty() && T[i]> T[arrayDeque.peek()]){
                arrayDeque.pop();
            }
            if(!arrayDeque.isEmpty()){
                ans[i] = arrayDeque.peek()-i;
            } else{
                ans[i] = 0;
            }
            arrayDeque.push(i);
        }
        return ans;
    }

    public int totalFruit(int[] fruits){
        int ans = 0;
        int left = 0;
        HashMap<Integer, Integer> cnt = new HashMap<Integer, Integer>();
        for(int i=0;i<fruits.length;i++){
            cnt.put(fruits[i],cnt.getOrDefault(fruits[i],0)+1);
            while(cnt.size()>2){
                cnt.merge(fruits[left],-1,Integer::sum);
                if(cnt.get(fruits[left])==0){
                    cnt.remove(fruits[left]);
                }
                left++;
            }
            ans = Math.max(ans,i-left+1);
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] T = {73,74,75,71,69,72,76,73};
        int[] ints = dailyTemperatures(T);
        for (int i = 0; i < ints.length; i++) {
            System.out.println(ints[i]);
        }
    }
}
