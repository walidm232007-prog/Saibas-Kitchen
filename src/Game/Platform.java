package Game;

import java.awt.Color;
import java.awt.Graphics;
public class Platform {
	
	int x;
	int y;
	int width;
	int height;
	
	
	public Platform(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		
	}
	
	public void draw(Graphics g) {
		g.setColor(Color.DARK_GRAY);
		g.fillRoundRect(x, y, width, height, 10, 10);
		g.setColor(Color.gray);
		g.fillRoundRect(x+2, y+2, width-5, height-5, 10, 10);
	}

}
