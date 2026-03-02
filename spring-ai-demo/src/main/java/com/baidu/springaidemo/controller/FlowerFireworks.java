package com.baidu.springaidemo.controller;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.*;
import java.util.List;

public class FlowerFireworks extends JPanel {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private final List<Firework> fireworks = new ArrayList<>();
    private final Random random = new Random();
    private Firework textFirework = null;

    public FlowerFireworks() {
        Timer timer = new Timer(50, (ActionEvent e) -> {
            if (random.nextInt(10) > 5) {
                Firework newFirework = new Firework(random.nextInt(WIDTH), HEIGHT, random);
                if (textFirework == null || textFirework.isFinished()) {
                    textFirework = newFirework;
                    textFirework.showText = true;
                }
                fireworks.add(newFirework);
            }
            fireworks.forEach(Firework::update);
            fireworks.removeIf(Firework::isFinished);
            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        fireworks.forEach(f -> f.draw(g2d));
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("花朵烟花 + 永远幸福");
        FlowerFireworks panel = new FlowerFireworks();
        frame.add(panel);
        frame.setSize(WIDTH, HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

class Particle {
    double x, y, vx, vy;
    Color color;
    int life = 120;
    double alpha = 1.0;
    static final double GRAVITY = 0.05; // 增加重力，但降低值使烟花停留更久
    static final double AIR_RESISTANCE = 0.98;

    public Particle(double x, double y, double vx, double vy, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
    }

    public void update() {
        x += vx;
        y += vy;
        vy += GRAVITY;
        vx *= AIR_RESISTANCE;
        vy *= AIR_RESISTANCE;
        alpha *= 0.97;
        life--;
    }

    public void draw(Graphics2D g2d) {
        if (life > 0) {
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 255)));
            g2d.fillOval((int) x, (int) y, 6, 6);
        }
    }
}

class Firework {
    double x, y;
    boolean exploded = false;
    boolean showText = false;
    List<Particle> particles = new ArrayList<>();
    Random random;
    int textAlpha = 255;

    public Firework(int x, int y, Random random) {
        this.x = x;
        this.y = y;
        this.random = random;
    }

    public void update() {
        if (!exploded) {
            y -= 5;
            if (y < 300 + random.nextInt(100)) {
                explode();
            }
        } else {
            particles.forEach(Particle::update);
            particles.removeIf(p -> p.life <= 0);
            if (showText && textAlpha > 0) textAlpha -= 3;
        }
    }

    public void explode() {
        exploded = true;
        int numParticles = 150 + random.nextInt(50);

        for (int i = 0; i < numParticles; i++) {
            double angle = Math.toRadians(i * (360.0 / numParticles));
            double speed = random.nextDouble() * 3 + 2;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            Color color = getRainbowColor(i, numParticles);

            // 让一部分烟花形成花瓣状
            if (i % 2 == 0) {
                vx *= 1.3;
                vy *= 1.3;
            }

            particles.add(new Particle(x, y, vx, vy, color));
        }

        // 添加中心花芯
        for (int i = 0; i < 20; i++) {
            double vx = (random.nextDouble() - 0.5) * 1.5;
            double vy = (random.nextDouble() - 0.5) * 1.5;
            particles.add(new Particle(x, y, vx, vy, Color.YELLOW));
        }
    }

    public void draw(Graphics2D g2d) {
        if (!exploded) {
            g2d.setColor(Color.WHITE);
            g2d.fillOval((int) x, (int) y, 6, 6);
        } else {
            for (Particle p : particles) {
                p.draw(g2d);
            }
            if (showText) {
                g2d.setFont(new Font("楷体", Font.BOLD, 50));
                g2d.setColor(new Color(255, 255, 255, textAlpha));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth("永远幸福");
                g2d.drawString("永远幸福", (int) x - textWidth / 2, (int) y);
            }
        }
    }

    public boolean isFinished() {
        return exploded && particles.isEmpty() && textAlpha <= 0;
    }

    private Color getRainbowColor(int index, int total) {
        float hue = (float) index / total;
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }



    public int tribonacci(int n) {
        if(n==0) return 0;
        if(n==1) return 1;
        if(n==2) return 1;
        int a=0,b=1,c=1 ,d=0;
        for( int i = 2 ;i<=n;i++){
            d = a+b+c;
            a = b;
            b = c;
            c = d;
        }
        return d;
    }

//    public static void main(String[] args) {
//
//
//        int[] nums = new int[]{2,2,3,3,3,4};
//        if(nums.length==1) System.out.println(nums[0]);
//        Arrays.sort(nums);
//        HashMap<Integer, int[]> map = new HashMap<>();
//        int delete =nums[0],notDelete =0,c=0;
//        map.put(nums[0],new int[]{delete,notDelete});
//        for(int i=1;i<nums.length;i++){
//            c = Math.max(delete,notDelete);
//            if(nums[i-1]+1==nums[i]){
//                delete = nums[i] + map.getOrDefault(nums[i]-1,new int[]{0,0})[1];
//            }else{
//                c = Math.max(delete,notDelete);
//                delete = nums[i]+Math.max(delete,notDelete);
//            }
//            notDelete = c;
//            if (!map.containsKey(nums[i]))map.put(nums[i],new int[]{delete,notDelete});
//        }
//
//        System.out.println(Math.max(delete,notDelete));
//    }

    public int minPathSum(int[][] grid) {
        int[][] path = new int[grid.length+1][grid[0].length+1];
        for(int i =0;i<grid.length;i++){
            path[i][0] = Integer.MAX_VALUE;
        }
        for(int i =0;i<grid[0].length;i++){
            path[0][i] = Integer.MAX_VALUE;
        }
        for(int i =1;i<grid.length+1;i++){
            for(int j =1;i<grid[0].length+1;i++){
                path[i][j] = Math.min(path[i-1][j],path[i][j-1])+grid[i-1][j-1];
            }}
        return path[grid.length][grid[0].length];
    }
//    public static void main(String[] args) {
//
//        Integer[][] array = {
//                {2},
//                {3, 4},
//                {6, 5, 7},
//                {4, 1, 8, 3}
//        };
//
//        // 转换为 ArrayList<ArrayList<Integer>>
//        ArrayList<ArrayList<Integer>> list = new ArrayList<>();
//        for (Integer[] subArray : array) {
//            list.add(new ArrayList<>(Arrays.asList(subArray)));
//        }
//        int[][] ans = new int[list.size()+1][list.size()+1];
//        for (int i = 0; i < list.size()+1; i++) {
//            for (int j = 0; j < list.get(0).size()+1; j++) {
//                ans[i][j] = Integer.MAX_VALUE;
//            }
//        }
//        ans[1][1] = list.get(0).get(0);
//        for (int i = 2; i < list.size()+1; i++) {
//            for (int j = 1; j <=i; j++){
//                ans[i][j] = Math.min(ans[i-1][j-1],ans[i-1][j]) + list.get(i-1).get(j-1);
//            }
//
//        }
//        System.out.println( Arrays.stream(ans[list.size()]).min().getAsInt());
//
//    }

    public int minFallingPathSum(int[][] matrix) {
        for(int i=1;i<matrix.length;i++){
            for(int j=0;j<matrix.length;j++){
                if (j==0) {
                    matrix[i][j] = Math.min(matrix[i-1][j],matrix[i-1][j+1])+matrix[i][j];
                } else if(j==matrix.length-1){
                    matrix[i][j] = Math.min(matrix[i-1][j],matrix[i-1][j-1])+matrix[i][j];
                }else {
                    matrix[i][j] = Math.min(Math.min(matrix[i-1][j],matrix[i-1][j-1]),matrix[i-1][j+1])+matrix[i][j];
                }
            }
        }


        return Arrays.stream(matrix[matrix.length-1]).min().getAsInt();
    }



    public ListNode getIntersectionNode(ListNode headA, ListNode headB) {
        if(headB.next == null) return null;
        Set<ListNode> set = new HashSet<>();
        while(headA.next !=null){
            set.add(headA.next);
            headA = headA.next;
        }
        while(headB.next != null){
            if(set.contains(headB.next)) return headB.next;
            headB = headB.next;
        }
        return null;

    }


    public boolean isPalindrome(ListNode head) {
        ListNode p1 = head,p2 = head.next;
        while(p2 != null && p2.next != null){
            p1 = p1.next;
            p2 = p2.next.next;
        }

        ListNode temp = p1.next;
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

}
class ListNode {
    int val;
    ListNode next;
    ListNode(int x) {
        val = x;
        next = null;
    }
}