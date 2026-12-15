package graficos;

import java.awt.*;
import entities.Player;

public class UI {

    public void render(Graphics g){
        g.setColor(Color.red);
        g.fillRect(8,4,70,8);
        g.setColor(Color.green);
        g.fillRect(8,4,(int)((Player.life/Player.maxLife)*70),8);
        g.setFont(new Font("Arial", Font.BOLD, 8));
        g.setColor(Color.white);
        g.drawString((int)Player.life+"/"+(int)Player.maxLife,31,11);
    }
}
