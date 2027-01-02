package main;


import entities.BulletShoot;
import entities.Enemy;
import entities.Entity;
import entities.Player;
import graficos.Spritesheet;
import graficos.UI;
import world.Camera;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game extends Canvas implements Runnable, KeyListener, MouseListener {

    private static final long serialVersionUID = 1L;
    public static JFrame frame;
    private Thread thread;
    private boolean isRunning = true;
    public static final int width = 240;
    public static final int height = 160;
    public static final int scale = 3;

    private int CUR_LEVEL = 1, MAX_LEVEL = 2;
    private final BufferedImage image;

    public static List<Entity> entities;
    public static List<Enemy> enemies;
    public static List<BulletShoot> bullets;
    public static Spritesheet spritesheet;

    public static World world;

    public static Player player;

    public static Random rand;

    public UI ui;

    public Menu menu;

    public static String gameState = "MENU";
    private boolean showMessageGameOver = true;
    private int framesGameOver = 0;
    private boolean restartGame = false;

    public Game(){
        rand = new Random();
        addKeyListener(this);
        addMouseListener(this);
        setPreferredSize(new Dimension(width*scale,height*scale));
        initFrame();
        ui = new UI();
        image = new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
        entities = new ArrayList<Entity>();
        enemies = new ArrayList<Enemy>();
        bullets = new ArrayList<BulletShoot>();
        spritesheet = new Spritesheet("/res/spritesheet.png");
        player = new Player(0,0,16,16,spritesheet.getSprite(32,0,16,16));
        entities.add(player);
        world = new World("/res/level1.png");
        menu = new Menu();
    }
    public void initFrame(){
        frame = new JFrame("Meu jogo");
        frame.add(this);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public synchronized void start(){
        thread = new Thread(this);
        isRunning = true;
        thread.start();
    }
    public synchronized void stop(){
        isRunning = false;
        try{
            thread.join();
        }
        catch (InterruptedException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        Game game = new Game();
        game.start();
    }

    public void tick(){
        if(gameState == "NORMAL"){
            this.restartGame = false;
            for(int i = 0; i < entities.size(); i++ ){
                Entity e = entities.get(i);
                e.tick();
            }
            for(int i = 0; i < bullets.size(); i++ ){
                bullets.get(i).tick();
            }

            if(enemies.size() == 0){
                CUR_LEVEL++;
                if(CUR_LEVEL > MAX_LEVEL) {
                    CUR_LEVEL = 1;
                }
                String newWorld = "level"+CUR_LEVEL+".png";
                World.restartGame(newWorld);
            }
        } else if(gameState == "GAME_OVER"){
            this.framesGameOver++;
            if(this.framesGameOver == 30){
                this.framesGameOver = 0;
                if(this.showMessageGameOver){
                    this.showMessageGameOver = false;
                } else {
                    this.showMessageGameOver = true;
                }
            }
            if(restartGame){
                this.restartGame = false;
                this.gameState = "NORMAL";
                CUR_LEVEL = 1;
                String newWorld = "level"+CUR_LEVEL+".png";
                World.restartGame(newWorld);
            }
        } else if(gameState == "MENU"){
            menu.tick();
        }
    }

    public void render(){
        BufferStrategy bs = this.getBufferStrategy();
        if (bs == null){
            this.createBufferStrategy(3);
            return;
        }
        Graphics g = image.getGraphics();
        g.setColor(new Color(0,0,0));
        g.fillRect(0,0,width,height);
        //Graphics2D g2 = (Graphics2D) g;
        world.render(g);
        for(int i = 0; i < entities.size(); i++){
            Entity e = entities.get(i);
            e.render(g);
        }
        for(int i = 0; i < bullets.size(); i++ ){
            bullets.get(i).render(g);
        }
        ui.render(g);
        g.dispose();
        g = bs.getDrawGraphics();
        g.drawImage(image, 0, 0, width*scale, height*scale, null);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(Color.white);
        g.drawString("Munição: " + Game.player.ammo, 580, 23);
        if(gameState == "GAME_OVER"){
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(0,0,0,100));
            g2.fillRect(0,0,width*scale,height*scale);
            g.setFont(new Font("Arial", Font.BOLD, 50));
            g.setColor(Color.red);
            g.drawString("GAME OVER", (width*scale)/2 - 145, (height*scale)/2 - 30);
            g.setColor(Color.white);
            g.setFont(new Font("Arial", Font.BOLD, 32));
            if(showMessageGameOver){
                g.drawString(" > Pressione Enter para reiniciar <", (width*scale)/2 - 239, (height*scale)/2 + 60);
            }
        } else if(gameState == "MENU"){
            menu.render(g);
        }
        bs.show();
    }

    public void run(){
        long lastTime = System.nanoTime();
        double amoutOfTicks = 60.0;
        double ns = 1000000000 / amoutOfTicks;
        double delta = 0;
        int frames = 0;
        double timer = System.currentTimeMillis();
        requestFocus();
        while(isRunning){
            long now = System.nanoTime();
            delta += (now - lastTime) / ns;
            lastTime = now;
            if (delta >= 1){
                tick();
                render();
                frames++;
                delta--;
            }
            if (System.currentTimeMillis() - timer >= 1000){
                System.out.println("Fps "+frames);
                frames = 0;
                timer+=1000;
            }
        }
        stop();
    }
    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_RIGHT ||
                e.getKeyCode() == KeyEvent.VK_D){
            player.right = true;
        } else if(e.getKeyCode() == KeyEvent.VK_LEFT ||
                e.getKeyCode() == KeyEvent.VK_A){
            player.left = true;
        }
        if(e.getKeyCode() == KeyEvent.VK_UP ||
                e.getKeyCode() == KeyEvent.VK_W){
            player.up = true;
            if(gameState == "MENU"){
                menu.up = true;
            }
        } else if(e.getKeyCode() == KeyEvent.VK_DOWN ||
                e.getKeyCode() == KeyEvent.VK_S){
            player.down = true;
            if(gameState == "MENU"){
                menu.down = true;
            }
        }
        if(e.getKeyCode() == KeyEvent.VK_SPACE){
            player.shoot = true;
        }
        if(e.getKeyCode() == KeyEvent.VK_ENTER){
            this.restartGame = true;
            if(gameState == "MENU"){
                menu.enter = true;
            }
        }
        if(e.getKeyCode() == KeyEvent.VK_ESCAPE ||
        e.getKeyCode() == KeyEvent.VK_BACK_SPACE){
            gameState = "MENU";
            menu.pause = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_RIGHT ||
                e.getKeyCode() == KeyEvent.VK_D){
            player.right = false;
        } else if(e.getKeyCode() == KeyEvent.VK_LEFT ||
                e.getKeyCode() == KeyEvent.VK_A){
            player.left = false;
        }
        if(e.getKeyCode() == KeyEvent.VK_UP ||
                e.getKeyCode() == KeyEvent.VK_W){
            player.up = false;
        } else if(e.getKeyCode() == KeyEvent.VK_DOWN ||
                e.getKeyCode() == KeyEvent.VK_S){
            player.down = false;
        }
        if(e.getKeyCode() == KeyEvent.VK_SPACE){
            player.shoot = false;
        }
    }
    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        player.mouseShoot = true;
        player.mx = (e.getX()/3);
        player.my = (e.getY()/3);
    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
