package com.atguigu.springcloud.util;

import com.netflix.ribbon.proxy.annotation.Var;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;


public class ProcessWord {
    class ListNode {
      int val;
      ListNode next;
      ListNode(int x) {
          val = x;
          next = null;
      }
  }
    public static void main(String[] args) {
        int[] ints = new int[]{1,-1,-1,0};
        threeSum(ints);
    }

    public static ListNode getIntersectionNode(ListNode headA, ListNode headB) {
        Set<ListNode> set = new HashSet<ListNode>();
        while(headA.next !=null){
            set.add(headA.next);
            headA = headA.next;
        }
        while (headB.next != null){
            if (set.contains(headB.next)) return headB.next;
            headB = headB.next;
        }
        return null;
    }
    public static List<List<Integer>> threeSum(int[] nums) {
        int[] ints = Arrays.stream(nums).sorted().toArray();
        List<List<Integer>> arrayLists = new ArrayList<List<Integer>>();
        if (ints.length<3) return arrayLists;
        for (int i = 0; i < ints.length-2; i++) {
            int left = i+1;
            int right = ints.length-1;
            while (left<right){
                while(left<right && ints[left] == ints[left+1]){
                    left++;
                }
                while(left<right && ints[right] == ints[right-1]){
                    right--;
                }
                if (ints[i] + ints[left] + ints[right] == 0){
                    List<Integer> integers = Arrays.asList(ints[i], ints[left], ints[right]);
                    arrayLists.add(integers);
                    left++;
                    right--;
                }
                if (ints[i] + ints[left] + ints[right] > 0){
                    right--;
                }
                if (ints[i] + ints[left] + ints[right] < 0){
                    left++;
                }

            }
            while (i< ints.length-1 && ints[i] == ints[i+1]){
                i++;
            }
        }
        return arrayLists;
    }
    public static void mains(String[] args) {
        Boolean[] nodes = new Boolean[1000009];
        int[] nums = new  int[]{1,2};
        int[] ints = Arrays.stream(nums).sorted().toArray();
        List<List<Integer>> arrayLists = new ArrayList<List<Integer>>();
        if (ints.length<3) return ;
        for (int i = 0; i < ints.length-2; i++) {
            int left = i+1;
            int right = ints.length-2;
            while (left<right){
                while(left<right && nums[left] == nums[left+1]){
                    left++;
                }
                while(left<right && nums[right] == nums[right-1]){
                    right--;
                }
                if (ints[i] + ints[left] + ints[right] == 0){
                    List<Integer> integers = Arrays.asList(ints[i], ints[left], ints[right]);
                    arrayLists.add(integers);
                }
            }
            while (i< ints.length-2 && nums[i] == nums[i+1]){
                i++;
            }
        }



        String s = "poiinter";
        ArrayDeque<Character> deque = new ArrayDeque<>();
        boolean tail = true;
        for (int i = 0; i < s.length(); i++) {
            if ("i".equals(String.valueOf(s.charAt(i)))){
                tail = !tail;
                continue;
            }
            if (tail){
                deque.addFirst(s.charAt(i));
            }else {
                deque.addLast(s.charAt(i));
            }
        }
        StringBuilder stringBuilder = new StringBuilder();
        while (!deque.isEmpty()){
            stringBuilder.append(deque.pop());
        }
        if (tail){
            stringBuilder.reverse();
        }
        System.out.println(stringBuilder.toString());
    }
    public static List<String> getKeyword(String source){
        String regStr = "\\$\\{[a-zA-Z0-9]+\\}";
        Pattern compile = Pattern.compile(regStr);
        Matcher matcher = compile.matcher(source);
        ArrayList<String> strings = new ArrayList<>();
        while (matcher.find()){
            strings.add(matcher.group());

        }
        return strings;


    }
//    public static void main(String[] args) throws IOException, DocumentException {
//        String path = "/Users/dongyangwei/Documents/开心项目.docx";
//        String pathOut = "/Users/dongyangwei/Documents/开心项目导出.pdf";
//        FileInputStream fileInputStream = new FileInputStream(path);
//        XWPFDocument document = new XWPFDocument(fileInputStream);
//        List<XWPFTable> tables = document.getTables();
//        XWPFTable xwpfTable = tables.get(0);
//        XWPFTableRow row = xwpfTable.createRow();
//        List<XWPFTableCell> tableCells = row.getTableCells();
//        ArrayList<String> cellList = new ArrayList<>();
//        cellList.add("zs");
//        cellList.add("jx");
//        cellList.add("12313123");
//        cellList.add(new Date().toString());
//        for (int i = 0; i < tableCells.size(); i++) {
//            tableCells.get(i).setText(cellList.get(i));
//
//        }
//
//        List<XWPFParagraph> paragraphs = document.getParagraphs();
//        HashMap<String , String> hashMap = new HashMap<>();
//        hashMap.put("name","zs");
//        hashMap.put("add","zj");
//        hashMap.put("idno","123");
//        hashMap.put("endTime",new Date().toString());
//        hashMap.put("date",new Date().toString());
//        for (XWPFParagraph paragraph : paragraphs) {
//            List<XWPFRun> runs = paragraph.getRuns();
//            for (XWPFRun run : runs) {
//                String value = run.toString();
//                List<String> keyword = getKeyword(value);
//                for (String s : keyword) {
//                    String key = s.replace("${","").replace("}","");
//                    String s1 = hashMap.getOrDefault(key,"");
//                    String replace = value.replace(s, s1);
//                    run.setText(replace,0);
//                }
//            }
//
//        }
//
//        Document document1 = new Document();
//        PdfWriter.getInstance(document1,new FileOutputStream(pathOut));
//        document1.open();
//
//        for (XWPFParagraph paragraph : paragraphs) {
//            String text = paragraph.getText();
//            document1.add(new Paragraph(text));
//        }
//        document1.close();
//
////        FileOutputStream fileOutputStream = new FileOutputStream(pathOut);
////        PdfOptions pdfOptions = PdfOptions.create();
////        PdfConverter.getInstance().convert(document, fileOutputStream, pdfOptions);
////        fileOutputStream.close();
////        fileInputStream.close();
//
//
//
//
//
////
////        for (int i = 1; i < tableList.size(); i++) {
////            XWPFTableRow newRow = table.createRow();
////            List cells = newRow.getTableCells();
////            for (int j = 0; j < cells.size(); j++) {
////                XWPFTableCell cell = cells.get(j);
////                cell.setText(tableList.get(i - 1)[j]);
////            }
////        }
////        if (!ObjectUtils.isEmpty(tableBottom)) {
////            XWPFTableRow tableRow = table.createRow();
////            List footerCells = tableRow.getTableCells();
////            for (int j = 0; j < footerCells.size(); j++) {
////                XWPFTableCell cell = footerCells.get(j);
////                if (!StringUtils.isEmpty(tableBottom[j])) {
////                    XWPFParagraph paragraph = cell.addParagraph();
////                    XWPFRun xwpfRun = paragraph.createRun();
////                    xwpfRun.setText(tableBottom[j]);
////                    xwpfRun.setFontSize(12);
////                    xwpfRun.setFontFamily("黑体");
////                    xwpfRun.setBold(true);
////                    xwpfRun.setColor("000000"); }
////                else { cell.setText(tableBottom[j]); } }}j
//    }
}
