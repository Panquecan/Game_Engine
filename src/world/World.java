package world;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class World {

    public World(String path){
        try{
            BufferedImage map = ImageIO.read(getClass().getResource(path));
            int[] pixels = new int[map.getWidth() * map.getHeight()];
            map.getRGB(0,0,map.getWidth(), map.getHeight(),pixels,0,map.getWidth());
            for(int i = 0; i < pixels.length; i++){
                if(pixels[i] == 0xFFFC0000){
                    // Os dois FF no começo é a opacidade
                System.out.println("Estou no vermelho");
                }

            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }
}
