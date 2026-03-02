//package com.baidu.springaidemo.controller;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Random;
//
//public class FireworksDisplay extends JPanel {
//    private final List<Firework> fireworks = new ArrayList<>();
//    private final Timer timer;
//
//    public FireworksDisplay() {
//        setBackground(Color.black);
//
//        // 定时触发动画，每 50ms 更新一次
//        timer = new Timer(50, e -> {
//            for (int i = 0; i < 2; i++) { // 每帧增加新的烟花
//                fireworks.add(new Firework(getWidth(), getHeight()));
//            }
//            repaint();
//        });
//        timer.start();
//    }
//
//    @Override
//    protected void paintComponent(Graphics g) {
//        super.paintComponent(g);
//        int width = getWidth();
//        int height = getHeight();
//
//        if (width <= 0 || height <= 0) return; // 避免绘制错误
//
//        Graphics2D g2d = (Graphics2D) g;
//        for (int i = 0; i < fireworks.size(); i++) {
//            Firework firework = fireworks.get(i);
//            if (!firework.isAlive()) {
//                fireworks.remove(i);
//                i--;
//            } else {
//                firework.update();
//                firework.draw(g2d);
//            }
//        }
//    }
//
//    public static void main(String[] args) {
//        JFrame frame = new JFrame("绚丽多彩烟花");
//        FireworksDisplay panel = new FireworksDisplay();
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        frame.setSize(800, 600);
//        frame.add(panel);
//        frame.setVisible(true);
//    }
//}
//
//// 烟花类
//class Firework {
//    private  int x, y; // 烟花爆炸的中心点
//    private  Color color;
//    private final List<Particle> particles = new ArrayList<>();
//    private boolean alive = true;
//    private final Random rand = new Random();
//
//    public Firework(int width, int height) {
//        if (width <= 0 || height <= 0) return;  // 避免 width 和 height 为 0
//
//        x = rand.nextInt(width);
//        y = rand.nextInt(height / 2) + height / 4;
//        color = new Color(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
//
//        int numParticles = rand.nextInt(50) + 50; // 生成 50~100 个粒子
//        for (int i = 0; i < numParticles; i++) {
//            particles.add(new Particle(x, y, color));
//        }
//    }
//
//    public void update() {
//        if (particles.isEmpty()) {
//            alive = false;
//        } else {
//            particles.removeIf(p -> !p.update());
//        }
//    }
//
//    public void draw(Graphics2D g2d) {
//        for (Particle p : particles) {
//            p.draw(g2d);
//        }
//    }
//
//    public boolean isAlive() {
//        return alive;
//    }
//}
//
//// 烟花粒子
//class Particle {
//    private double x, y;
//    private double vx, vy;
//    private float alpha = 1.0f;
//    private final Color color;
//    private final Random rand = new Random();
//
//    public Particle(int x, int y, Color color) {
//        this.x = x;
//        this.y = y;
//        this.color = color;
//        double angle = rand.nextDouble() * 2 * Math.PI; // 随机角度
//        double speed = rand.nextDouble() * 4 + 1; // 随机速度
//        vx = Math.cos(angle) * speed;
//        vy = Math.sin(angle) * speed;
//    }
//
//    public boolean update() {
//        x += vx;
//        y += vy;
//        vy += 0.1; // 模拟重力
//        alpha -= 0.02; // 逐渐消失
//        return alpha > 0;
//    }
//
//    public void draw(Graphics2D g2d) {
//        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
//        g2d.setColor(color);
//        g2d.fillOval((int) x, (int) y, 5, 5);
//        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
//    }
//}