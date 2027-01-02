package main;

import java.awt.*;

public class Menu {

    public String[] options = {"Novo jogo","Carregar jogo","Sair"};

    public int currentOption = 0;
    public int maxOption = options.length - 1;

    public boolean up,down,enter;

    public boolean pause = false;

    public void tick(){
        if(up){
            up = false;
            currentOption--;
            if(currentOption < 0){
                currentOption = maxOption;
            }
        }
        if(down){
            down = false;
            currentOption++;
            if(currentOption > maxOption){
                currentOption = 0;
            }
        }
        if(enter){
            enter = false;
            if(options[currentOption].equals("Novo jogo") || options[currentOption].equals("Continuar")){
                Game.gameState = "NORMAL";
                pause = false;
            } else if(options[currentOption].equals("Carregar jogo")){

            } else if(options[currentOption].equals("Sair")){
                System.exit(0);
            }
        }
    }

    public void render(Graphics g){
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(0,0,0,220));
        g.fillRect(0,0,Game.width*Game.scale,Game.height*Game.scale);
        g.setColor(Color.blue);
        g.setFont(new Font("Arial",Font.BOLD,36));
        g.drawString("> HIPER MEGA SUPER GAME <", (Game.width*Game.scale)/2 - 270, 80);
        g.setFont(new Font("Arial",Font.BOLD,26));
        g.setColor(Color.white);
        if(!pause){
            g.drawString("Novo jogo", (Game.width*Game.scale)/2 - 59, 160);

        } else {
            g.drawString("Continuar", (Game.width*Game.scale)/2 - 60, 160);

        }
        g.drawString("Carregar jogo", (Game.width*Game.scale)/2 - 85, 220);
        g.drawString("Sair", (Game.width*Game.scale)/2 - 20, 280);
        if(options[currentOption] == "Novo jogo"){
            g.drawString(">",(Game.width*Game.scale)/2 - 89, 160);
        } else if(options[currentOption] == "Carregar jogo"){
            g.drawString(">",(Game.width*Game.scale)/2 - 115, 220);
        } else if(options[currentOption] == "Sair"){
            g.drawString(">",(Game.width*Game.scale)/2 - 50, 280);
        }
    }
}
