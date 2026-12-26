package graficos;

import java.awt.*;
import entities.Player;
import main.Game;

public class UI {

    public void render(Graphics g){
        g.setColor(Color.red);
        g.fillRect(8,4,70,8);
        g.setColor(Color.green);
        g.fillRect(8,4,(int)((Game.player.life/Game.player.maxLife)*70),8);
        g.setFont(new Font("Arial", Font.BOLD, 8));
        g.setColor(Color.white);
        g.drawString((int)Game.player.life+"/"+(int)Game.player.maxLife,31,11);
    }
}
